package it.ioon.bancamovilboro.details_of_the_loyalty_process.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.model.HistorialPagoDto
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.my_loans.ui.formatIsoDateSpanish

data class LoyaltyPointsTimelinePoint(
    val dateIso: String,
    val dateLabel: String,
    val pointsEarned: Double,
    val cumulativePoints: Double,
    val creditLabel: String,
    val installmentLabel: String,
)

data class LoyaltyPointsCreditSummary(
    val creditNumber: Int,
    val creditLabel: String,
    val pointsEarned: Double,
    val cumulativePoints: Double,
    val paidInstallmentsCount: Int,
)

data class LoyaltyPointsTimeline(
    val points: List<LoyaltyPointsTimelinePoint>,
    val creditSummaries: List<LoyaltyPointsCreditSummary>,
    val totalEarnedFromPayments: Double,
)

fun buildLoyaltyPointsEarnedTimeline(estadosCuenta: List<EstadoCuentaItemDto>): LoyaltyPointsTimeline {
    if (estadosCuenta.isEmpty()) {
        return LoyaltyPointsTimeline(emptyList(), emptyList(), 0.0)
    }

    val orderMap = buildDisbursementOrderMap(estadosCuenta)
    val fidelizacionRankByDisbursement = buildFidelizacionRankByDisbursement(estadosCuenta, orderMap)

    data class PaymentRow(
        val sortDate: String,
        val pointsEarned: Double,
        val creditNumber: Int,
        val cuotaNumber: Int?,
    )

    val rows =
        estadosCuenta.flatMap { loan ->
            val loanNumber = orderMap[loan.iddesembolso.orEmpty()] ?: 0
            if (!isFidelizacionProgram(loan.programa)) return@flatMap emptyList()
            val fidelizacionRank = fidelizacionRankByDisbursement[loan.iddesembolso.orEmpty()] ?: 0

            val bonusRate = if (fidelizacionRank == 1) 0.10 else 0.15
            val totalBonusPoints = (loan.monto_desembolsado ?: 0.0) * bonusRate
            val totalInstallments = resolveTotalInstallments(loan)
            if (totalInstallments <= 0 || totalBonusPoints <= 0.0) return@flatMap emptyList()

            val pointsPerInstallment = totalBonusPoints / totalInstallments.toDouble()

            loan.historial_pagos
                .filter { isCuotaCancelled(it) }
                .mapNotNull { cuota ->
                    val sortDate = paymentSortDate(cuota) ?: return@mapNotNull null
                    PaymentRow(
                        sortDate = sortDate,
                        pointsEarned = pointsPerInstallment,
                        creditNumber = loanNumber,
                        cuotaNumber = cuota.no ?: cuota.numcuota,
                    )
                }
        }.sortedWith(compareBy({ it.sortDate }, { it.creditNumber }, { it.cuotaNumber ?: 0 }))

    var cumulative = 0.0
    val timeline =
        rows.map { row ->
            cumulative += row.pointsEarned
            LoyaltyPointsTimelinePoint(
                dateIso = row.sortDate,
                dateLabel = formatIsoDateSpanish(row.sortDate),
                pointsEarned = row.pointsEarned,
                cumulativePoints = cumulative,
                creditLabel =
                    if (row.creditNumber > 0) {
                        "Crédito #${row.creditNumber}"
                    } else {
                        "Crédito"
                    },
                installmentLabel =
                    row.cuotaNumber?.let { "Cuota $it" } ?: "Cuota",
            )
        }

    val creditSummaries = buildCreditPointsSummaries(estadosCuenta, orderMap)

    return LoyaltyPointsTimeline(
        points = timeline,
        creditSummaries = creditSummaries,
        totalEarnedFromPayments = cumulative,
    )
}

private fun buildCreditPointsSummaries(
    estadosCuenta: List<EstadoCuentaItemDto>,
    orderMap: Map<String, Int>,
): List<LoyaltyPointsCreditSummary> {
    val fidelizacionRankByDisbursement = buildFidelizacionRankByDisbursement(estadosCuenta, orderMap)
    var cumulative = 0.0
    return estadosCuenta
        .filter { isFidelizacionProgram(it.programa) }
        .sortedBy { loan -> orderMap[loan.iddesembolso.orEmpty()] ?: Int.MAX_VALUE }
        .mapNotNull { loan ->
            val creditNumber = orderMap[loan.iddesembolso.orEmpty()] ?: 0
            if (creditNumber <= 0) return@mapNotNull null
            val fidelizacionRank = fidelizacionRankByDisbursement[loan.iddesembolso.orEmpty()] ?: 0

            val bonusRate = if (fidelizacionRank == 1) 0.10 else 0.15
            val totalBonusPoints = (loan.monto_desembolsado ?: 0.0) * bonusRate
            val totalInstallments = resolveTotalInstallments(loan)
            if (totalInstallments <= 0 || totalBonusPoints <= 0.0) return@mapNotNull null

            val pointsPerInstallment = totalBonusPoints / totalInstallments.toDouble()
            val paidInstallments =
                loan.historial_pagos.count { isCuotaCancelled(it) }
            if (paidInstallments <= 0) return@mapNotNull null

            val earned = pointsPerInstallment * paidInstallments.toDouble()
            cumulative += earned
            LoyaltyPointsCreditSummary(
                creditNumber = creditNumber,
                creditLabel = "Crédito #$creditNumber",
                pointsEarned = earned,
                cumulativePoints = cumulative,
                paidInstallmentsCount = paidInstallments,
            )
        }
}

private fun isFidelizacionProgram(programa: String?): Boolean {
    val name = programa?.trim().orEmpty()
    return name.equals("FIDELIZACION", ignoreCase = true) ||
        name.contains("FIDELIZ", ignoreCase = true)
}

private fun isCuotaCancelled(cuota: HistorialPagoDto): Boolean =
    cuota.cancelada?.trim().equals("SI", ignoreCase = true) == true

private fun paymentSortDate(cuota: HistorialPagoDto): String? =
    cuota.fecha_ult_pago?.trim()?.takeIf { it.isNotBlank() }
        ?: cuota.fecha_pago?.trim()?.takeIf { it.isNotBlank() }

private fun resolveTotalInstallments(loan: EstadoCuentaItemDto): Int =
    loan.total_cuotas?.takeIf { it > 0 }
        ?: loan.plazo?.takeIf { it > 0 }
        ?: loan.historial_pagos
            .mapNotNull { cuota -> cuota.no ?: cuota.numcuota }
            .distinct()
            .size
            .takeIf { it > 0 }
        ?: loan.historial_pagos.size.coerceAtLeast(1)

private fun buildFidelizacionRankByDisbursement(
    estadosCuenta: List<EstadoCuentaItemDto>,
    orderMap: Map<String, Int>,
): Map<String, Int> =
    estadosCuenta
        .asSequence()
        .filter { loan -> isFidelizacionProgram(loan.programa) }
        .mapNotNull { loan ->
            loan.iddesembolso?.takeIf { it.isNotBlank() }?.let { id ->
                id to (orderMap[id] ?: Int.MAX_VALUE)
            }
        }
        .distinctBy { it.first }
        .sortedBy { it.second }
        .mapIndexed { index, (id, _) -> id to (index + 1) }
        .toMap()
