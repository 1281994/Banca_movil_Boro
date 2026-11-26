package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.model.HistorialPagoDto
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.my_loans.ui.daysBetweenIso
import it.ioon.bancamovilboro.my_loans.ui.formatCordoba
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.model.NotificationType
import it.ioon.bancamovilboro.util.todayIsoDate
import kotlin.math.abs

/**
 * Notificaciones de "Pago Exitoso" basadas en cuota pagada (hoy o ayer).
 */
internal object PaymentSuccessNotificationBuilder {

    fun build(estadosCuenta: List<EstadoCuentaItemDto>): List<AppNotification> {
        if (estadosCuenta.isEmpty()) return emptyList()

        val todayIso = todayIsoDate()
        val creditOrder = buildDisbursementOrderMap(estadosCuenta)
        val notifications = mutableListOf<AppNotification>()

        estadosCuenta.forEach { loan ->
            val disbursementId = loan.iddesembolso.orEmpty()
            val creditNumber = creditOrder[disbursementId]

            loan.historial_pagos.forEach { cuota ->
                val paymentDateIso = resolveEffectivePaymentDateIso(cuota) ?: return@forEach
                val diffDays = daysBetweenIso(fromIso = paymentDateIso, toIso = todayIso) ?: return@forEach
                if (diffDays !in 0..1) return@forEach

                if (!cuota.cancelada?.trim().equals("SI", ignoreCase = true)) return@forEach

                val installment = cuota.no ?: cuota.numcuota
                val key =
                    paymentSuccessKey(
                        disbursementId = disbursementId,
                        installment = installment,
                        dueIso = cuota.fecha_pago?.trim().orEmpty(),
                        paymentIso = paymentDateIso,
                    )

                val amount = (cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)
                val timeAgo = if (diffDays == 0) "Hoy" else "Hace 1 día"

                val description =
                    buildString {
                        append("Tu pago de ${formatCordoba(amount)} ha sido procesado correctamente")
                        if (installment != null && creditNumber != null) {
                            append(". (Cuota #$installment del crédito $creditNumber)")
                        }
                    }

                notifications.add(
                    AppNotification(
                        dedupKey = key,
                        id = stableNotificationId(key),
                        type = NotificationType.PAYMENT_SUCCESS,
                        title = "Pago Exitoso",
                        description = description,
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

    private fun paymentSuccessKey(
        disbursementId: String,
        installment: Int?,
        dueIso: String,
        paymentIso: String,
    ): String = "payment_success|$disbursementId|${installment ?: 0}|$dueIso|$paymentIso"

    private fun stableNotificationId(key: String): Int {
        val hash = key.hashCode()
        return if (hash == Int.MIN_VALUE) Int.MAX_VALUE else abs(hash)
    }
}
