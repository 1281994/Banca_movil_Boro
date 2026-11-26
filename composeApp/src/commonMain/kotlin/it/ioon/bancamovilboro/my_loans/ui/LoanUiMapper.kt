package it.ioon.bancamovilboro.my_loans.ui

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.my_loans.model.ActiveLoan
import it.ioon.bancamovilboro.my_loans.model.HistoricalLoan
import it.ioon.bancamovilboro.my_loans.model.NextPaymentInfo
import it.ioon.bancamovilboro.util.todayIsoDate
import kotlin.math.abs

/** Orden cronológico: 1 = desembolso más antiguo, N = más reciente. */
fun buildDisbursementOrderMap(estadosCuenta: List<EstadoCuentaItemDto>): Map<String, Int> {
    val sorted = estadosCuenta.sortedWith(compareBy { it.fecha_desembolso ?: "" })
    return sorted.mapIndexedNotNull { idx, item ->
        val id = item.iddesembolso ?: return@mapIndexedNotNull null
        id to (idx + 1)
    }.toMap()
}

fun formatCordoba(value: Double): String {
    val sign = if (value < 0) "-" else ""
    val digits =
        abs(value).toLong().toString().reversed().chunked(3).joinToString(",").reversed()
    return "C$$sign$digits"
}

private fun formatTasaPercent(t: Double?): String {
    if (t == null) return "—"
    val s =
        if (abs(t % 1.0) < 1e-9) {
            t.toInt().toString()
        } else {
            t.toString().trimEnd('0').trimEnd('.')
        }
    return "$s%"
}

private val mesCorto =
    listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")

fun formatIsoDateSpanish(iso: String): String {
    val parts = iso.trim().take(10).split("-")
    if (parts.size != 3) return iso
    val y = parts[0].toIntOrNull() ?: return iso
    val m = parts[1].toIntOrNull() ?: return iso
    val d = parts[2].toIntOrNull() ?: return iso
    val mes = mesCorto.getOrNull(m - 1) ?: return iso
    return "$d $mes $y"
}

private fun parseIsoTriple(iso: String): Triple<Int, Int, Int>? {
    val parts = iso.trim().take(10).split("-")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    return Triple(y, m, d)
}

private fun gregorianEpochDay(y: Int, m: Int, d: Int): Long {
    val a = (14 - m) / 12
    val y2 = y + 4800 - a
    val m2 = m + 12 * a - 3
    return d + (153 * m2 + 2) / 5 + 365L * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045
}

fun formatDiasMoraDisplay(diasMora: Int): String =
    when {
        diasMora < 0 -> "Pago ${abs(diasMora)} dias antes"
        else -> diasMora.toString()
    }

fun daysFromTodayTo(targetIso: String): Int? {
    val t = parseIsoTriple(targetIso) ?: return null
    val today = parseIsoTriple(todayIsoDate()) ?: return null
    return (gregorianEpochDay(t.first, t.second, t.third) -
            gregorianEpochDay(today.first, today.second, today.third))
        .toInt()
}

/** Días de `fromIso` a `toIso` (positivo si `toIso` es posterior). */
fun daysBetweenIso(fromIso: String, toIso: String): Int? {
    val from = parseIsoTriple(fromIso) ?: return null
    val to = parseIsoTriple(toIso) ?: return null
    return (
        gregorianEpochDay(to.first, to.second, to.third) -
            gregorianEpochDay(from.first, from.second, from.third)
    ).toInt()
}

private fun resolveCompletionDateIso(item: EstadoCuentaItemDto): String {
    val fechasPagosSi =
        item.historial_pagos
            .filter { it.cancelada.equals("SI", ignoreCase = true) }
            .mapNotNull { p -> p.fecha_ult_pago ?: p.fecha_pago }
    return buildList {
        item.ult_fecha_pago?.takeIf { it.isNotBlank() }?.let { add(it) }
        addAll(fechasPagosSi)
    }.maxOrNull().orEmpty()
}

fun mapEstadoCuentaToActiveLoan(
    item: EstadoCuentaItemDto,
    orderMap: Map<String, Int>,
    isCompleted: Boolean = false,
): ActiveLoan? {
    val id = item.iddesembolso ?: return null
    val num = orderMap[id] ?: return null
    val totalCuotas = (item.total_cuotas ?: 1).coerceAtLeast(1)
    val pagadas =
        if (isCompleted) {
            totalCuotas
        } else {
            (item.cuotas_pagadas ?: 0).coerceAtLeast(0)
        }

    val paidSum =
        item.historial_pagos
            .filter { it.cancelada.equals("SI", ignoreCase = true) }
            .sumOf { (it.pp ?: 0.0) + (it.interes ?: 0.0) }

    val nextInfo =
        if (isCompleted) {
            val fechaFin = resolveCompletionDateIso(item)
            NextPaymentInfo(
                date = if (fechaFin.isNotBlank()) formatIsoDateSpanish(fechaFin) else "—",
                amount = formatCordoba(paidSum),
                daysRemaining = Int.MIN_VALUE,
            )
        } else {
            val cuotasPendientes =
                item.historial_pagos.filter { !it.cancelada.equals("SI", ignoreCase = true) }
            val prox = cuotasPendientes.minByOrNull { it.fecha_pago ?: "9999-99-99" }
            val fp = prox?.fecha_pago
            if (fp != null) {
                val dias = daysFromTodayTo(fp) ?: 0
                NextPaymentInfo(
                    date = formatIsoDateSpanish(fp),
                    amount = formatCordoba((prox.pp ?: 0.0) + (prox.interes ?: 0.0)),
                    daysRemaining = dias,
                )
            } else {
                NextPaymentInfo(date = "—", amount = "—", daysRemaining = 0)
            }
        }

    return ActiveLoan(
        id = id,
        programa = item.programa?.trim().orEmpty().ifBlank { "—" },
        loanNumber = "#$num",
        interestRate = formatTasaPercent(item.tasa),
        totalAmount = formatCordoba(item.monto_desembolsado ?: 0.0),
        paidAmount = formatCordoba(paidSum),
        diasMora = item.dias_mora ?: 0,
        paidInstallments = pagadas,
        totalInstallments = totalCuotas,
        nextPayment = nextInfo,
        isCompleted = isCompleted,
    )
}

fun mapPendingToActiveLoans(
    pendingSortedDesc: List<EstadoCuentaItemDto>,
    orderMap: Map<String, Int>,
): List<ActiveLoan> =
    pendingSortedDesc.mapNotNull { mapEstadoCuentaToActiveLoan(it, orderMap, isCompleted = false) }

fun mapCancelledToActiveLoans(
    cancelledSortedDesc: List<EstadoCuentaItemDto>,
    orderMap: Map<String, Int>,
): List<ActiveLoan> =
    cancelledSortedDesc.mapNotNull { mapEstadoCuentaToActiveLoan(it, orderMap, isCompleted = true) }

fun mapCancelledToHistory(
    cancelledSortedDesc: List<EstadoCuentaItemDto>,
    orderMap: Map<String, Int>
): List<HistoricalLoan> {
    return cancelledSortedDesc.mapNotNull { item ->
        val id = item.iddesembolso ?: return@mapNotNull null
        val num = orderMap[id] ?: return@mapNotNull null

        val fechaFin = resolveCompletionDateIso(item)

        HistoricalLoan(
            id = id,
            programa = item.programa?.trim().orEmpty().ifBlank { "—" },
            loanNumber = "#$num",
            amount = formatCordoba(item.monto_desembolsado ?: 0.0),
            completionDate = if (fechaFin.isNotBlank()) formatIsoDateSpanish(fechaFin) else "—",
            status = "Completado"
        )
    }
}
