package it.ioon.bancamovilboro.auth.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.boro_leon
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.delay

/**
 * Splash con GIF de fondo + logo PNG centrado.
 * El GIF se mantiene intacto; el logo entra con una distorsión breve (estirar/contraer) y se estabiliza.
 */
@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    var startAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1_000)
        startAnimation = true
    }

    val transition = updateTransition(targetState = startAnimation, label = "splash_logo_transition")

    val logoAlpha by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 220, easing = LinearOutSlowInEasing) },
        label = "splash_logo_alpha",
    ) { visible ->
        if (visible) 1f else 0f
    }

    val logoScaleX by transition.animateFloat(
        transitionSpec = {
            keyframes {
                durationMillis = 900
                1.42f at 0
                0.72f at 230 using FastOutSlowInEasing
                1.16f at 500 using FastOutSlowInEasing
                0.95f at 700 using FastOutSlowInEasing
                1f at 900 using FastOutSlowInEasing
            }
        },
        label = "splash_logo_scale_x",
    ) { visible ->
        if (visible) 1f else 1.42f
    }

    val logoScaleY by transition.animateFloat(
        transitionSpec = {
            keyframes {
                durationMillis = 900
                0.58f at 0
                1.24f at 230 using FastOutSlowInEasing
                0.90f at 500 using FastOutSlowInEasing
                1.05f at 700 using FastOutSlowInEasing
                1f at 900 using FastOutSlowInEasing
            }
        },
        label = "splash_logo_scale_y",
    ) { visible ->
        if (visible) 1f else 0.58f
    }

    val logoRotation by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 900, easing = FastOutSlowInEasing) },
        label = "splash_logo_rotation",
    ) { visible ->
        if (visible) 0f else -7f
    }

    Box(modifier = modifier.fillMaxSize()) {
        SplashGifBackground(
            modifier = Modifier.fillMaxSize(),
            alwaysGif = true,
        )

        Image(
            painter = painterResource(Res.drawable.boro_leon),
            contentDescription = "Boro",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.Center)
                .width(330.dp)
                .height(165.dp)
                .graphicsLayer {
                    scaleX = logoScaleX
                    scaleY = logoScaleY
                    rotationZ = logoRotation
                }
                .alpha(logoAlpha),
        )
    }
}
