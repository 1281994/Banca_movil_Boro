package it.ioon.bancamovilboro.payment_history.model

import it.ioon.bancamovilboro.home.model.PaymentStatus

data class PaymentHistoryItem(
    val id: String,
    /** Campo `programa` del desembolso. */
    val description: String,
    /** Número de préstamo calculado por orden de desembolso (1,2,3...). */
    val loanNumber: Int? = null,
    /** Número de cuota (`no`, con fallback a `numcuota`). */
    val installmentNumber: Int? = null,
    /** Una línea de fecha (p. ej. pendientes solo `fecha_pago`). */
    val date: String,
    val amount: String,
    val status: PaymentStatus,
    /** Para ordenar (ISO `yyyy-MM-dd`). */
    val sortDateIso: String = "",
    /** Cuotas SI: `fecha_pago` formateada. */
    val fechaPagoFormatted: String? = null,
    /** Cuotas SI: `fecha_ult_pago` formateada. */
    val fechaUltPagoFormatted: String? = null
)

data class PaymentHistorySummary(
    val totalPaid: String,
    val totalDebt: String,
    /** Cantidad de cuotas con `cancelada` == SI. */
    val successCount: Int,
    /** Cantidad de cuotas con `cancelada` == NO. */
    val pendingCount: Int,
    /** Última fecha de pago registrada en cuotas canceladas. */
    val lastSuccessPaymentDate: String? = null,
    /** Próxima fecha registrada en cuotas pendientes. */
    val nextPendingPaymentDate: String? = null,
)
