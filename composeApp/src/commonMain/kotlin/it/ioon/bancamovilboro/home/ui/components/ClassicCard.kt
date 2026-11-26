package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.clasica_card

/** Tarjeta **Classic Card** (primer nivel). */
@Composable
fun ClassicCard(
    points: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    LoyaltyTierCard(
        points = points,
        backgroundRes = Res.drawable.clasica_card,
        tierLabel = "Classic Card",
        modifier = modifier,
        onClick = onClick,
    )
}
