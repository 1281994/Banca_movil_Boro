package it.ioon.bancamovilboro.loyalty_points.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.loyalty_points.model.CreditInstallmentPointItem
import it.ioon.bancamovilboro.loyalty_points.model.PointHistoryItem
import it.ioon.bancamovilboro.loyalty_points.model.PointHistoryType
import it.ioon.bancamovilboro.loyalty_points.model.PaymentHistoryItem
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.my_loans.ui.formatCordoba
import it.ioon.bancamovilboro.my_loans.ui.formatIsoDateSpanish
import kotlin.math.roundToInt

private fun isCuotaCanceladaSi(cancelada: String?) =
    cancelada?.trim().equals("SI", ignoreCase = true)

/**
 * Cuotas pagadas (`cancelada` == SI) para "Todos tus pagos realizados".
 * Muestra `fecha_pago` y el vínculo cuota/crédito en la UI.
 */
fun buildLoyaltyCancelledPaymentCards(estadosCuenta: List<EstadoCuentaItemDto>): List<PaymentHistoryItem> {
    if (estadosCuenta.isEmpty()) return emptyList()

    data class Row(val sort: String, val item: PaymentHistoryItem)
    val creditOrderMap = buildDisbursementOrderMap(estadosCuenta)

    val rows =
        estadosCuenta.flatMap { loan ->
            val creditNumber = creditOrderMap[loan.iddesembolso.orEmpty()]
            val prog = loan.programa?.trim().orEmpty().ifBlank { "—" }
            loan.historial_pagos
                .filter { isCuotaCanceladaSi(it.cancelada) }
                .map { cuota ->
                    val fpRaw = cuota.fecha_pago?.takeIf { it.isNotBlank() }
                    val fuRaw = cuota.fecha_ult_pago?.takeIf { it.isNotBlank() }
                    val fechaPagoFormatted = fpRaw?.let { formatIsoDateSpanish(it) }
                    val fechaUltPagoFormatted = fuRaw?.let { formatIsoDateSpanish(it) }
                    val fechaSort =
                        listOfNotNull(fpRaw, fuRaw).maxOrNull()?.takeIf { it.isNotBlank() }
                            ?: "0000-00-00"
                    val dateLine = fechaUltPagoFormatted ?: fechaPagoFormatted ?: "—"
                    Row(
                        sort = fechaSort,
                        item =
                            PaymentHistoryItem(
                                title = prog,
                                date = dateLine,
                                amount =
                                    formatCordoba(
                                        (cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)
                                    ),
                                isSuccess = true,
                                fechaPagoFormatted = fechaPagoFormatted,
                                fechaUltPagoFormatted = fechaUltPagoFormatted,
                                cuotaNumber = cuota.no ?: cuota.numcuota,
                                creditNumber = creditNumber,
                            )
                    )
                }
        }

    return rows.sortedByDescending { it.sort }.map { it.item }
}

private fun isFidelizacionProgram(programName: String): Boolean =
    programName.equals("FIDELIZACION", ignoreCase = true) ||
        programName.contains("FIDELIZ", ignoreCase = true)

private fun resolveTotalInstallments(loan: EstadoCuentaItemDto): Int =
    loan.total_cuotas?.takeIf { it > 0 }
        ?: loan.plazo?.takeIf { it > 0 }
        ?: loan.historial_pagos
            .mapNotNull { cuota -> cuota.no ?: cuota.numcuota }
            .distinct()
            .size
            .takeIf { it > 0 }
        ?: loan.historial_pagos.size.coerceAtLeast(1)

private fun resolvePaidInstallments(loan: EstadoCuentaItemDto): Int =
    loan.historial_pagos.count { isCuotaCanceladaSi(it.cancelada) }

/**
 * Historial de créditos para la sección "Historial de Puntos Ganados/Canjeados".
 * Reglas:
 * - Mostrar todos los créditos de `estados_cuenta`.
 * - Créditos FIDELIZACION acumulan puntos por cuota pagada (`cancelada` == SI).
 * - El primer crédito que entre a FIDELIZACION gana 10%; los demás FIDELIZACION ganan 15%.
 * - El badge de porcentaje muestra esa tasa (10% o 15%), no el avance de cuotas.
 */
fun buildLoyaltyCreditPointHistory(estadosCuenta: List<EstadoCuentaItemDto>): List<PointHistoryItem> {
    if (estadosCuenta.isEmpty()) return emptyList()

    data class Row(val sort: String, val item: PointHistoryItem)

    val orderMap = buildDisbursementOrderMap(estadosCuenta)
    val fidelizacionRankByDisbursement = buildFidelizacionRankByDisbursement(estadosCuenta, orderMap)
    val rows =
        estadosCuenta
            .map { loan ->
                val id = loan.iddesembolso.orEmpty()
                val loanNumber = orderMap[id] ?: 0
                val programName = loan.programa?.trim().orEmpty().ifBlank { "—" }
                val isFidelizacion = isFidelizacionProgram(programName)
                val fidelizacionRank = fidelizacionRankByDisbursement[id] ?: 0

                val bonusRate =
                    if (isFidelizacion && fidelizacionRank == 1) {
                        0.10
                    } else {
                        0.15
                    }
                val totalBonusPoints =
                    if (isFidelizacion) {
                        (loan.monto_desembolsado ?: 0.0) * bonusRate
                    } else {
                        0.0
                    }

                val totalInstallments = resolveTotalInstallments(loan)
                val paidInstallments = resolvePaidInstallments(loan)

                val pointsPerInstallment =
                    if (isFidelizacion && totalBonusPoints > 0 && totalInstallments > 0) {
                        totalBonusPoints / totalInstallments.toDouble()
                    } else {
                        0.0
                    }

                val earnedPoints =
                    if (isFidelizacion && totalInstallments > 0) {
                        pointsPerInstallment * paidInstallments.toDouble()
                    } else {
                        0.0
                    }

                // Tasa de puntos del préstamo: 10% al primer FIDELIZACION, 15% a los siguientes.
                val bonusPercentage =
                    if (isFidelizacion && fidelizacionRank > 0) {
                        if (fidelizacionRank == 1) 10 else 15
                    } else {
                        0
                    }

                val installmentPoints =
                    loan.historial_pagos
                        .sortedBy { it.no ?: it.numcuota ?: Int.MAX_VALUE }
                        .map { cuota ->
                            val paymentAmount = (cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)
                            val cuotaDateRaw = cuota.fecha_pago?.takeIf { it.isNotBlank() }.orEmpty()
                            val isPaid = isCuotaCanceladaSi(cuota.cancelada)
                            CreditInstallmentPointItem(
                                cuotaNumber = cuota.no ?: cuota.numcuota,
                                date = if (cuotaDateRaw.isNotBlank()) formatIsoDateSpanish(cuotaDateRaw) else "—",
                                paymentAmount = formatCordoba(paymentAmount),
                                earnedPoints = if (isPaid) pointsPerInstallment else 0.0,
                            )
                        }
                val dateRaw =
                    loan.fecha_desembolso?.takeIf { it.isNotBlank() }
                        ?: loan.ult_fecha_pago.orEmpty()
                val formattedDate =
                    if (dateRaw.isNotBlank()) formatIsoDateSpanish(dateRaw) else "—"
                Row(
                    sort = dateRaw.ifBlank { "0000-00-00" },
                    item =
                        PointHistoryItem(
                            title = "Credito #${if (loanNumber > 0) loanNumber else "—"}",
                            date = formattedDate,
                            pointsValue = earnedPoints.roundToInt(),
                            type = PointHistoryType.EARNED,
                            subtitle = "Puntos ganados ${formatLoyaltyPoints(earnedPoints)}",
                            programName = programName,
                            earnedPoints = earnedPoints,
                            percentage = bonusPercentage,
                            percentageIsRed = !isFidelizacion,
                            disbursementId = id,
                            installmentPoints = installmentPoints,
                        ),
                )
            }

    return rows.sortedByDescending { it.sort }.map { it.item }
}

private fun buildFidelizacionRankByDisbursement(
    estadosCuenta: List<EstadoCuentaItemDto>,
    orderMap: Map<String, Int>,
): Map<String, Int> =
    estadosCuenta
        .asSequence()
        .filter { loan -> isFidelizacionProgram(loan.programa?.trim().orEmpty()) }
        .mapNotNull { loan ->
            loan.iddesembolso?.takeIf { it.isNotBlank() }?.let { id ->
                id to (orderMap[id] ?: Int.MAX_VALUE)
            }
        }
        .distinctBy { it.first }
        .sortedBy { it.second }
        .mapIndexed { index, (id, _) -> id to (index + 1) }
        .toMap()
