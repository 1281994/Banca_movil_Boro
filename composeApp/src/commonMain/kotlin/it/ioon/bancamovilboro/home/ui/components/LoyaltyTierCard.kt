package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_regular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.launch

private val CardShape = RoundedCornerShape(16.dp)
internal val LoyaltyTierCardWidth = 392.dp
internal val LoyaltyTierCardHeight = 236.dp

internal fun formatLoyaltyPointsWithThousandsSeparator(value: Int): String {
    val sign = if (value < 0) "-" else ""
    val digits = kotlin.math.abs(value).toString().reversed().chunked(3).joinToString(",").reversed()
    return sign + digits
}

/**
 * Tarjeta de nivel de lealtad (layout Figma): PNG de fondo + marca + puntos.
 * Permite giro 3D libre al arrastrar.
 */
@Composable
internal fun LoyaltyTierCard(
    points: Int,
    backgroundRes: DrawableResource,
    tierLabel: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val interRegularFamily =
        FontFamily(Font(Res.font.inter_regular, weight = FontWeight.Normal))
    val interBoldFamily = FontFamily(Font(Res.font.inter_bold, weight = FontWeight.Bold))
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val rotationX = remember { Animatable(0f) }
    val rotationY = remember { Animatable(0f) }
    var isDraggingCard by remember { mutableStateOf(false) }

    Box(
        modifier =
            modifier
                .graphicsLayer {
                    this.rotationX = rotationX.value
                    this.rotationY = rotationY.value
                    cameraDistance = 18f * density
                }
                .shadow(
                    elevation = 2.dp,
                    shape = CardShape,
                    clip = false,
                    spotColor = Color(0xCC000000),
                    ambientColor = Color(0xCC000000),
                )
                .border(
                    width = 0.61837.dp,
                    color = Color(0x33FFFFFF),
                    shape = CardShape,
                )
                .fillMaxWidth()
                .widthIn(max = LoyaltyTierCardWidth)
                .height(LoyaltyTierCardHeight)
                .clip(CardShape)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            isDraggingCard = true
                            scope.launch {
                                rotationX.stop()
                                rotationY.stop()
                            }
                        },
                        onDragEnd = {
                            isDraggingCard = false
                            scope.launch {
                                rotationX.animateTo(
                                    targetValue = 0f,
                                    animationSpec =
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessLow,
                                        ),
                                )
                            }
                            scope.launch {
                                rotationY.animateTo(
                                    targetValue = 0f,
                                    animationSpec =
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessLow,
                                        ),
                                )
                            }
                        },
                        onDragCancel = {
                            isDraggingCard = false
                            scope.launch {
                                rotationX.animateTo(
                                    targetValue = 0f,
                                    animationSpec =
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessLow,
                                        ),
                                )
                            }
                            scope.launch {
                                rotationY.animateTo(
                                    targetValue = 0f,
                                    animationSpec =
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessLow,
                                        ),
                                )
                            }
                        },
                    ) { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            rotationY.snapTo(rotationY.value + dragAmount.x * 0.22f)
                        }
                        scope.launch {
                            rotationX.snapTo(rotationX.value - dragAmount.y * 0.22f)
                        }
                    }
                }
                .pointerInput(onClick) {
                    detectTapGestures(
                        onTap = { onClick?.invoke() },
                    )
                },
    ) {
        Image(
            painter = painterResource(backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp),
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = "B'ORO",
                    style =
                        TextStyle(
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                            fontFamily = interBoldFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xCCFFFFFF),
                        ),
                )
                Text(
                    text = tierLabel,
                    style =
                        TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = interRegularFamily,
                            fontWeight = FontWeight(400),
                            color = Color(0xCCFFFFFF),
                        ),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = "Puntos",
                    style =
                        TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = interRegularFamily,
                            fontWeight = FontWeight(400),
                            color = Color(0xB2FFFFFF),
                        ),
                    textAlign = TextAlign.End,
                )
                Text(
                    text = formatLoyaltyPointsWithThousandsSeparator(points),
                    style =
                        TextStyle(
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                            fontFamily = interBoldFamily,
                            fontWeight = FontWeight(700),
                            color = Color(0xFFFFFFFF),
                        ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
