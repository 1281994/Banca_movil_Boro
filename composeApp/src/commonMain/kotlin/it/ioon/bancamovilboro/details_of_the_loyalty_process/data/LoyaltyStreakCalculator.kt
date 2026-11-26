package it.ioon.bancamovilboro.details_of_the_loyalty_process.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.model.HistorialPagoDto
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.my_loans.ui.daysBetweenIso
import it.ioon.bancamovilboro.my_loans.ui.daysFromTodayTo
import it.ioon.bancamovilboro.my_loans.ui.formatIsoDateSpanish

private const val MAX_WEEK_FLAMES_ON_CARD = 4

data class LoyaltyStreakData(
    val streakWeeks: Int = 0,
    /** Racha consecutiva vigente (sin semana actual vencida). */
    val isStreakActive: Boolean = false,
    /** `true` = llama GIF (a tiempo), `false` = PNG (tarde o perdida). Orden cronológico. */
    val weekFlames: List<Boolean> = emptyList(),
)

fun buildLoyaltyStreakData(estadosCuenta: List<EstadoCuentaItemDto>): LoyaltyStreakData {
    val loan = resolvePrimaryStreakLoan(estadosCuenta) ?: return LoyaltyStreakData()
    val nextCuota = findNextPendingCuota(loan)
    val currentWeekMaintained =
        nextCuota?.let { isCurrentWeekStreakMaintained(it) } ?: true
    val consecutiveWeeks = countConsecutiveOnTimePaidWeeks(loan)
    val streakWeeks = if (currentWeekMaintained) consecutiveWeeks else 0

    return LoyaltyStreakData(
        streakWeeks = streakWeeks,
        isStreakActive = streakWeeks > 0,
        weekFlames = buildWeekFlameIndicators(loan),
    )
}

fun formatStreakWeeksLabel(weeks: Int): String =
    when (weeks) {
        1 -> "1 semana"
        else -> "$weeks semanas"
    }

enum class LoyaltyStreakWeekStatus {
    ON_TIME,
    LATE,
    PENDING_ACTIVE,
    LOST,
    UPCOMING,
}

data class LoyaltyStreakHistoryEntry(
    val installmentLabel: String,
    val dueDateLabel: String,
    val paidDateLabel: String?,
    val status: LoyaltyStreakWeekStatus,
    val statusLabel: String,
    val showAnimatedFlame: Boolean,
)

data class LoyaltyStreakLoanGroup(
    val loanLabel: String,
    val loanStatus: String,
    val entries: List<LoyaltyStreakHistoryEntry>,
)

fun buildLoyaltyStreakHistory(estadosCuenta: List<EstadoCuentaItemDto>): List<LoyaltyStreakLoanGroup> {
    val orderMap = buildDisbursementOrderMap(estadosCuenta)
    return estadosCuenta
        .filter { it.historial_pagos.isNotEmpty() }
        .sortedByDescending { loan -> orderMap[loan.iddesembolso] ?: 0 }
        .mapNotNull { loan ->
            val loanNumber = loan.iddesembolso?.let { orderMap[it] } ?: 0
            val entries =
                loan.historial_pagos
                    .filter { !it.fecha_pago.isNullOrBlank() }
                    .sortedByDescending { it.fecha_pago ?: "0000-00-00" }
                    .mapNotNull { cuota -> buildStreakHistoryEntry(cuota) }
            if (entries.isEmpty()) return@mapNotNull null
            LoyaltyStreakLoanGroup(
                loanLabel =
                    if (loanNumber > 0) {
                        "Crédito #$loanNumber"
                    } else {
                        "Préstamo"
                    },
                loanStatus = formatLoanStatusLabel(loan.estado),
                entries = entries,
            )
        }
}

private fun buildStreakHistoryEntry(cuota: HistorialPagoDto): LoyaltyStreakHistoryEntry? {
    val dueIso = cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() } ?: return null
    val installmentNumber = cuota.no ?: cuota.numcuota
    val status = resolveStreakWeekStatus(cuota)
    val paidIso =
        if (isCuotaCancelled(cuota)) {
            cuota.fecha_ult_pago?.trim()?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    return LoyaltyStreakHistoryEntry(
        installmentLabel =
            if (installmentNumber != null) {
                "Cuota $installmentNumber"
            } else {
                "Cuota"
            },
        dueDateLabel = formatIsoDateSpanish(dueIso),
        paidDateLabel = paidIso?.let { formatIsoDateSpanish(it) },
        status = status,
        statusLabel = streakStatusLabel(status, dueIso),
        showAnimatedFlame = status == LoyaltyStreakWeekStatus.ON_TIME,
    )
}

private fun resolveStreakWeekStatus(cuota: HistorialPagoDto): LoyaltyStreakWeekStatus {
    if (isCuotaCancelled(cuota)) {
        return if (isCuotaPaidOnTime(cuota)) {
            LoyaltyStreakWeekStatus.ON_TIME
        } else {
            LoyaltyStreakWeekStatus.LATE
        }
    }
    val dueDate = cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() } ?: return LoyaltyStreakWeekStatus.UPCOMING
    val daysUntilDue = daysFromTodayTo(dueDate) ?: return LoyaltyStreakWeekStatus.UPCOMING
    return when {
        daysUntilDue < 0 -> LoyaltyStreakWeekStatus.LOST
        daysUntilDue == 0 -> LoyaltyStreakWeekStatus.PENDING_ACTIVE
        else -> LoyaltyStreakWeekStatus.UPCOMING
    }
}

private fun streakStatusLabel(
    status: LoyaltyStreakWeekStatus,
    dueIso: String,
): String =
    when (status) {
        LoyaltyStreakWeekStatus.ON_TIME -> "Racha cumplida"
        LoyaltyStreakWeekStatus.LATE -> "Pago tardío"
        LoyaltyStreakWeekStatus.PENDING_ACTIVE -> "Semana en curso"
        LoyaltyStreakWeekStatus.LOST -> "Racha perdida"
        LoyaltyStreakWeekStatus.UPCOMING -> upcomingStreakLabel(dueIso)
    }

/**
 * Etiqueta según la [fecha de pago] de cada cuota vs la fecha actual del dispositivo.
 * Cada fila calcula sus propias semanas restantes (no es la misma etiqueta para todas).
 */
private fun upcomingStreakLabel(dueIso: String): String {
    val daysUntilDue = daysFromTodayTo(dueIso) ?: return "Próxima semana"
    if (daysUntilDue <= 0) return "Semana en curso"

    val weeksUntil = weeksUntilDueFromToday(daysUntilDue)
    return formatWeeksUntilStreakLabel(weeksUntil)
}

/** 1–7 días = 1 semana, 8–14 = 2 semanas, 15–21 = 3, etc. */
private fun weeksUntilDueFromToday(daysUntilDue: Int): Int =
    ((daysUntilDue - 1) / 7) + 1

private fun formatWeeksUntilStreakLabel(weeksUntil: Int): String =
    when (weeksUntil) {
        1 -> "Próxima semana"
        else -> "Dentro de $weeksUntil semanas"
    }

private fun formatLoanStatusLabel(estado: String?): String =
    when (estado?.trim()?.uppercase()) {
        "PENDIENTE" -> "Activo"
        "CANCELADO" -> "Completado"
        else -> estado?.trim().takeIf { !it.isNullOrBlank() } ?: "—"
    }

private fun resolvePrimaryStreakLoan(estadosCuenta: List<EstadoCuentaItemDto>): EstadoCuentaItemDto? {
    val pendingLoans =
        estadosCuenta.filter { it.estado?.trim().equals("PENDIENTE", ignoreCase = true) }
    if (pendingLoans.isEmpty()) return null

    val nextPending =
        pendingLoans
            .mapNotNull { loan ->
                val nextCuota = findNextPendingCuota(loan) ?: return@mapNotNull null
                loan to nextCuota
            }.minByOrNull { (_, cuota) -> cuota.fecha_pago ?: "9999-99-99" }

    return nextPending?.first ?: pendingLoans.firstOrNull()
}

private fun findNextPendingCuota(loan: EstadoCuentaItemDto): HistorialPagoDto? =
    loan.historial_pagos
        .filter { !isCuotaCancelled(it) }
        .filter { !it.fecha_pago.isNullOrBlank() }
        .minByOrNull { it.fecha_pago ?: "9999-99-99" }

private fun isCurrentWeekStreakMaintained(cuota: HistorialPagoDto): Boolean {
    val dueDate = cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() } ?: return true
    val daysUntilDue = daysFromTodayTo(dueDate) ?: return true
    return daysUntilDue >= 0
}

/** Solo cuenta como pagada si la API marca `cancelada: "SI"`. */
private fun isCuotaCancelled(cuota: HistorialPagoDto): Boolean =
    cuota.cancelada?.trim().equals("SI", ignoreCase = true) == true

/**
 * Compara `fecha_pago` (vencimiento) con `fecha_ult_pago` (pago real).
 * A tiempo = mismo día o hasta 1 día después del vencimiento.
 */
private fun isCuotaPaidOnTime(cuota: HistorialPagoDto): Boolean {
    if (!isCuotaCancelled(cuota)) return false
    val dueDate = cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() } ?: return false
    val paidDate = cuota.fecha_ult_pago?.trim()?.takeIf { it.isNotBlank() } ?: return false
    val daysAfterDue = daysBetweenIso(dueDate, paidDate) ?: return false
    // Antes del vencimiento (negativo) o hasta 1 día después = a tiempo.
    return daysAfterDue <= 1
}

/** Semanas visibles en la card: cuotas canceladas o cuota pendiente ya vencida. */
private fun isWeekStarted(cuota: HistorialPagoDto): Boolean {
    if (isCuotaCancelled(cuota)) return true
    val dueDate = cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() } ?: return false
    val daysUntilDue = daysFromTodayTo(dueDate) ?: return false
    return daysUntilDue <= 0
}

private fun isWeekFlameAnimated(cuota: HistorialPagoDto): Boolean =
    isCuotaCancelled(cuota) && isCuotaPaidOnTime(cuota)

private fun buildWeekFlameIndicators(loan: EstadoCuentaItemDto): List<Boolean> =
    loan.historial_pagos
        .filter { !it.fecha_pago.isNullOrBlank() }
        .sortedBy { it.fecha_pago ?: "0000-00-00" }
        .filter { isWeekStarted(it) }
        .takeLast(MAX_WEEK_FLAMES_ON_CARD)
        .map { isWeekFlameAnimated(it) }

/**
 * Cuenta semanas consecutivas a tiempo desde la cuota pagada más reciente hacia atrás.
 * Si una semana falló (tarde), la racha se reinicia: solo cuentan las posteriores al fallo.
 */
private fun countConsecutiveOnTimePaidWeeks(loan: EstadoCuentaItemDto): Int {
    val paidSorted =
        loan.historial_pagos
            .filter { isCuotaCancelled(it) }
            .filter { !it.fecha_pago.isNullOrBlank() }
            .sortedByDescending { it.fecha_pago ?: "0000-00-00" }

    var streak = 0
    for (cuota in paidSorted) {
        if (!isCuotaPaidOnTime(cuota)) break
        streak++
    }
    return streak
}
