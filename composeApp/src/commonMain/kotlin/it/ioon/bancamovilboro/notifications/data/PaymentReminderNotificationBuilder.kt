package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.model.HistorialPagoDto
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.my_loans.ui.daysFromTodayTo
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.model.NotificationType
import kotlin.math.abs

/**
 * Recordatorios de pago:
 * - Solo cuotas pendientes: cancelada == "NO"
 * - Se generan si la fecha de la cuota está a exactamente 7 días o a 1 día.
 */
internal object PaymentReminderNotificationBuilder {

    private const val REMINDER_DAYS_WEEK = 7
    private const val REMINDER_DAYS_EVE = 1

    fun build(estadosCuenta: List<EstadoCuentaItemDto>): List<AppNotification> {
        if (estadosCuenta.isEmpty()) return emptyList()

        val creditOrder = buildDisbursementOrderMap(estadosCuenta)

        return estadosCuenta
            .flatMap { loan ->
                loan.historial_pagos.mapNotNull { cuota ->
                    buildReminderForCuota(
                        loan = loan,
                        cuota = cuota,
                        creditNumber = creditOrder[loan.iddesembolso.orEmpty()],
                    )
                }
            }
            .sortedBy { it.daysUntil }
            .map { it.notification }
    }

    private data class Candidate(
        val notification: AppNotification,
        val daysUntil: Int,
    )

    private fun buildReminderForCuota(
        loan: EstadoCuentaItemDto,
        cuota: HistorialPagoDto,
        creditNumber: Int?,
    ): Candidate? {
        if (!cuota.cancelada?.trim().equals("NO", ignoreCase = true)) return null

        val dueIso = cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val daysUntil = daysFromTodayTo(dueIso) ?: return null
        if (daysUntil != REMINDER_DAYS_WEEK && daysUntil != REMINDER_DAYS_EVE) return null

        val installment = cuota.no ?: cuota.numcuota
        val disbursementId = loan.iddesembolso.orEmpty()
        val kind = if (daysUntil == REMINDER_DAYS_WEEK) "week" else "eve"

        val key = reminderKey(kind, disbursementId, installment, dueIso)

        val description =
            if (daysUntil == REMINDER_DAYS_WEEK) {
                "El próximo pago se realizará dentro de $REMINDER_DAYS_WEEK días."
            } else {
                val cuotaLabel = installment?.toString() ?: "—"
                val creditLabel = creditNumber?.toString() ?: "pendiente"
                "Mañana toca el pago de la cuota #$cuotaLabel del crédito $creditLabel."
            }

        return Candidate(
            notification =
                AppNotification(
                    dedupKey = key,
                    id = stableNotificationId(key),
                    type = NotificationType.PAYMENT_REMINDER,
                    title = "Recordatorio de Pago",
                    description = description,
                    timeAgo = if (daysUntil == REMINDER_DAYS_EVE) "Mañana" else "En $REMINDER_DAYS_WEEK días",
                    isRead = false,
                ),
            daysUntil = daysUntil,
        )
    }

    private fun reminderKey(
        kind: String,
        disbursementId: String,
        installment: Int?,
        dueIso: String,
    ): String = "$kind|$disbursementId|${installment ?: 0}|$dueIso"

    private fun stableNotificationId(key: String): Int {
        val hash = key.hashCode()
        return if (hash == Int.MIN_VALUE) Int.MAX_VALUE else abs(hash)
    }
}
