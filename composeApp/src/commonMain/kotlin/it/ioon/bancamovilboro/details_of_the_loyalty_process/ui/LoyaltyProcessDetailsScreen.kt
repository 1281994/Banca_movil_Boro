package it.ioon.bancamovilboro.details_of_the_loyalty_process.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.icon_back
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import bancamovilboro.composeapp.generated.resources.notificacion
import it.ioon.bancamovilboro.all_rewards.data.AllRewardsApiService
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyBenefitsTile
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyLevelProgressCard
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyNextPaymentTile
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyDashboardTileHeight
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyPointsEarnedChartPanel
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyPointsEarnedTile
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.RewardProductPreviewCard
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.buildLoyaltyPointsEarnedTimeline
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyRewardsBanner
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyStreakHistoryPanel
import it.ioon.bancamovilboro.details_of_the_loyalty_process.components.LoyaltyStreakTile
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.buildLoyaltyStreakData
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.buildLoyaltyStreakHistory
import it.ioon.bancamovilboro.details_of_the_loyalty_process.model.LoyaltyTier
import it.ioon.bancamovilboro.ui.components.CRT_LINE_HEIGHT_FRACTION
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_FLASH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_HEIGHT_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_WIDTH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_FLASH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_HEIGHT_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_WIDTH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CrtFullscreenModalOverlay
import kotlinx.coroutines.launch
import it.ioon.bancamovilboro.home.ui.components.BlackCard
import it.ioon.bancamovilboro.home.ui.components.ClassicCard
import it.ioon.bancamovilboro.home.ui.components.GoldCard
import it.ioon.bancamovilboro.home.ui.components.LoyaltyTierCardHeight
import it.ioon.bancamovilboro.home.ui.components.LoyaltyTierCardWidth
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

@Composable
private fun detailsInterFont(): FontFamily =
    FontFamily(
        Font(Res.font.inter_regular, weight = FontWeight.Normal),
        Font(Res.font.inter_medium, weight = FontWeight.Medium),
        Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
        Font(Res.font.inter_bold, weight = FontWeight.Bold),
    )

@Composable
fun LoyaltyProcessDetailsScreen(
    tier: LoyaltyTier,
    fullName: String,
    loyaltyPoints: Int,
    estadosCuenta: List<EstadoCuentaItemDto> = emptyList(),
    onBack: () -> Unit,
    onViewRewards: () -> Unit = {},
    onViewAllBenefits: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
) {
    val inter = detailsInterFont()
    val rewardsApiService = remember { AllRewardsApiService() }
    val availableRewards by
        produceState<List<RewardProduct>?>(initialValue = null) {
            value =
                try {
                    rewardsApiService
                        .getRewards()
                        .filter { it.isAvailable }
                } catch (_: Exception) {
                    emptyList()
                }
        }
    val rewardPointCosts = availableRewards?.map { it.points } ?: emptyList()
    val nextRewardProduct =
        availableRewards
            ?.filter { it.points > loyaltyPoints }
            ?.sortedWith(compareBy<RewardProduct> { it.points }.thenBy { it.title })
            ?.firstOrNull()
    val unlockedProductsCount = availableRewards?.count { it.points <= loyaltyPoints }
    val streakData = remember(estadosCuenta) { buildLoyaltyStreakData(estadosCuenta) }
    val streakHistory = remember(estadosCuenta) { buildLoyaltyStreakHistory(estadosCuenta) }
    val pointsTimeline = remember(estadosCuenta) { buildLoyaltyPointsEarnedTimeline(estadosCuenta) }
    var showStreakHistory by remember { mutableStateOf(false) }
    var showPointsChart by remember { mutableStateOf(false) }
    var isStreakModalOpening by remember { mutableStateOf(false) }
    var isStreakModalClosing by remember { mutableStateOf(false) }
    val streakModalWidthFraction = remember { Animatable(1f) }
    val streakModalHeightFraction = remember { Animatable(1f) }
    val streakModalFlashAlpha = remember { Animatable(0f) }
    var isPointsModalOpening by remember { mutableStateOf(false) }
    var isPointsModalClosing by remember { mutableStateOf(false) }
    val pointsModalWidthFraction = remember { Animatable(1f) }
    val pointsModalHeightFraction = remember { Animatable(1f) }
    val pointsModalFlashAlpha = remember { Animatable(0f) }
    var showRewardPreview by remember { mutableStateOf(false) }
    var isRewardModalOpening by remember { mutableStateOf(false) }
    var isRewardModalClosing by remember { mutableStateOf(false) }
    val rewardModalWidthFraction = remember { Animatable(1f) }
    val rewardModalHeightFraction = remember { Animatable(1f) }
    val rewardModalFlashAlpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val firstName = fullName.substringBefore(" ").ifBlank { fullName }

    fun openStreakHistoryModal() {
        if (showStreakHistory || isStreakModalOpening || isStreakModalClosing) return
        isStreakModalOpening = true
        scope.launch {
            showStreakHistory = true
            streakModalWidthFraction.snapTo(0f)
            streakModalHeightFraction.snapTo(CRT_LINE_HEIGHT_FRACTION)
            streakModalFlashAlpha.snapTo(0f)
            streakModalFlashAlpha.snapTo(1f)
            streakModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            streakModalWidthFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            streakModalHeightFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            streakModalFlashAlpha.snapTo(0f)
            isStreakModalOpening = false
        }
    }

    fun closeStreakHistoryModal() {
        if (isStreakModalClosing || !showStreakHistory || isStreakModalOpening) return
        isStreakModalClosing = true
        scope.launch {
            streakModalHeightFraction.animateTo(
                CRT_LINE_HEIGHT_FRACTION,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            streakModalWidthFraction.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            streakModalFlashAlpha.snapTo(1f)
            streakModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            showStreakHistory = false
            streakModalWidthFraction.snapTo(1f)
            streakModalHeightFraction.snapTo(1f)
            streakModalFlashAlpha.snapTo(0f)
            isStreakModalClosing = false
        }
    }

    fun openPointsChartModal() {
        if (showPointsChart || isPointsModalOpening || isPointsModalClosing) return
        isPointsModalOpening = true
        scope.launch {
            showPointsChart = true
            pointsModalWidthFraction.snapTo(0f)
            pointsModalHeightFraction.snapTo(CRT_LINE_HEIGHT_FRACTION)
            pointsModalFlashAlpha.snapTo(0f)
            pointsModalFlashAlpha.snapTo(1f)
            pointsModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            pointsModalWidthFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            pointsModalHeightFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            pointsModalFlashAlpha.snapTo(0f)
            isPointsModalOpening = false
        }
    }

    fun closePointsChartModal() {
        if (isPointsModalClosing || !showPointsChart || isPointsModalOpening) return
        isPointsModalClosing = true
        scope.launch {
            pointsModalHeightFraction.animateTo(
                CRT_LINE_HEIGHT_FRACTION,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            pointsModalWidthFraction.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            pointsModalFlashAlpha.snapTo(1f)
            pointsModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            showPointsChart = false
            pointsModalWidthFraction.snapTo(1f)
            pointsModalHeightFraction.snapTo(1f)
            pointsModalFlashAlpha.snapTo(0f)
            isPointsModalClosing = false
        }
    }

    fun openRewardPreviewModal() {
        if (nextRewardProduct == null || showRewardPreview || isRewardModalOpening || isRewardModalClosing) return
        isRewardModalOpening = true
        scope.launch {
            showRewardPreview = true
            rewardModalWidthFraction.snapTo(0f)
            rewardModalHeightFraction.snapTo(CRT_LINE_HEIGHT_FRACTION)
            rewardModalFlashAlpha.snapTo(0f)
            rewardModalFlashAlpha.snapTo(1f)
            rewardModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(durationMillis = CRT_MODAL_OPEN_FLASH_DURATION_MS, easing = FastOutSlowInEasing),
            )
            rewardModalWidthFraction.animateTo(
                1f,
                animationSpec = tween(durationMillis = CRT_MODAL_OPEN_WIDTH_DURATION_MS, easing = FastOutSlowInEasing),
            )
            rewardModalHeightFraction.animateTo(
                1f,
                animationSpec = tween(durationMillis = CRT_MODAL_OPEN_HEIGHT_DURATION_MS, easing = FastOutSlowInEasing),
            )
            rewardModalFlashAlpha.snapTo(0f)
            isRewardModalOpening = false
        }
    }

    fun closeRewardPreviewModal() {
        if (isRewardModalClosing || !showRewardPreview || isRewardModalOpening) return
        isRewardModalClosing = true
        scope.launch {
            rewardModalHeightFraction.animateTo(
                CRT_LINE_HEIGHT_FRACTION,
                animationSpec = tween(durationMillis = CRT_MODAL_CLOSE_HEIGHT_DURATION_MS, easing = FastOutSlowInEasing),
            )
            rewardModalWidthFraction.animateTo(
                0f,
                animationSpec = tween(durationMillis = CRT_MODAL_CLOSE_WIDTH_DURATION_MS, easing = FastOutSlowInEasing),
            )
            rewardModalFlashAlpha.snapTo(1f)
            rewardModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(durationMillis = CRT_MODAL_CLOSE_FLASH_DURATION_MS, easing = FastOutSlowInEasing),
            )
            showRewardPreview = false
            rewardModalWidthFraction.snapTo(1f)
            rewardModalHeightFraction.snapTo(1f)
            rewardModalFlashAlpha.snapTo(0f)
            isRewardModalClosing = false
        }
    }

    val initials =
        fullName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 700.dp
        val topTierCardModifier =
            if (isTablet) {
                Modifier
                    .widthIn(max = LoyaltyTierCardWidth)
                    .height(LoyaltyTierCardHeight)
            } else {
                Modifier.widthIn(max = LoyaltyTierCardWidth)
            }

        val sheetContentModifier =
            if (isTablet) {
                Modifier
                    .fillMaxWidth(0.92f)
            } else {
                Modifier.fillMaxWidth()
            }
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.icon_back),
                    contentDescription = "Regresar",
                    tint = Color.White,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clickable { onBack() },
                )
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                ) {
                    Text(
                        text = "¡Hola, $firstName!",
                        style =
                            TextStyle(
                                fontSize = 20.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = tier.memberTitle,
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                fontFamily = inter,
                                color = Color.White.copy(alpha = 0.75f),
                            ),
                    )
                }
                Icon(
                    painter = painterResource(Res.drawable.notificacion),
                    contentDescription = "Notificaciones",
                    tint = Color.Unspecified,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clickable { onNotificationsClick() },
                )
                Spacer(modifier = Modifier.size(12.dp))
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials.ifBlank { "?" },
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (tier) {
                    LoyaltyTier.CLASSIC -> ClassicCard(points = loyaltyPoints, modifier = topTierCardModifier)
                    LoyaltyTier.GOLD -> GoldCard(points = loyaltyPoints, modifier = topTierCardModifier)
                    LoyaltyTier.BLACK -> BlackCard(points = loyaltyPoints, modifier = topTierCardModifier)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(
                        topStart = 32.dp,
                        topEnd = 32.dp,
                    ),
                colors = CardDefaults.cardColors(containerColor = boroSurfaceSheetColor()),
                elevation = CardDefaults.cardElevation(0.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier =
                            sheetContentModifier
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LoyaltyLevelProgressCard(
                            tier = tier,
                            currentPoints = loyaltyPoints,
                            rewardPointCosts = rewardPointCosts,
                            isRewardDataReady = availableRewards != null,
                            nextRewardProduct = nextRewardProduct,
                            onRewardGiftClick = { openRewardPreviewModal() },
                            expandToFullWidth = isTablet,
                        )

                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(LoyaltyDashboardTileHeight),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LoyaltyPointsEarnedTile(
                                tier = tier,
                                pointsThisMonth = loyaltyPoints,
                                onClick = { openPointsChartModal() },
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                            )
                            LoyaltyStreakTile(
                                tier = tier,
                                streakData = streakData,
                                onViewHistory = { openStreakHistoryModal() },
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                            )
                        }

                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(LoyaltyDashboardTileHeight),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LoyaltyNextPaymentTile(
                                tier = tier,
                                estadosCuenta = estadosCuenta,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                            )
                            LoyaltyBenefitsTile(
                                tier = tier,
                                unlockedProductsCount = unlockedProductsCount,
                                onViewAll = onViewAllBenefits,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                            )
                        }

                        LoyaltyRewardsBanner(
                            tier = tier,
                            onViewRewards = onViewRewards,
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }

        if (showStreakHistory || isStreakModalOpening || isStreakModalClosing) {
            CrtFullscreenModalOverlay(
                showContent = showStreakHistory,
                modalWidthFraction = streakModalWidthFraction.value,
                modalHeightFraction = streakModalHeightFraction.value,
                centerFlashAlpha = streakModalFlashAlpha.value,
                isOpening = isStreakModalOpening,
                isClosing = isStreakModalClosing,
                canDismiss = !isStreakModalOpening && !isStreakModalClosing,
                onDismiss = { closeStreakHistoryModal() },
            ) {
                LoyaltyStreakHistoryPanel(
                    loanGroups = streakHistory,
                    onClose = { closeStreakHistoryModal() },
                    listContentReady = !isStreakModalOpening,
                )
            }
        }

        if (showPointsChart || isPointsModalOpening || isPointsModalClosing) {
            CrtFullscreenModalOverlay(
                showContent = showPointsChart,
                modalWidthFraction = pointsModalWidthFraction.value,
                modalHeightFraction = pointsModalHeightFraction.value,
                centerFlashAlpha = pointsModalFlashAlpha.value,
                isOpening = isPointsModalOpening,
                isClosing = isPointsModalClosing,
                canDismiss = !isPointsModalOpening && !isPointsModalClosing,
                onDismiss = { closePointsChartModal() },
            ) {
                LoyaltyPointsEarnedChartPanel(
                    timeline = pointsTimeline,
                    currentPoints = loyaltyPoints,
                    onClose = { closePointsChartModal() },
                    chartsReady = !isPointsModalOpening,
                )
            }
        }

        if (showRewardPreview || isRewardModalOpening || isRewardModalClosing) {
            CrtFullscreenModalOverlay(
                showContent = showRewardPreview,
                modalWidthFraction = rewardModalWidthFraction.value,
                modalHeightFraction = rewardModalHeightFraction.value,
                centerFlashAlpha = rewardModalFlashAlpha.value,
                isOpening = isRewardModalOpening,
                isClosing = isRewardModalClosing,
                canDismiss = !isRewardModalOpening && !isRewardModalClosing,
                onDismiss = { closeRewardPreviewModal() },
            ) {
                if (nextRewardProduct != null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        RewardProductPreviewCard(
                            tier = tier,
                            product = nextRewardProduct,
                            onClose = { closeRewardPreviewModal() },
                        )
                    }
                }
            }
        }
    }
}
