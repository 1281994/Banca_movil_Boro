package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.model.HistorialPagoDto
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.my_loans.ui.daysBetweenIso
import it.ioon.bancamovilboro.loyalty_points.data.formatLoyaltyPoints
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.model.NotificationType
import it.ioon.bancamovilboro.util.todayIsoDate
import kotlin.math.abs

internal object PointsEarnedNotificationBuilder {

    fun build(estadosCuenta: List<EstadoCuentaItemDto>): List<AppNotification> {
        if (estadosCuenta.isEmpty()) return emptyList()

        val todayIso = todayIsoDate()
        val creditOrder = buildDisbursementOrderMap(estadosCuenta)
        val notifications = mutableListOf<AppNotification>()

        estadosCuenta.forEach { loan ->
            val disbursementId = loan.iddesembolso.orEmpty()
            val loanNumber = creditOrder[disbursementId]
            val programName = loan.programa?.trim().orEmpty()

            if (!isFidelizacionProgram(programName)) return@forEach
            if (loanNumber == null || loanNumber <= 0) return@forEach

            val bonusRate = if (loanNumber == 1) 0.10 else 0.15
            val montoDesembolsado = loan.monto_desembolsado ?: 0.0
            val totalInstallments = resolveTotalInstallments(loan)
            val pointsPerInstallment =
                if (montoDesembolsado > 0.0 && totalInstallments > 0) {
                    (montoDesembolsado * bonusRate) / totalInstallments.toDouble()
                } else {
                    0.0
                }

            if (pointsPerInstallment <= 0.0) return@forEach

            loan.historial_pagos.forEach { cuota ->
                if (!cuota.cancelada?.trim().equals("SI", ignoreCase = true)) return@forEach

                val paymentDateIso = resolveEffectivePaymentDateIso(cuota) ?: return@forEach
                val diffDays = daysBetweenIso(fromIso = paymentDateIso, toIso = todayIso) ?: return@forEach
                if (diffDays !in 0..1) return@forEach

                val installmentNumber = cuota.no ?: cuota.numcuota ?: return@forEach
                val dueIso = cuota.fecha_pago?.trim().orEmpty()

                val key =
                    pointsKey(
                        disbursementId = disbursementId,
                        installment = installmentNumber,
                        dueIso = dueIso,
                        paymentIso = paymentDateIso,
                    )

                val timeAgo = if (diffDays == 0) "Hoy" else "Hace 1 día"
                val creditLabel = loanNumber.toString()

                notifications.add(
                    AppNotification(
                        dedupKey = key,
                        id = stableNotificationId(key),
                        type = NotificationType.POINTS_EARNED,
                        title = "¡Puntos Ganados!",
                        description =
                            "Has ganado ${formatLoyaltyPoints(pointsPerInstallment)} puntos por el pago de la cuota #$installmentNumber del crédito $creditLabel.",
                        timeAgo = timeAgo,
                        isRead = false,
                    ),
                )
            }
        }

        return notifications.sortedByDescending { it.id }
    }

    private fun resolveEffectivePaymentDateIso(cuota: HistorialPagoDto): String? {
        val fu = cuota.fecha_ult_pago?.trim()
        if (!fu.isNullOrBlank()) return fu
        return cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun pointsKey(
        disbursementId: String,
        installment: Int,
        dueIso: String,
        paymentIso: String,
    ): String = "points_earned|$disbursementId|$installment|$dueIso|$paymentIso"

    private fun stableNotificationId(key: String): Int {
        val hash = key.hashCode()
        return if (hash == Int.MIN_VALUE) Int.MAX_VALUE else abs(hash)
    }

    private fun isFidelizacionProgram(programName: String): Boolean =
        programName.equals("FIDELIZACION", ignoreCase = true) ||
            programName.contains("FIDELIZ", ignoreCase = true)

    private fun resolveTotalInstallments(loan: EstadoCuentaItemDto): Int =
        loan.total_cuotas?.takeIf { it > 0 }
            ?: loan.plazo?.takeIf { it > 0 }
            ?: loan.historial_pagos
                .mapNotNull { it.no ?: it.numcuota }
                .distinct()
                .size
                .takeIf { it > 0 }
            ?: loan.historial_pagos.size.coerceAtLeast(1)
}
