package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.ioon.bancamovilboro.details_of_the_loyalty_process.model.LoyaltyTier

/**
 * Renderiza la tarjeta de lealtad correspondiente al tier actual del cliente.
 */
@Composable
fun LoyaltyCardsCarousel(
    points: Int,
    tier: LoyaltyTier,
    modifier: Modifier = Modifier,
    onTierClick: (LoyaltyTier) -> Unit = {},
) {
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp),
    ) {
        val pageWidth = minOf(LoyaltyTierCardWidth, maxWidth)
        val sidePadding = ((maxWidth - pageWidth) / 2).coerceAtLeast(0.dp)

        when (tier) {
            LoyaltyTier.CLASSIC ->
                ClassicCard(
                    points = points,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = sidePadding),
                    onClick = { onTierClick(tier) },
                )
            LoyaltyTier.GOLD ->
                GoldCard(
                    points = points,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = sidePadding),
                    onClick = { onTierClick(tier) },
                )
            LoyaltyTier.BLACK ->
                BlackCard(
                    points = points,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = sidePadding),
                    onClick = { onTierClick(tier) },
                )
        }
    }
}
