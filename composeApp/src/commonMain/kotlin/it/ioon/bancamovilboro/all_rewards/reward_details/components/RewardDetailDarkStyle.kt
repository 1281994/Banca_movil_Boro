package it.ioon.bancamovilboro.all_rewards.reward_details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val RewardDetailDarkCardBg = Color(0xFF191D21)
internal val RewardDetailDarkBorder = Color(0xCC2660F3)
internal val RewardDetailDarkCardShape = RoundedCornerShape(16.dp)

/** Estilo Figma: sombras + borde visible + fondo oscuro. */
internal fun Modifier.rewardDetailDarkCard(): Modifier =
    this
        .shadow(
            elevation = 2.dp,
            shape = RewardDetailDarkCardShape,
            spotColor = RewardDetailDarkBorder,
            ambientColor = RewardDetailDarkBorder,
        )
        .shadow(
            elevation = 3.dp,
            shape = RewardDetailDarkCardShape,
            spotColor = RewardDetailDarkBorder,
            ambientColor = RewardDetailDarkBorder,
        )
        .border(
            width = 1.dp,
            color = RewardDetailDarkBorder,
            shape = RewardDetailDarkCardShape,
        )
        .background(color = RewardDetailDarkCardBg, shape = RewardDetailDarkCardShape)

internal val RewardDetailDarkCardPadding =
    PaddingValues(
        start = 24.dp,
        top = 24.dp,
        end = 24.dp,
        bottom = 24.dp,
    )
