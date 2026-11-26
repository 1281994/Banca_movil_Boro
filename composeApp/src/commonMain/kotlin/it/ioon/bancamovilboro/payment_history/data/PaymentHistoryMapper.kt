package it.ioon.bancamovilboro.payment_history.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.model.HistorialPagoDto
import it.ioon.bancamovilboro.home.model.PaymentStatus
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.my_loans.ui.formatCordoba
import it.ioon.bancamovilboro.my_loans.ui.formatIsoDateSpanish
import it.ioon.bancamovilboro.payment_history.model.PaymentHistoryItem
import it.ioon.bancamovilboro.payment_history.model.PaymentHistorySummary

private fun isCuotaCanceladaSi(c: HistorialPagoDto) =
    c.cancelada?.trim().equals("SI", ignoreCase = true)

private fun isCuotaCanceladaNo(c: HistorialPagoDto) =
    c.cancelada?.trim().equals("NO", ignoreCase = true)

fun buildPaymentHistorySummary(estadosCuenta: List<EstadoCuentaItemDto>): PaymentHistorySummary {
    var cuotasSi = 0
    var cuotasNo = 0
    var totalPagado = 0.0
    var totalAdeudado = 0.0
    val successPaymentDates = mutableListOf<String>()
    val pendingPaymentDates = mutableListOf<String>()

    estadosCuenta.forEach { loan ->
        loan.historial_pagos.forEach { cuota ->
            when {
                isCuotaCanceladaSi(cuota) -> {
                    cuotasSi++
                    totalPagado += (cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)
                    val successDateRaw =
                        cuota.fecha_ult_pago
                            ?.takeIf { it.isNotBlank() }
                            ?: cuota.fecha_pago?.takeIf { it.isNotBlank() }
                    if (successDateRaw != null) successPaymentDates += successDateRaw
                }
                isCuotaCanceladaNo(cuota) -> {
                    cuotasNo++
                    totalAdeudado += (cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)
                    val pendingDateRaw = cuota.fecha_pago?.takeIf { it.isNotBlank() }
                    if (pendingDateRaw != null) pendingPaymentDates += pendingDateRaw
                }
            }
        }
    }

    val lastSuccessPaymentDate =
        successPaymentDates
            .maxOrNull()
            ?.let(::formatIsoDateSpanish)
    val nextPendingPaymentDate =
        pendingPaymentDates
            .minOrNull()
            ?.let(::formatIsoDateSpanish)

    return PaymentHistorySummary(
        totalPaid = formatCordoba(totalPagado),
        totalDebt = formatCordoba(totalAdeudado),
        successCount = cuotasSi,
        pendingCount = cuotasNo,
        lastSuccessPaymentDate = lastSuccessPaymentDate,
        nextPendingPaymentDate = nextPendingPaymentDate,
    )
}

/** Cuotas pagadas: `cancelada` == SI; en UI se muestran `fecha_pago` y `fecha_ult_pago`. */
fun buildPaidCuotaItems(estadosCuenta: List<EstadoCuentaItemDto>): List<PaymentHistoryItem> {
    val rows = mutableListOf<PaymentHistoryItem>()
    val orderMap = buildDisbursementOrderMap(estadosCuenta)
    estadosCuenta.forEach { loan ->
        val prog = loan.programa?.trim().orEmpty().ifBlank { "—" }
        val baseId = loan.iddesembolso.orEmpty()
        val loanNumber = orderMap[baseId]
        loan.historial_pagos.filter(::isCuotaCanceladaSi).forEach { cuota ->
            val fpRaw = cuota.fecha_pago?.takeIf { it.isNotBlank() }
            val fuRaw = cuota.fecha_ult_pago?.takeIf { it.isNotBlank() }
            val fechaPagoFormatted = fpRaw?.let { formatIsoDateSpanish(it) }
            val fechaUltPagoFormatted = fuRaw?.let { formatIsoDateSpanish(it) }
            val installmentNumber = cuota.no ?: cuota.numcuota
            val sort =
                listOfNotNull(fpRaw, fuRaw).maxOrNull()?.takeIf { it.isNotBlank() }
                    ?: "0000-00-00"
            val dateLine = fechaUltPagoFormatted ?: fechaPagoFormatted ?: "—"
            rows.add(
                PaymentHistoryItem(
                    id = "${baseId}_${cuota.numcuota}_${cuota.no}_si",
                    description = prog,
                    loanNumber = loanNumber,
                    installmentNumber = installmentNumber,
                    date = dateLine,
                    amount = formatCordoba((cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)),
                    status = PaymentStatus.SUCCESS,
                    sortDateIso = sort,
                    fechaPagoFormatted = fechaPagoFormatted,
                    fechaUltPagoFormatted = fechaUltPagoFormatted
                )
            )
        }
    }
    return rows.sortedByDescending { it.sortDateIso }
}

/** Cuotas pendientes de pago: `cancelada` == NO; fecha `fecha_pago`. */
fun buildPendingCuotaItems(estadosCuenta: List<EstadoCuentaItemDto>): List<PaymentHistoryItem> {
    val rows = mutableListOf<PaymentHistoryItem>()
    val orderMap = buildDisbursementOrderMap(estadosCuenta)
    estadosCuenta.forEach { loan ->
        val prog = loan.programa?.trim().orEmpty().ifBlank { "—" }
        val baseId = loan.iddesembolso.orEmpty()
        val loanNumber = orderMap[baseId]
        loan.historial_pagos.filter(::isCuotaCanceladaNo).forEach { cuota ->
            val fp = cuota.fecha_pago.orEmpty()
            val installmentNumber = cuota.no ?: cuota.numcuota
            val sort = fp.ifBlank { "0000-00-00" }
            rows.add(
                PaymentHistoryItem(
                    id = "${baseId}_${cuota.numcuota}_${cuota.no}_no",
                    description = prog,
                    loanNumber = loanNumber,
                    installmentNumber = installmentNumber,
                    date = if (fp.isNotBlank()) formatIsoDateSpanish(fp) else "—",
                    amount = formatCordoba(cuota.pp ?: 0.0),
                    status = PaymentStatus.PENDING,
                    sortDateIso = sort
                )
            )
        }
    }
    return rows.sortedByDescending { it.sortDateIso }
}

fun mergePaymentHistoryItems(
    paid: List<PaymentHistoryItem>,
    pending: List<PaymentHistoryItem>
): List<PaymentHistoryItem> =
    (paid + pending).sortedByDescending { it.sortDateIso }

data class PaymentHistoryLists(
    val summary: PaymentHistorySummary,
    val allItems: List<PaymentHistoryItem>,
    val pendingOnly: List<PaymentHistoryItem>,
    val completedOnly: List<PaymentHistoryItem>
)

fun buildPaymentHistoryLists(estadosCuenta: List<EstadoCuentaItemDto>): PaymentHistoryLists {
    val summary = buildPaymentHistorySummary(estadosCuenta)
    val paidCuotas = buildPaidCuotaItems(estadosCuenta)
    val pendingCuotas = buildPendingCuotaItems(estadosCuenta)
    val allItems = mergePaymentHistoryItems(paidCuotas, pendingCuotas)
    return PaymentHistoryLists(
        summary = summary,
        allItems = allItems,
        pendingOnly = pendingCuotas,
        completedOnly = paidCuotas
    )
}
