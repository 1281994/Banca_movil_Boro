package it.ioon.bancamovilboro.details_of_the_loyalty_process.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.calendar
import bancamovilboro.composeapp.generated.resources.canasta_basica_de_alimentos
import bancamovilboro.composeapp.generated.resources.container_sin_fondo
import bancamovilboro.composeapp.generated.resources.gift
import bancamovilboro.composeapp.generated.resources.flama_congelada
import bancamovilboro.composeapp.generated.resources.icon_eye
import bancamovilboro.composeapp.generated.resources.forward
import bancamovilboro.composeapp.generated.resources.gold_bars
import bancamovilboro.composeapp.generated.resources.grafico_barras
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import bancamovilboro.composeapp.generated.resources.lock
import bancamovilboro.composeapp.generated.resources.estrella_azul
import bancamovilboro.composeapp.generated.resources.stairs_up
import bancamovilboro.composeapp.generated.resources.vip
import bancamovilboro.composeapp.generated.resources.volcano
import it.ioon.bancamovilboro.all_rewards.components.RewardProductImage
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.ui.SplashGifBackgroundImpl
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.LoyaltyStreakData
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.LoyaltyStreakHistoryEntry
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.LoyaltyStreakLoanGroup
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.LoyaltyStreakWeekStatus
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.formatStreakWeeksLabel
import it.ioon.bancamovilboro.details_of_the_loyalty_process.model.LoyaltyTier
import it.ioon.bancamovilboro.my_loans.ui.daysFromTodayTo
import it.ioon.bancamovilboro.my_loans.ui.formatCordoba
import it.ioon.bancamovilboro.my_loans.ui.formatIsoDateSpanish
import it.ioon.bancamovilboro.theme.BoroDarkCardContainer
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val BoroGold = Color(0xFFD4A843)
private val BoroGifBadgeBg = Color(0xFF001B48)
private val BoroSlate = Color(0xFF94A3B8)
private val BoroOrange = Color(0xFFF59E0B)
private val StreakEyeRed = Color(0xFFEF4444)
private val StreakStatusGreen = Color(0xFF10B981)
private val DetailCardShape = RoundedCornerShape(16.dp)
/** Altura uniforme de las 4 cards del dashboard (2×2). */
internal val LoyaltyDashboardTileHeight = 168.dp
private const val FLAME_GIF_RESOURCE_PATH = "drawable/flama_animada.gif"
private const val REWARD_GIF_RESOURCE_PATH = "drawable/regalo_animado.gif"

private object FlameGifCache {
    var bytes: ByteArray? = null
}

private object RewardGifCache {
    var bytes: ByteArray? = null
}

private fun tierBorderColor(tier: LoyaltyTier): Color =
    when (tier) {
        LoyaltyTier.CLASSIC -> Color(0xFF2660F3)
        LoyaltyTier.GOLD -> Color(0xFFD29A21)
        LoyaltyTier.BLACK -> Color(0xCC9EA8B7)
    }

private fun tierProgressColor(tier: LoyaltyTier): Color =
    when (tier) {
        LoyaltyTier.CLASSIC -> Color(0xFF2660F3)
        LoyaltyTier.GOLD -> Color(0xFFD29A21)
        LoyaltyTier.BLACK -> Color(0xCC9EA8B7)
    }

@Composable
private fun loyaltyPrimaryTextColor(): Color =
    if (boroIsDarkTheme()) Color.White else Color(0xFF1F2E54)

@Composable
private fun detailInterFont(): FontFamily =
    FontFamily(
        Font(Res.font.inter_regular, weight = FontWeight.Normal),
        Font(Res.font.inter_medium, weight = FontWeight.Medium),
        Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
        Font(Res.font.inter_bold, weight = FontWeight.Bold),
    )

/**
 * @param animated `true` = racha a tiempo (llama GIF); `false` = tarde/perdida (PNG hielo).
 */
@Composable
private fun StreakWeekFlameIcon(
    animated: Boolean,
    modifier: Modifier = Modifier,
) {
    if (animated) {
        AnimatedFlameIcon(modifier = modifier)
    } else {
        Image(
            painter = painterResource(Res.drawable.flama_congelada),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun AnimatedFlameIcon(modifier: Modifier = Modifier) {
    var bytes by remember { mutableStateOf(FlameGifCache.bytes) }
    LaunchedEffect(Unit) {
        if (FlameGifCache.bytes == null) {
            FlameGifCache.bytes =
                withContext(Dispatchers.Default) {
                    Res.readBytes(FLAME_GIF_RESOURCE_PATH)
                }
        }
        bytes = FlameGifCache.bytes
    }
    val gifBytes = bytes
    if (gifBytes == null) {
        Box(modifier = modifier)
    } else {
        Box(modifier = modifier.clip(RoundedCornerShape(6.dp)).background(BoroGifBadgeBg)) {
            SplashGifBackgroundImpl(
                bytes = gifBytes,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun AnimatedRewardGiftBadge(
    onClick: () -> Unit,
    onPositionInWindowChanged: (Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    var bytes by remember { mutableStateOf(RewardGifCache.bytes) }
    LaunchedEffect(Unit) {
        if (RewardGifCache.bytes == null) {
            RewardGifCache.bytes =
                withContext(Dispatchers.Default) {
                    Res.readBytes(REWARD_GIF_RESOURCE_PATH)
                }
        }
        bytes = RewardGifCache.bytes
    }
    val gifBytes = bytes
    Box(
        modifier =
            modifier
                .size(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(BoroGifBadgeBg)
                .onGloballyPositioned { coordinates ->
                    val position = coordinates.positionInWindow()
                    onPositionInWindowChanged(
                        Offset(
                            x = position.x + coordinates.size.width / 2f,
                            y = position.y + coordinates.size.height / 2f,
                        ),
                    )
                }
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (gifBytes == null) {
            Box(modifier = Modifier.fillMaxSize().background(BoroGold.copy(alpha = 0.22f)))
        } else {
            SplashGifBackgroundImpl(
                bytes = gifBytes,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun LoyaltyLevelProgressCard(
    tier: LoyaltyTier,
    currentPoints: Int = 0,
    rewardPointCosts: List<Int> = emptyList(),
    isRewardDataReady: Boolean = true,
    nextRewardProduct: RewardProduct? = null,
    onRewardGiftClick: ((Offset) -> Unit)? = null,
    expandToFullWidth: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val inter = detailInterFont()
    val borderColor = tierBorderColor(tier)
    val progressColor = tierProgressColor(tier)
    val progressData =
        calculateRewardProgress(
            currentPoints = currentPoints,
            rewardPointCosts = rewardPointCosts,
            isRewardDataReady = isRewardDataReady,
        )
    val progressValue = progressData.progress
    var giftCenterInWindow by remember { mutableStateOf<Offset?>(null) }
    val levelLabelColor =
        when (tier) {
            LoyaltyTier.CLASSIC -> Color(0xFF2660F3)
            LoyaltyTier.GOLD -> BoroGold
            LoyaltyTier.BLACK -> Color(0xFF93C5FD)
        }
    val tierProgressIcon =
        when (tier) {
            LoyaltyTier.CLASSIC -> Res.drawable.stairs_up
            LoyaltyTier.GOLD -> Res.drawable.gold_bars
            LoyaltyTier.BLACK -> Res.drawable.vip
        }
    val cardHeight = if (expandToFullWidth) 165.dp else 188.dp

    Card(
        modifier =
            modifier
                .shadow(
                    elevation = 4.dp,
                    spotColor = borderColor,
                    ambientColor = borderColor,
                    shape = DetailCardShape,
                )
                .shadow(
                    elevation = 10.dp,
                    spotColor = borderColor,
                    ambientColor = borderColor,
                    shape = DetailCardShape,
                )
                .then(
                    if (expandToFullWidth) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier.width(378.dp)
                    },
                )
                .height(cardHeight),
        shape = DetailCardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF181B1E)),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(Res.drawable.container_sin_fondo),
                contentDescription = null,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(DetailCardShape),
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = 23.99082.dp,
                            top = 23.99083.dp,
                            end = 23.99084.dp,
                            bottom = 23.99083.dp,
                        ),
            ) {
                Text(
                    text = "Desbloquea un Producto",
                    style =
                        TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 27.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFFFFFFF),
                        ),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val highlightedMessage =
                        remember(progressData.message, progressData.missingPointsLabel, progressColor) {
                            val pointsLabel = progressData.missingPointsLabel
                            if (pointsLabel.isNullOrBlank()) {
                                buildAnnotatedString { append(progressData.message) }
                            } else {
                                val start = progressData.message.indexOf(pointsLabel)
                                if (start < 0) {
                                    buildAnnotatedString { append(progressData.message) }
                                } else {
                                    buildAnnotatedString {
                                        append(progressData.message.substring(0, start))
                                        withStyle(
                                            SpanStyle(
                                                color = progressColor,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ) {
                                            append(pointsLabel)
                                        }
                                        append(progressData.message.substring(start + pointsLabel.length))
                                    }
                                }
                            }
                        }
                    Text(
                        text = highlightedMessage,
                        modifier = Modifier.weight(1f),
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF94A3B8),
                            ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        modifier = Modifier.padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (nextRewardProduct != null) {
                            AnimatedRewardGiftBadge(
                                onClick = {
                                    giftCenterInWindow?.let { center ->
                                        onRewardGiftClick?.invoke(center)
                                    }
                                },
                                onPositionInWindowChanged = { center -> giftCenterInWindow = center },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(end = 44.dp)
                            .height(13.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(progressValue)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(24.dp))
                                .background(progressColor),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 44.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = progressData.currentPercentageLabel,
                        style =
                            TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.86f),
                            ),
                        maxLines = 1,
                    )
                    Text(
                        text = progressData.missingPercentageLabel,
                        style =
                            TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.SemiBold,
                                color = levelLabelColor,
                            ),
                        maxLines = 1,
                        textAlign = TextAlign.End,
                    )
                }
            }
            Image(
                painter = painterResource(tierProgressIcon),
                contentDescription = null,
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 14.dp)
                        .size(36.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
fun RewardProductPreviewCard(
    tier: LoyaltyTier,
    product: RewardProduct,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inter = detailInterFont()
    Card(
        modifier = modifier.fillMaxWidth(0.92f),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (boroIsDarkTheme()) Color(0xFF111418) else Color.White),
        border = BorderStroke(1.dp, tierBorderColor(tier)),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RewardProductImage(
                imageUrl = product.imageUrl,
                fallback = product.imageRes ?: Res.drawable.canasta_basica_de_alimentos,
                contentDescription = product.title,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(14.dp)),
            )
            Text(
                text = "Producto a desbloquear",
                style =
                    TextStyle(
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.Medium,
                        color = BoroSlate,
                    ),
            )
            Text(
                text = product.title,
                style =
                    TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.SemiBold,
                        color = loyaltyPrimaryTextColor(),
                    ),
            )
            Text(
                text = "${formatPoints(product.points)} pts",
                style =
                    TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.ExtraBold,
                        color = tierProgressColor(tier),
                    ),
            )
            Text(
                text =
                    product.description
                        .takeIf { it.isNotBlank() }
                        ?: "Este producto estará disponible cuando alcances los puntos requeridos.",
                style =
                    TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.Normal,
                        color = BoroSlate,
                    ),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(tierProgressColor(tier))
                        .clickable { onClose() }
                        .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Cerrar",
                    style =
                        TextStyle(
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        ),
                )
            }
        }
    }
}

@Composable
fun LoyaltyPointsEarnedTile(
    tier: LoyaltyTier,
    pointsThisMonth: Int = 0,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val inter = detailInterFont()
    val primaryTextColor = loyaltyPrimaryTextColor()
    val cardInteractionSource = remember { MutableInteractionSource() }
    val density = LocalDensity.current.density
    DetailSurfaceCard(
        modifier =
            modifier
                .graphicsLayer {
                    // Tarjeta con inclinacion sutil para dar sensacion 3D.
                    rotationX = 7f
                    rotationY = -7f
                    cameraDistance = 20f * density
                }
                .clickable(
                    interactionSource = cardInteractionSource,
                    indication = null,
                    onClick = onClick,
                ),
        borderColor = tierBorderColor(tier),
        fillMaxHeight = true,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.estrella_azul),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "Puntos ganados",
                    style =
                        TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryTextColor,
                        ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatPoints(pointsThisMonth),
                        style =
                            TextStyle(
                                fontSize = 28.sp,
                                lineHeight = 32.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryTextColor,
                            ),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Actualmente",
                        style =
                            TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF94A3B8),
                            ),
                    )
                }
                Image(
                    painter = painterResource(Res.drawable.grafico_barras),
                    contentDescription = null,
                    modifier = Modifier.size(width = 64.dp, height = 44.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@Composable
fun LoyaltyStreakTile(
    tier: LoyaltyTier,
    streakData: LoyaltyStreakData = LoyaltyStreakData(),
    onViewHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val primaryTextColor = loyaltyPrimaryTextColor()
    val streakWeeks = streakData.streakWeeks
    val isStreakActive = streakData.isStreakActive
    val weekFlames = streakData.weekFlames
    LockedFeatureTile(
        modifier = modifier,
        borderColor = tierBorderColor(tier),
        isUnlocked = tier.isStreakUnlocked,
        lockedMessage = "Sube de nivel para\ndesbloquear la racha",
        fillMaxHeight = true,
    ) {
        val inter = detailInterFont()
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .then(
                        if (tier.isStreakUnlocked) {
                            Modifier.clickable(onClick = onViewHistory)
                        } else {
                            Modifier
                        },
                    ),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    StreakWeekFlameIcon(
                        animated = isStreakActive,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = "Racha Activa",
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryTextColor,
                            ),
                    )
                }
                if (tier.isStreakUnlocked) {
                    Row(
                        modifier =
                            Modifier
                                .background(StreakEyeRed.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .clickable(onClick = onViewHistory),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.icon_eye),
                            contentDescription = "Ver historial de rachas",
                            modifier = Modifier.size(12.dp),
                            tint = StreakEyeRed,
                        )
                    }
                }
            }
            Column {
                Text(
                    text = formatStreakWeeksLabel(streakWeeks),
                    style =
                        TextStyle(
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryTextColor,
                        ),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (weekFlames.isEmpty()) {
                        StreakWeekFlameIcon(
                            animated = isStreakActive,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        weekFlames.forEach { animated ->
                            StreakWeekFlameIcon(
                                animated = animated,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoyaltyStreakHistoryPanel(
    loanGroups: List<LoyaltyStreakLoanGroup>,
    onClose: () -> Unit,
    listContentReady: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val inter = detailInterFont()
    val primaryTextColor = loyaltyPrimaryTextColor()
    val mutedColor = Color(0xFF94A3B8)
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Historial de rachas",
                style =
                    TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryTextColor,
                    ),
            )
            Row(
                modifier =
                    Modifier
                        .background(StreakEyeRed.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clickable(onClick = onClose),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.icon_eye),
                    contentDescription = "Cerrar historial",
                    modifier = Modifier.size(12.dp),
                    tint = StreakEyeRed,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Semanas por préstamo y cuota según tus fechas de pago.",
            style =
                TextStyle(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontFamily = inter,
                    fontWeight = FontWeight.Normal,
                    color = mutedColor,
                ),
        )
        Spacer(modifier = Modifier.height(16.dp))
        when {
            loanGroups.isEmpty() -> {
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No hay historial de rachas disponible.",
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                fontFamily = inter,
                                color = mutedColor,
                                textAlign = TextAlign.Center,
                            ),
                    )
                }
            }
            listContentReady -> {
                LoyaltyStreakHistoryLazyList(
                    loanGroups = loanGroups,
                    inter = inter,
                    primaryTextColor = primaryTextColor,
                    mutedColor = mutedColor,
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                )
            }
            else -> {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

private sealed interface StreakHistoryListItem {
    val key: String

    data class LoanHeader(
        val group: LoyaltyStreakLoanGroup,
    ) : StreakHistoryListItem {
        override val key: String = "header-${group.loanLabel}"
    }

    data class EntryRow(
        val groupLabel: String,
        val entry: LoyaltyStreakHistoryEntry,
        val showDivider: Boolean,
        val isLastInGroup: Boolean,
    ) : StreakHistoryListItem {
        override val key: String = "entry-$groupLabel-${entry.installmentLabel}"
    }
}

private fun buildStreakHistoryListItems(
    loanGroups: List<LoyaltyStreakLoanGroup>,
): List<StreakHistoryListItem> =
    buildList {
        loanGroups.forEach { group ->
            add(StreakHistoryListItem.LoanHeader(group))
            group.entries.forEachIndexed { index, entry ->
                add(
                    StreakHistoryListItem.EntryRow(
                        groupLabel = group.loanLabel,
                        entry = entry,
                        showDivider = index > 0,
                        isLastInGroup = index == group.entries.lastIndex,
                    ),
                )
            }
        }
    }

@Composable
private fun LoyaltyStreakHistoryLazyList(
    loanGroups: List<LoyaltyStreakLoanGroup>,
    inter: FontFamily,
    primaryTextColor: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier,
) {
    val listItems = remember(loanGroups) { buildStreakHistoryListItems(loanGroups) }
    val cardColor = if (boroIsDarkTheme()) BoroDarkCardContainer else Color.White

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(
            items = listItems,
            key = { it.key },
        ) { item ->
            when (item) {
                is StreakHistoryListItem.LoanHeader -> {
                    LoyaltyStreakLoanHistoryHeader(
                        group = item.group,
                        inter = inter,
                        primaryTextColor = primaryTextColor,
                        mutedColor = mutedColor,
                        cardColor = cardColor,
                    )
                }
                is StreakHistoryListItem.EntryRow -> {
                    LoyaltyStreakHistoryEntryContainer(
                        entry = item.entry,
                        showDivider = item.showDivider,
                        isLastInGroup = item.isLastInGroup,
                        inter = inter,
                        primaryTextColor = primaryTextColor,
                        mutedColor = mutedColor,
                        cardColor = cardColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun LoyaltyStreakLoanHistoryHeader(
    group: LoyaltyStreakLoanGroup,
    inter: FontFamily,
    primaryTextColor: Color,
    mutedColor: Color,
    cardColor: Color,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = group.loanLabel,
                style =
                    TextStyle(
                        fontSize = 16.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryTextColor,
                    ),
            )
            Text(
                text = group.loanStatus,
                style =
                    TextStyle(
                        fontSize = 12.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.Medium,
                        color = mutedColor,
                    ),
            )
        }
    }
}

@Composable
private fun LoyaltyStreakHistoryEntryContainer(
    entry: LoyaltyStreakHistoryEntry,
    showDivider: Boolean,
    isLastInGroup: Boolean,
    inter: FontFamily,
    primaryTextColor: Color,
    mutedColor: Color,
    cardColor: Color,
) {
    val shape =
        if (isLastInGroup) {
            RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
        } else {
            RoundedCornerShape(0.dp)
        }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            if (showDivider) {
                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }
            LoyaltyStreakHistoryEntryRow(
                entry = entry,
                inter = inter,
                primaryTextColor = primaryTextColor,
                mutedColor = mutedColor,
            )
        }
    }
}

@Composable
private fun LoyaltyStreakHistoryEntryRow(
    entry: LoyaltyStreakHistoryEntry,
    inter: FontFamily,
    primaryTextColor: Color,
    mutedColor: Color,
) {
    val statusColor = streakStatusColor(entry.status)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StreakWeekFlameIcon(
            animated = entry.showAnimatedFlame,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.installmentLabel,
                style =
                    TextStyle(
                        fontSize = 14.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryTextColor,
                    ),
            )
            Text(
                text = "Vence: ${entry.dueDateLabel}",
                style =
                    TextStyle(
                        fontSize = 12.sp,
                        fontFamily = inter,
                        color = mutedColor,
                    ),
            )
            entry.paidDateLabel?.let { paid ->
                Text(
                    text = "Pagado: $paid",
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            fontFamily = inter,
                            color = mutedColor,
                        ),
                )
            }
        }
        Text(
            text = entry.statusLabel,
            style =
                TextStyle(
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontFamily = inter,
                    fontWeight = FontWeight.Medium,
                    color = statusColor,
                    textAlign = TextAlign.End,
                ),
            modifier = Modifier.width(92.dp),
        )
    }
}

private fun streakStatusColor(status: LoyaltyStreakWeekStatus): Color =
    when (status) {
        LoyaltyStreakWeekStatus.ON_TIME,
        LoyaltyStreakWeekStatus.PENDING_ACTIVE,
        -> StreakStatusGreen
        LoyaltyStreakWeekStatus.UPCOMING -> Color(0xFF94A3B8)
        LoyaltyStreakWeekStatus.LATE,
        LoyaltyStreakWeekStatus.LOST,
        -> StreakEyeRed
    }

@Composable
fun LoyaltyNextPaymentTile(
    tier: LoyaltyTier,
    estadosCuenta: List<EstadoCuentaItemDto> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val inter = detailInterFont()
    val accentColor = tierProgressColor(tier)
    val primaryTextColor = loyaltyPrimaryTextColor()
    val nextPaymentData = remember(estadosCuenta) { buildNextPaymentData(estadosCuenta) }
    DetailSurfaceCard(
        modifier = modifier,
        borderColor = tierBorderColor(tier),
        fillMaxHeight = true,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.calendar),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = "Próximo pago",
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryTextColor,
                            ),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = nextPaymentData.dateLabel,
                    style =
                        TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryTextColor,
                        ),
                )
                Text(
                    text = nextPaymentData.daysLabel,
                    style =
                        TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 16.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                        ),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Monto a pagar",
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF94A3B8),
                        ),
                )
                Text(
                    text = nextPaymentData.amountLabel,
                    style =
                        TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryTextColor,
                        ),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.95f)),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(nextPaymentData.progress)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(accentColor),
                )
            }
        }
    }
}

private data class LoyaltyNextPaymentData(
    val dateLabel: String,
    val daysLabel: String,
    val amountLabel: String,
    val progress: Float,
)

private fun buildNextPaymentData(estadosCuenta: List<EstadoCuentaItemDto>): LoyaltyNextPaymentData {
    val pendingLoans =
        estadosCuenta.filter { it.estado?.trim().equals("PENDIENTE", ignoreCase = true) }

    val nextPending =
        pendingLoans
            .mapNotNull { loan ->
                val nextCuota =
                    loan.historial_pagos
                        .filter { !it.cancelada.equals("SI", ignoreCase = true) }
                        .filter { !it.fecha_pago.isNullOrBlank() }
                        .minByOrNull { it.fecha_pago ?: "9999-99-99" }
                        ?: return@mapNotNull null
                loan to nextCuota
            }.minByOrNull { (_, cuota) -> cuota.fecha_pago ?: "9999-99-99" }

    if (nextPending == null) {
        return LoyaltyNextPaymentData(
            dateLabel = "—",
            daysLabel = "Sin pagos pendientes",
            amountLabel = "C$ 0",
            progress = 0f,
        )
    }

    val (loan, cuota) = nextPending
    val fechaPago = cuota.fecha_pago.orEmpty()
    val daysRemaining = daysFromTodayTo(fechaPago)
    val daysLabel =
        when {
            daysRemaining == null -> "—"
            daysRemaining > 0 -> "En $daysRemaining días"
            daysRemaining == 0 -> "Hoy"
            else -> "Vencida hace ${-daysRemaining} días"
        }

    val nextAmount = (cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)
    val capitalPagado =
        loan.historial_pagos
            .filter { it.cancelada.equals("SI", ignoreCase = true) }
            .sumOf { it.pp ?: 0.0 }
    val totalDesembolsado = loan.monto_desembolsado ?: 0.0
    val progress =
        if (totalDesembolsado <= 0.0) {
            0f
        } else {
            (capitalPagado / totalDesembolsado).toFloat().coerceIn(0f, 1f)
        }

    return LoyaltyNextPaymentData(
        dateLabel = if (fechaPago.isBlank()) "—" else formatIsoDateSpanish(fechaPago),
        daysLabel = daysLabel,
        amountLabel = formatCordoba(nextAmount),
        progress = progress,
    )
}

@Composable
fun LoyaltyBenefitsTile(
    tier: LoyaltyTier,
    unlockedProductsCount: Int? = null,
    onViewAll: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val primaryTextColor = loyaltyPrimaryTextColor()
    LockedFeatureTile(
        modifier = modifier,
        borderColor = tierBorderColor(tier),
        isUnlocked = tier.isBenefitsUnlocked,
        lockedMessage = "Sube de nivel para\nobtener beneficios",
        fillMaxHeight = true,
    ) {
        val inter = detailInterFont()
        val countLabel = unlockedProductsCount?.toString() ?: "—"
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.gift),
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    contentScale = ContentScale.Fit,
                )
                Text(
                    text = "Beneficios\ndesbloqueados",
                    style =
                        TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryTextColor,
                        ),
                )
            }
            Column {
                Text(
                    text = countLabel,
                    style =
                        TextStyle(
                            fontSize = 40.sp,
                            lineHeight = 40.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFD29A21),
                        ),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ver todos",
                    modifier = Modifier.clickable(onClick = onViewAll),
                    style =
                        TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFFFFAE00),
                        ),
                )
            }
        }
    }
}

@Composable
fun LoyaltyRewardsBanner(
    tier: LoyaltyTier,
    onViewRewards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = tierBorderColor(tier)
    LockedFeatureTile(
        modifier =
            modifier
                .height(164.dp)
                .then(
                    if (tier.isRewardsBannerUnlocked) {
                        Modifier.clickable(onClick = onViewRewards)
                    } else {
                        Modifier
                    },
                ),
        borderColor = borderColor,
        isUnlocked = tier.isRewardsBannerUnlocked,
        lockedMessage = "Sube de nivel para\nver tus recompensas",
        fillMaxHeight = true,
    ) {
        val inter = detailInterFont()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
            ) {
                Text(
                    text = "¡Sigue creciendo!",
                    style =
                        TextStyle(
                            fontSize = 17.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = boroOnSurfacePrimary(),
                        ),
                )
                Text(
                    text = "Mantén tu racha y alcanza recompensas exclusivas",
                    style =
                        TextStyle(
                            fontSize = 14.sp,
                            fontFamily = inter,
                            color = BoroSlate,
                        ),
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(0.88f)
                            .height(50.dp)
                            .border(1.2.dp, borderColor, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF191D21))
                            .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Ver recompensas",
                            style =
                                TextStyle(
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = inter,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                ),
                        )
                        Image(
                            painter = painterResource(Res.drawable.forward),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            }
            Image(
                painter = painterResource(Res.drawable.volcano),
                contentDescription = null,
                modifier =
                    Modifier
                        .padding(start = 14.dp)
                        .size(96.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun LockedFeatureTile(
    isUnlocked: Boolean,
    lockedMessage: String,
    borderColor: Color,
    modifier: Modifier = Modifier,
    fillMaxHeight: Boolean = false,
    content: @Composable () -> Unit,
) {
    DetailSurfaceCard(
        modifier = modifier,
        borderColor = borderColor,
        fillMaxHeight = fillMaxHeight,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .alpha(if (isUnlocked) 1f else 0.25f),
            ) {
                content()
            }
            if (!isUnlocked) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Image(
                        painter = painterResource(Res.drawable.lock),
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = lockedMessage,
                        style =
                            TextStyle(
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                fontFamily = detailInterFont(),
                                fontWeight = FontWeight.SemiBold,
                                color = if (boroIsDarkTheme()) Color(0xFFFFAE00) else Color(0xFF1F2E54),
                                textAlign = TextAlign.Center,
                            ),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSurfaceCard(
    borderColor: Color,
    modifier: Modifier = Modifier,
    fillMaxHeight: Boolean = false,
    content: @Composable () -> Unit,
) {
    val bg = if (boroIsDarkTheme()) BoroDarkCardContainer else Color.White
    val cardModifier =
        modifier
            .fillMaxWidth()
            .then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier)
    Card(
        modifier = cardModifier,
        shape = DetailCardShape,
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier)
                    .padding(16.dp),
        ) {
            content()
        }
    }
}

private fun formatPoints(value: Int): String {
    val digits = kotlin.math.abs(value).toString().reversed().chunked(3).joinToString(",").reversed()
    return digits
}

private data class RewardProgressData(
    val progress: Float,
    val message: String,
    val missingPointsLabel: String?,
    val currentPercentageLabel: String,
    val missingPercentageLabel: String,
)

private fun calculateRewardProgress(
    currentPoints: Int,
    rewardPointCosts: List<Int>,
    isRewardDataReady: Boolean,
): RewardProgressData {
    if (!isRewardDataReady) {
        return RewardProgressData(
            progress = 0f,
            message = "Calculando progreso...",
            missingPointsLabel = null,
            currentPercentageLabel = "0% actual",
            missingPercentageLabel = "100% faltante",
        )
    }

    val sortedCosts = rewardPointCosts.filter { it > 0 }.distinct().sorted()

    if (sortedCosts.isEmpty()) {
        return RewardProgressData(
            progress = 0f,
            message = "No hay productos disponibles",
            missingPointsLabel = null,
            currentPercentageLabel = "0% actual",
            missingPercentageLabel = "100% faltante",
        )
    }

    val nextCost = sortedCosts.firstOrNull { it > currentPoints }
    if (nextCost == null) {
        return RewardProgressData(
            progress = 1f,
            message = "¡Ya desbloqueaste todos los productos!",
            missingPointsLabel = null,
            currentPercentageLabel = "100% actual",
            missingPercentageLabel = "0% faltante",
        )
    }

    val progress = (currentPoints.toFloat() / nextCost.toFloat()).coerceIn(0f, 1f)
    val currentPercentage = (progress * 100f).toInt().coerceIn(0, 100)
    val missingPercentage = (100 - currentPercentage).coerceIn(0, 100)
    val missingPoints = (nextCost - currentPoints).coerceAtLeast(0)

    return RewardProgressData(
        progress = progress,
        message = "Te falta ${formatPoints(missingPoints)} puntos para poder cajear este producto",
        missingPointsLabel = formatPoints(missingPoints),
        currentPercentageLabel = "$currentPercentage% actual",
        missingPercentageLabel = "$missingPercentage% faltante",
    )
}
