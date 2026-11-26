package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.black_card

/** Tarjeta **Black Card** (tercer nivel). */
@Composable
fun BlackCard(
    points: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    LoyaltyTierCard(
        points = points,
        backgroundRes = Res.drawable.black_card,
        tierLabel = "Black Card",
        modifier = modifier,
        onClick = onClick,
    )
}
