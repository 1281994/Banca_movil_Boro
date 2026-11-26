package it.ioon.bancamovilboro.home.data

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.home.model.Payment
import it.ioon.bancamovilboro.home.model.PaymentStatus
import it.ioon.bancamovilboro.my_loans.ui.formatCordoba
import it.ioon.bancamovilboro.my_loans.ui.formatIsoDateSpanish

private fun isCuotaCanceladaSi(cancelada: String?) =
    cancelada?.trim().equals("SI", ignoreCase = true)

/**
 * Hasta [limit] cuotas recientes con **`cancelada` == SI** (ej. "Si", "SI").
 * Las cuotas con `NO` u otro valor no se incluyen. Orden por fecha más reciente.
 */
fun buildRecentHomePayments(
    estadosCuenta: List<EstadoCuentaItemDto>,
    limit: Int = 5
): List<Payment> {
    if (estadosCuenta.isEmpty() || limit <= 0) return emptyList()

    val rows = mutableListOf<Pair<String, Payment>>()

    estadosCuenta.forEach { loan ->
        val prog = loan.programa?.trim().orEmpty().ifBlank { "—" }
        val idBase = loan.iddesembolso.orEmpty()
        loan.historial_pagos
            .filter { isCuotaCanceladaSi(it.cancelada) }
            .forEach { cuota ->
                val fpRaw = cuota.fecha_pago?.takeIf { it.isNotBlank() }
                val fuRaw = cuota.fecha_ult_pago?.takeIf { it.isNotBlank() }
                val fechaPagoFormatted = fpRaw?.let { formatIsoDateSpanish(it) }
                val fechaUltPagoFormatted = fuRaw?.let { formatIsoDateSpanish(it) }
                val sort =
                    listOfNotNull(fpRaw, fuRaw).maxOrNull()?.takeIf { it.isNotBlank() }
                        ?: "0000-00-00"
                val dateLine = fechaUltPagoFormatted ?: fechaPagoFormatted ?: "—"
                rows.add(
                    sort to
                        Payment(
                            id = "paid_${idBase}_${cuota.numcuota}_${cuota.no}",
                            description = prog,
                            date = dateLine,
                            amount =
                                formatCordoba((cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)),
                            status = PaymentStatus.SUCCESS,
                            fechaPagoFormatted = fechaPagoFormatted,
                            fechaUltPagoFormatted = fechaUltPagoFormatted
                        )
                )
            }
    }

    return rows
        .sortedByDescending { it.first }
        .map { it.second }
        .take(limit)
}
