package it.ioon.bancamovilboro.loyalty_points.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import org.jetbrains.compose.resources.Font
import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.loyalty_points.components.*
import it.ioon.bancamovilboro.loyalty_points.data.buildLoyaltyCreditPointHistory
import it.ioon.bancamovilboro.loyalty_points.data.buildLoyaltyCancelledPaymentCards
import it.ioon.bancamovilboro.loyalty_points.model.PointHistoryItem
import it.ioon.bancamovilboro.loyalty_points.model.PointProgress
import it.ioon.bancamovilboro.my_loans.ui.buildDisbursementOrderMap
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import it.ioon.bancamovilboro.ui.components.CRT_LINE_HEIGHT_FRACTION
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_FLASH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_HEIGHT_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_WIDTH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_FLASH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_HEIGHT_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_WIDTH_DURATION_MS
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
private fun screenInterFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun LoyaltyPointsScreen(
    loyaltyPoints: Int = 0,
    estadosCuenta: List<EstadoCuentaItemDto> = emptyList(),
    paymentsLazyListState: LazyListState
) {
    val interFontFamily = screenInterFontFamily()
    val safePoints = loyaltyPoints.coerceAtLeast(0)
    val progress =
        remember(loyaltyPoints, estadosCuenta) {
            buildLoyaltyProgress(
                currentPoints = safePoints,
                estadosCuenta = estadosCuenta,
            )
        }
    val pointHistory =
        remember(estadosCuenta) { buildLoyaltyCreditPointHistory(estadosCuenta) }
    var selectedCredit by remember { mutableStateOf<PointHistoryItem?>(null) }
    var isModalOpening by remember { mutableStateOf(false) }
    var isModalClosing by remember { mutableStateOf(false) }
    val modalWidthFraction = remember { Animatable(1f) }
    val modalHeightFraction = remember { Animatable(1f) }
    val modalFlashAlpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val paymentHistory =
        remember(estadosCuenta) { buildLoyaltyCancelledPaymentCards(estadosCuenta) }

    fun openModalFromCenter(credit: PointHistoryItem) {
        if (selectedCredit != null || isModalOpening || isModalClosing) return
        isModalOpening = true
        scope.launch {
            selectedCredit = credit
            modalWidthFraction.snapTo(0f)
            modalHeightFraction.snapTo(CRT_LINE_HEIGHT_FRACTION)
            modalFlashAlpha.snapTo(0f)
            modalFlashAlpha.snapTo(1f)
            modalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            modalWidthFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            modalHeightFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            modalFlashAlpha.snapTo(0f)
            isModalOpening = false
        }
    }

    fun closeModalWithTvOff() {
        if (isModalClosing || selectedCredit == null || isModalOpening) return
        isModalClosing = true
        scope.launch {
            modalHeightFraction.animateTo(
                CRT_LINE_HEIGHT_FRACTION,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            modalWidthFraction.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            modalFlashAlpha.snapTo(1f)
            modalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            selectedCredit = null
            modalWidthFraction.snapTo(1f)
            modalHeightFraction.snapTo(1f)
            modalFlashAlpha.snapTo(0f)
            isModalClosing = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())

        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Tus Puntos de Lealtad",
                    style = TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        fontFamily = interFontFamily,
                        fontWeight = FontWeight(500),
                        color = Color(0xFFFFFFFF),
                    )
                )
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = boroSurfaceSheetColor()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        Box(modifier = Modifier.padding(24.dp)) {
                            LoyaltyProgressCard(progress = progress)
                        }
                    }

                    item {
                        Column(modifier = Modifier.padding(bottom = 12.dp)) {
                            Text(
                                text = "Historial de Puntos Ganados",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    fontFamily = interFontFamily,
                                    fontWeight = FontWeight(500),
                                    color = boroOnSurfacePrimary(),
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                            )

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(pointHistory) { item ->
                                    PointHistoryChip(
                                        item = item,
                                        onClick = { openModalFromCenter(item) },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Column {
                            Text(
                                text = "Todos tus pagos realizados:",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    fontFamily = interFontFamily,
                                    fontWeight = FontWeight(500),
                                    color = boroOnSurfacePrimary(),
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                            )

                            LazyRow(
                                state = paymentsLazyListState,
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(paymentHistory) { item ->
                                    RecentPaymentCard(item = item)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedCredit != null || isModalOpening || isModalClosing) {
            LoyaltyPointsDetailOverlay(
                credit = selectedCredit,
                modalWidthFraction = modalWidthFraction.value,
                modalHeightFraction = modalHeightFraction.value,
                centerFlashAlpha = modalFlashAlpha.value,
                isOpening = isModalOpening,
                isClosing = isModalClosing,
                canDismiss = !isModalOpening && !isModalClosing,
                onDismiss = { closeModalWithTvOff() },
                onClosePanel = { closeModalWithTvOff() },
            )
        }
    }
}

private fun buildLoyaltyProgress(
    currentPoints: Int,
    estadosCuenta: List<EstadoCuentaItemDto>,
): PointProgress {
    val orderMap = buildDisbursementOrderMap(estadosCuenta)
    val fidelizacionRankByDisbursement = buildFidelizacionRankByDisbursement(estadosCuenta, orderMap)
    val fidelizacionLoans =
        estadosCuenta.filter { loan ->
            val programa = loan.programa?.trim().orEmpty()
            programa.equals("FIDELIZACION", ignoreCase = true) ||
                programa.contains("FIDELIZ", ignoreCase = true)
        }
    val latestFidelizacionLoan =
        fidelizacionLoans
            .filter { loan -> !loan.estado?.trim().equals("CANCELADO", ignoreCase = true) }
            .maxByOrNull { loan -> loan.fecha_desembolso?.takeIf { it.isNotBlank() } ?: "0000-00-00" }
            ?: fidelizacionLoans.maxByOrNull { loan ->
                loan.fecha_desembolso?.takeIf { it.isNotBlank() } ?: "0000-00-00"
            }

    val loanNumber =
        latestFidelizacionLoan?.iddesembolso
            ?.takeIf { it.isNotBlank() }
            ?.let { disbursementId -> orderMap[disbursementId] }
            ?: 0
    val fidelizacionRank =
        latestFidelizacionLoan?.iddesembolso
            ?.takeIf { it.isNotBlank() }
            ?.let { disbursementId -> fidelizacionRankByDisbursement[disbursementId] }
            ?: 0
    val bonusRate = if (fidelizacionRank == 1) 0.10 else 0.15
    val projectedBonusPoints =
        ((latestFidelizacionLoan?.monto_desembolsado ?: 0.0) * bonusRate).coerceAtLeast(0.0)
    val targetPoints = (currentPoints + projectedBonusPoints).roundToInt()

    val totalInstallments =
        latestFidelizacionLoan?.total_cuotas?.takeIf { it > 0 }
            ?: latestFidelizacionLoan?.plazo?.takeIf { it > 0 }
            ?: latestFidelizacionLoan?.historial_pagos
                ?.mapNotNull { cuota -> cuota.no ?: cuota.numcuota }
                ?.distinct()
                ?.size
                ?.takeIf { it > 0 }
            ?: latestFidelizacionLoan?.historial_pagos?.size?.takeIf { it > 0 }
            ?: 0

    val paidInstallments =
        latestFidelizacionLoan?.historial_pagos?.count { cuota ->
            cuota.cancelada?.trim().equals("SI", ignoreCase = true)
        } ?: 0

    val loanPaymentProgress =
        if (totalInstallments > 0) {
            (paidInstallments.toFloat() / totalInstallments.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    val earnedPointsSoFar =
        (projectedBonusPoints * loanPaymentProgress.toDouble()).coerceAtLeast(0.0)

    return PointProgress(
        currentPoints = currentPoints,
        goalPoints = targetPoints,
        totalAccumulatedPoints = currentPoints,
        loanPaymentProgressPercentage = loanPaymentProgress,
        currentLoanCreditNumber = loanNumber.takeIf { it > 0 },
        paidInstallmentsCount = paidInstallments,
        totalInstallmentsCount = totalInstallments,
        earnedPointsFromCurrentLoan = earnedPointsSoFar,
        totalBonusPointsFromCurrentLoan = projectedBonusPoints,
    )
}

private fun buildFidelizacionRankByDisbursement(
    estadosCuenta: List<EstadoCuentaItemDto>,
    orderMap: Map<String, Int>,
): Map<String, Int> =
    estadosCuenta
        .asSequence()
        .filter { loan ->
            val programa = loan.programa?.trim().orEmpty()
            programa.equals("FIDELIZACION", ignoreCase = true) ||
                programa.contains("FIDELIZ", ignoreCase = true)
        }
        .mapNotNull { loan ->
            loan.iddesembolso?.takeIf { it.isNotBlank() }?.let { id ->
                id to (orderMap[id] ?: Int.MAX_VALUE)
            }
        }
        .distinctBy { it.first }
        .sortedBy { it.second }
        .mapIndexed { index, (id, _) -> id to (index + 1) }
        .toMap()
