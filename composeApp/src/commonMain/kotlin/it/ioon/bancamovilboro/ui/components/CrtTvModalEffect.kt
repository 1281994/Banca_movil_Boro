package it.ioon.bancamovilboro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

const val CRT_LINE_HEIGHT_FRACTION = 0.028f

const val CRT_MODAL_OPEN_FLASH_DURATION_MS = 320
const val CRT_MODAL_OPEN_WIDTH_DURATION_MS = 420
const val CRT_MODAL_OPEN_HEIGHT_DURATION_MS = 720
const val CRT_MODAL_CLOSE_HEIGHT_DURATION_MS = 630
const val CRT_MODAL_CLOSE_WIDTH_DURATION_MS = 420
const val CRT_MODAL_CLOSE_FLASH_DURATION_MS = 320

@Composable
fun TvCrtLineEffect(
    widthFraction: Float,
    centerFlashAlpha: Float,
) {
    val lineWidth = widthFraction.coerceIn(0f, 1f)
    if (lineWidth <= 0.001f && centerFlashAlpha <= 0.01f) return

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val safeLineWidth = lineWidth.coerceAtLeast(0.01f)

        Box(
            modifier =
                Modifier
                    .fillMaxWidth(safeLineWidth)
                    .height(22.dp)
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.32f),
                                    Color.White.copy(alpha = 0.18f),
                                    Color.Transparent,
                                ),
                        ),
                    ),
        )

        Box(
            modifier =
                Modifier
                    .fillMaxWidth(safeLineWidth)
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            colorStops =
                                arrayOf(
                                    0f to Color.Transparent,
                                    0.15f to Color.White.copy(alpha = 0.55f),
                                    0.42f to Color.White.copy(alpha = 0.95f),
                                    0.5f to Color.White,
                                    0.58f to Color.White.copy(alpha = 0.95f),
                                    0.85f to Color.White.copy(alpha = 0.55f),
                                    1f to Color.Transparent,
                                ),
                        ),
                    ),
        )

        if (centerFlashAlpha > 0.01f) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .background(
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = centerFlashAlpha),
                                        Color.White.copy(alpha = centerFlashAlpha * 0.65f),
                                        Color.White.copy(alpha = centerFlashAlpha * 0.2f),
                                        Color.Transparent,
                                    ),
                            ),
                        ),
            )
        }
    }
}
