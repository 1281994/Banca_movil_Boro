package it.ioon.bancamovilboro.loyalty_points.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.exitoso
import bancamovilboro.composeapp.generated.resources.icon_eye
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import bancamovilboro.composeapp.generated.resources.container_sin_fondo
import bancamovilboro.composeapp.generated.resources.linea_verde
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.ioon.bancamovilboro.loyalty_points.data.formatLoyaltyPoints
import it.ioon.bancamovilboro.loyalty_points.data.formatLoyaltyPointsWithSign
import it.ioon.bancamovilboro.loyalty_points.model.*
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor
import it.ioon.bancamovilboro.ui.components.CrtFullscreenModalOverlay
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private val BoroGold = Color(0xFFD4A843)
private val BoroLightSlate = Color(0xFF94A3B8)
private val BoroGreen = Color(0xFF10B981)
private val BoroRed = Color(0xFFEF4444)
private val BoroSky = Color(0xFF38BDF8)
private val LoyaltyCardBorder = Color(0xCC2660F3)
private val LoyaltyLightBorder = Color(0xFFE2E8F0)
private val LoyaltyProgressCardShape = RoundedCornerShape(24.dp)
private val LoyaltyChipCardShape = RoundedCornerShape(16.dp)

@Composable
private fun loyaltyCardBorder(): BorderStroke =
    BorderStroke(
        width = 1.dp,
        color = if (boroIsDarkTheme()) LoyaltyCardBorder else LoyaltyLightBorder,
    )

private fun formatWithThousandsSeparator(value: Int): String {
    val negative = value < 0
    val digits = kotlin.math.abs(value).toString()
    val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
    return if (negative) "-$grouped" else grouped
}

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun LoyaltyProgressCard(progress: PointProgress) {
    val interFontFamily = interFontFamily()
    val scheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = LoyaltyProgressCardShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.1f),
            ),
        shape = LoyaltyProgressCardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (boroIsDarkTheme()) Color.Transparent else Color(0xFFFFFFFF),
        ),
        border = loyaltyCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (boroIsDarkTheme()) {
                Image(
                    painter = painterResource(Res.drawable.container_sin_fondo),
                    contentDescription = null,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(LoyaltyProgressCardShape),
                    contentScale = ContentScale.FillBounds,
                )
            }

            Column(
                modifier = Modifier.padding(24.dp),
            ) {
            Text(
                text = progress.currentLoanCreditNumber?.let { creditNumber ->
                    "Progreso de puntos obtenidos en este credito #$creditNumber"
                } ?: "Progreso de puntos obtenidos en este credito",
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    fontFamily = interFontFamily,
                    fontWeight = FontWeight(500),
                    color = boroOnSurfacePrimary(),
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            val totalPointsFromCurrentLoan = progress.totalBonusPointsFromCurrentLoan
            val progressLabelStyle = TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = interFontFamily,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF94A3B8),
            )
            val progressPercentageText = "${(progress.progressPercentage * 100).toInt()}%"

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Cuota ${progress.paidInstallmentsCount}/${progress.totalInstallmentsCount}",
                    style = progressLabelStyle,
                )
                Text(
                    text = buildString {
                        append("Pts obtenido ")
                        append(formatLoyaltyPoints(progress.earnedPointsFromCurrentLoan))
                        append(" / ")
                        append(formatLoyaltyPoints(totalPointsFromCurrentLoan))
                    },
                    style = progressLabelStyle,
                )
                Text(
                    text = progressPercentageText,
                    style = progressLabelStyle.copy(color = boroOnSurfacePrimary()),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(scheme.surfaceVariant, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.progressPercentage)
                        .height(8.dp)
                        .background(BoroGold, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Puntos Actuales",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = formatWithThousandsSeparator(progress.currentPoints),
                        fontSize = 24.sp,
                        lineHeight = 32.sp,
                        fontFamily = interFontFamily,
                        fontWeight = FontWeight.Normal,
                        color = boroOnSurfacePrimary()
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Meta de Puntos",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = formatWithThousandsSeparator(progress.goalPoints),
                        fontSize = 24.sp,
                        lineHeight = 32.sp,
                        fontFamily = interFontFamily,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFD29A21),
                        textAlign = TextAlign.Right
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Acumulados",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = interFontFamily,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = "${formatWithThousandsSeparator(progress.totalAccumulatedPoints)} Puntos",
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    fontFamily = interFontFamily,
                    fontWeight = FontWeight.Normal,
                    color = boroOnSurfacePrimary()
                )
            }
            }
        }
    }
}

@Composable
fun PointHistoryChip(
    item: PointHistoryItem,
    modifier: Modifier = Modifier,
    expandToFullWidth: Boolean = false,
    onCloseRequested: (() -> Unit)? = null,
    onClick: () -> Unit = {},
) {
    val interFontFamily = interFontFamily()
    val cardShape = LoyaltyChipCardShape
    val scheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .shadow(
                elevation = 4.dp,
                spotColor = Color(0x1A000000),
                ambientColor = Color(0x0A000000),
                shape = cardShape
            )
            .shadow(
                elevation = 10.dp,
                spotColor = Color(0x33000000),
                ambientColor = Color(0x00000000),
                shape = cardShape
            )
            .then(
                if (expandToFullWidth) {
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                } else {
                    Modifier
                        .width(287.99615.dp)
                        .height(128.57265.dp)
                }
            )
            .clickable(onClick = onClick)
            .then(modifier),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        shape = cardShape,
        border = loyaltyCardBorder(),
    ) {
        val cardContentArrangement =
            if (expandToFullWidth) Arrangement.spacedBy(8.dp) else Arrangement.SpaceBetween
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = cardContentArrangement
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.programName,
                        fontFamily = interFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Normal,
                        color = boroOnSurfacePrimary(),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.date,
                        fontFamily = interFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Normal,
                        color = BoroLightSlate
                    )
                }

                val percentageBadgeColor =
                    if (item.percentageIsRed) BoroRed.copy(alpha = 0.1f)
                    else BoroGreen.copy(alpha = 0.1f)
                val percentageTextTint = if (item.percentageIsRed) BoroRed else BoroGreen
                val pointsBadgeColor = BoroSky.copy(alpha = 0.14f)
                val pointsLabel = formatLoyaltyPointsWithSign(item.earnedPoints)

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .background(percentageBadgeColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${item.percentage}%",
                            fontFamily = interFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = percentageTextTint
                        )
                    }

                    Row(
                        modifier = Modifier
                            .background(pointsBadgeColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.linea_verde),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            colorFilter = ColorFilter.tint(BoroSky)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = pointsLabel,
                            fontFamily = interFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BoroSky
                        )
                    }
                }
            }

            Text(
                text = item.title,
                fontFamily = interFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Normal,
                color = BoroLightSlate,
                maxLines = 1
            )

            HorizontalDivider(color = scheme.outline.copy(alpha = 0.15f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Puntos ganados ${formatLoyaltyPoints(item.earnedPoints)}",
                    fontFamily = interFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = BoroLightSlate
                )
                onCloseRequested?.let { closeAction ->
                    Row(
                        modifier = Modifier
                            .background(BoroRed.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .clickable(onClick = closeAction),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.icon_eye),
                            contentDescription = "Cerrar detalle",
                            modifier = Modifier.size(12.dp),
                            tint = BoroRed,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreditInstallmentsDetailPanel(
    item: PointHistoryItem,
    onClose: () -> Unit,
    openDelayMillis: Int = 0,
    modifier: Modifier = Modifier,
) {
    val cardScale = remember { Animatable(1f) }
    val cardOffsetY = remember { Animatable(0f) }
    val cardAlpha = remember { Animatable(1f) }
    val cardCollapseX = remember { Animatable(1f) }
    var showList by remember { mutableStateOf(false) }

    LaunchedEffect(item.disbursementId) {
        showList = false
        cardScale.snapTo(0.94f)
        cardOffsetY.snapTo(42f)
        cardAlpha.snapTo(0f)
        cardCollapseX.snapTo(0f)

        if (openDelayMillis > 0) delay(openDelayMillis.toLong())

        coroutineScope {
            launch {
                cardCollapseX.animateTo(
                    1f,
                    animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
                )
            }
            launch {
                cardAlpha.animateTo(
                    1f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                )
            }
        }

        coroutineScope {
            launch {
                cardScale.animateTo(
                    1f,
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                )
            }
            launch {
                cardOffsetY.animateTo(
                    0f,
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                )
            }
        }

        delay(100)
        showList = true
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        shape = RoundedCornerShape(16.dp),
        border = loyaltyCardBorder(),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = cardScale.value * cardCollapseX.value
                            scaleY = cardScale.value
                            translationY = cardOffsetY.value
                            alpha = cardAlpha.value
                        },
            ) {
                PointHistoryChip(
                    item = item,
                    modifier = Modifier.fillMaxWidth(),
                    expandToFullWidth = true,
                    onCloseRequested = onClose,
                    onClick = {},
                )
            }

            AnimatedVisibility(visible = showList) {
                Column(
                    modifier =
                        Modifier
                            .padding(top = 12.dp)
                            .weight(1f, fill = true)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item.installmentPoints.forEach { cuota ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Cuota #${cuota.cuotaNumber ?: "—"}",
                                    fontSize = 13.sp,
                                    color = boroOnSurfacePrimary(),
                                )
                                Text(
                                    text = cuota.date,
                                    fontSize = 12.sp,
                                    color = BoroLightSlate,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = cuota.paymentAmount,
                                    fontSize = 13.sp,
                                    color = boroOnSurfacePrimary(),
                                )
                                Text(
                                    text = "Puntos: ${formatLoyaltyPoints(cuota.earnedPoints)}",
                                    fontSize = 12.sp,
                                    color = BoroSky,
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                    }
                }
            }
        }
    }
}

@Composable
fun RecentPaymentCard(item: PaymentHistoryItem) {
    val interFontFamily = interFontFamily()
    val cardShape = LoyaltyChipCardShape
    val scheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .shadow(
                elevation = 4.dp,
                spotColor = Color(0x1A000000),
                ambientColor = Color(0x0A000000),
                shape = cardShape
            )
            .shadow(
                elevation = 10.dp,
                spotColor = Color(0x33000000),
                ambientColor = Color(0x00000000),
                shape = cardShape
            )
            .width(288.dp)
            .wrapContentHeight(),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        shape = cardShape,
        border = loyaltyCardBorder(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(scheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$",
                        fontFamily = interFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = item.title,
                        fontFamily = interFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Normal,
                        color = boroOnSurfacePrimary(),
                        maxLines = 1
                    )
                    if (item.isSuccess) {
                        Text(
                            text = "Fecha de pago: ${item.fechaPagoFormatted ?: "—"}",
                            fontFamily = interFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        Text(
                            text =
                                "Cuota #${item.cuotaNumber ?: "—"} - Crédito #${item.creditNumber ?: "—"}",
                            fontFamily = interFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    } else {
                        Text(
                            text = item.date,
                            fontFamily = interFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = scheme.outline.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.amount,
                    fontFamily = interFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Normal,
                    color = boroOnSurfacePrimary()
                )
                
                if (item.isSuccess) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(Res.drawable.exitoso),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = BoroGreen
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Exitoso",
                            fontFamily = interFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoyaltyPointsDetailOverlay(
    credit: PointHistoryItem?,
    modalWidthFraction: Float,
    modalHeightFraction: Float,
    centerFlashAlpha: Float = 0f,
    isOpening: Boolean = false,
    isClosing: Boolean = false,
    canDismiss: Boolean,
    onDismiss: () -> Unit,
    onClosePanel: () -> Unit,
) {
    CrtFullscreenModalOverlay(
        showContent = credit != null,
        modalWidthFraction = modalWidthFraction,
        modalHeightFraction = modalHeightFraction,
        centerFlashAlpha = centerFlashAlpha,
        isOpening = isOpening,
        isClosing = isClosing,
        canDismiss = canDismiss,
        onDismiss = onDismiss,
    ) {
        credit?.let { item ->
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(vertical = 8.dp),
            ) {
                CreditInstallmentsDetailPanel(
                    item = item,
                    onClose = onClosePanel,
                    openDelayMillis = 0,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
