package it.ioon.bancamovilboro.home.model

data class Payment(
    val id: String,
    val description: String,
    /** Una sola línea de fecha si no hay fechas detalladas (cuotas NO). */
    val date: String,
    val amount: String,
    val status: PaymentStatus,
    /** Cuotas `cancelada` SI: `fecha_pago` formateada. */
    val fechaPagoFormatted: String? = null,
    /** Cuotas `cancelada` SI: `fecha_ult_pago` formateada. */
    val fechaUltPagoFormatted: String? = null
)

enum class PaymentStatus {
    SUCCESS, PENDING, FAILED;

    val label: String get() = when (this) {
        SUCCESS -> "Exitoso"
        PENDING -> "Pendiente"
        FAILED  -> "Fallido"
    }
}
