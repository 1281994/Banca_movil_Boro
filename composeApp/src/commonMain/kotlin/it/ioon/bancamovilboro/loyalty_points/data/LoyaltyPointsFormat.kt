package it.ioon.bancamovilboro.loyalty_points.data

import kotlin.math.roundToInt

/**
 * Formato legible para puntos de lealtad: entero si no hay fracción, una decimal si aplica (ej. 63.5).
 */
fun formatLoyaltyPoints(value: Double): String {
    val scaled = (value.coerceAtLeast(0.0) * 10).roundToInt()
    val wholePart = scaled / 10
    val decimalPart = scaled % 10
    val grouped =
        wholePart.toString()
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()
    return if (decimalPart == 0) grouped else "$grouped.$decimalPart"
}

fun formatLoyaltyPointsWithSign(value: Double): String {
    val formatted = formatLoyaltyPoints(value)
    return when {
        value > 0 -> "+$formatted"
        value < 0 -> "-${formatLoyaltyPoints(-value)}"
        else -> formatted
    }
}
