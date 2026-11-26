package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.canjear_proximamente
import org.jetbrains.compose.resources.painterResource

private val ComingSoonAccent = Color(0xFFF59E0B)

/** Mismo velo que productos bloqueados en [AllRewardsScreen]. */
private val LockedOverlayScrim = Color(0xCC0B1220)

private val CardShape = RoundedCornerShape(14.dp)

/** Proporción del banner en Figma (ancho : alto). */
private const val BANNER_ASPECT_RATIO = 2.35f

@Composable
fun ProductsComingSoonCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(BANNER_ASPECT_RATIO)
                .border(width = 2.dp, color = ComingSoonAccent, shape = CardShape)
                .clip(CardShape)
                .clickable(onClick = onClick),
    ) {
        Image(
            painter = painterResource(Res.drawable.canjear_proximamente),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(LockedOverlayScrim),
        )

        Text(
            text = "Próximamente",
            modifier = Modifier.align(Alignment.Center),
            color = ComingSoonAccent,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}
