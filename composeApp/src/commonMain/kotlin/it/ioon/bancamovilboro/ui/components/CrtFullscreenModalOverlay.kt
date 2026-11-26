package it.ioon.bancamovilboro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor

@Composable
fun CrtFullscreenModalOverlay(
    showContent: Boolean,
    modalWidthFraction: Float,
    modalHeightFraction: Float,
    centerFlashAlpha: Float,
    isOpening: Boolean,
    isClosing: Boolean,
    canDismiss: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scrimInteraction = remember { MutableInteractionSource() }
    val widthProgress = modalWidthFraction.coerceIn(0f, 1f)
    val heightProgress = modalHeightFraction.coerceIn(0f, 1f)
    val scrimAlpha = 0.65f * ((widthProgress + heightProgress) / 2f).coerceIn(0f, 1f)
    val showCrtLine =
        centerFlashAlpha > 0.01f ||
            ((isOpening || isClosing) && heightProgress <= 0.12f)
    val showModalSurface = showContent && !showCrtLine
    val contentScaleY =
        if (showCrtLine && heightProgress <= 0.12f) {
            0f
        } else {
            ((heightProgress - CRT_LINE_HEIGHT_FRACTION) / (1f - CRT_LINE_HEIGHT_FRACTION))
                .coerceIn(0f, 1f)
        }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = scrimAlpha))
                    .clickable(
                        enabled = canDismiss,
                        interactionSource = scrimInteraction,
                        indication = null,
                        onClick = onDismiss,
                    ),
        )

        Box(modifier = Modifier.fillMaxSize()) {
            if (showModalSurface) {
                Surface(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleY = contentScaleY.coerceAtLeast(0.001f)
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                                alpha = contentScaleY.coerceIn(0.4f, 1f)
                            },
                    color = boroSurfaceSheetColor(),
                ) {
                    content()
                }
            }

            if (showCrtLine || centerFlashAlpha > 0.01f) {
                TvCrtLineEffect(
                    widthFraction = widthProgress,
                    centerFlashAlpha = centerFlashAlpha,
                )
            }
        }
    }
}
