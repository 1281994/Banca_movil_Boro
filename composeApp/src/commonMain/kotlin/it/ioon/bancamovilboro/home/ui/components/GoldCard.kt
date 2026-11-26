package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.gold_card

/** Tarjeta **Gold Card** (segundo nivel). */
@Composable
fun GoldCard(
    points: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    LoyaltyTierCard(
        points = points,
        backgroundRes = Res.drawable.gold_card,
        tierLabel = "Gold Card",
        modifier = modifier,
        onClick = onClick,
    )
}
