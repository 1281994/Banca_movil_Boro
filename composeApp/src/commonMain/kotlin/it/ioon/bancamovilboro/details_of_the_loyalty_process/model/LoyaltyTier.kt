package it.ioon.bancamovilboro.details_of_the_loyalty_process.model

/**
 * Nivel de tarjeta de lealtad. Define qué bloques de la pantalla de detalle están desbloqueados.
 */
enum class LoyaltyTier {
    CLASSIC,
    GOLD,
    BLACK;

    val memberTitle: String
        get() =
            when (this) {
                CLASSIC -> "Miembro Principiante"
                GOLD -> "Miembro oro"
                BLACK -> "Miembro VIP"
            }

    val nextLevelLabel: String
        get() =
            when (this) {
                CLASSIC -> "Principiante"
                GOLD -> "Oro Élite"
                BLACK -> "VIP"
            }

    val cardTierLabel: String
        get() =
            when (this) {
                CLASSIC -> "Clásica"
                GOLD -> "Gold Card"
                BLACK -> "Black card"
            }

    val isStreakUnlocked: Boolean
        get() = this != CLASSIC

    val isBenefitsUnlocked: Boolean
        get() = this != CLASSIC

    val isRewardsBannerUnlocked: Boolean
        get() = this != CLASSIC

    val unlockedBenefitsCount: Int?
        get() =
            when (this) {
                CLASSIC -> null
                GOLD, BLACK -> 2
            }

    val progressToNextLevel: Float
        get() =
            when (this) {
                CLASSIC -> 0.45f
                GOLD -> 0.82f
                BLACK -> 0.92f
            }

    companion object {
        fun fromCarouselPage(page: Int): LoyaltyTier =
            when (page) {
                1 -> GOLD
                2 -> BLACK
                else -> CLASSIC
            }
    }
}
