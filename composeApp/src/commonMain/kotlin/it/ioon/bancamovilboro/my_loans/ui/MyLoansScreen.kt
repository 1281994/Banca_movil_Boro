package it.ioon.bancamovilboro.my_loans.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.icon_back
import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.my_loans.model.ActiveLoan
import it.ioon.bancamovilboro.my_loans.model.LoanSummary
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import it.ioon.bancamovilboro.my_loans.ui.components.*
import it.ioon.bancamovilboro.ui.components.CRT_LINE_HEIGHT_FRACTION
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_FLASH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_HEIGHT_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_CLOSE_WIDTH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_FLASH_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_HEIGHT_DURATION_MS
import it.ioon.bancamovilboro.ui.components.CRT_MODAL_OPEN_WIDTH_DURATION_MS
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun MyLoansScreen(
    onBack: () -> Unit,
    estadosCuenta: List<EstadoCuentaItemDto> = emptyList(),
    onApplyClick: () -> Unit
) {
    val pending =
        estadosCuenta.filter {
            it.estado?.trim().equals("PENDIENTE", ignoreCase = true) == true
        }
    val cancelled =
        estadosCuenta.filter {
            it.estado?.trim().equals("CANCELADO", ignoreCase = true) == true
        }

    val orderMap = buildDisbursementOrderMap(estadosCuenta)

    val pendingSortedDesc = pending.sortedByDescending { it.fecha_desembolso ?: "" }
    val cancelledSortedDesc = cancelled.sortedByDescending { it.fecha_desembolso ?: "" }

    val activeLoans = mapPendingToActiveLoans(pendingSortedDesc, orderMap)
    val history = mapCancelledToHistory(cancelledSortedDesc, orderMap)
    val completedLoanDetailsById =
        remember(cancelledSortedDesc, orderMap) {
            mapCancelledToActiveLoans(cancelledSortedDesc, orderMap).associateBy { it.id }
        }
    var selectedCompletedLoan by remember { mutableStateOf<ActiveLoan?>(null) }
    var isCompletedModalOpening by remember { mutableStateOf(false) }
    var isCompletedModalClosing by remember { mutableStateOf(false) }
    val completedModalWidthFraction = remember { Animatable(1f) }
    val completedModalHeightFraction = remember { Animatable(1f) }
    val completedModalFlashAlpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun openCompletedLoanModal(loan: ActiveLoan) {
        if (selectedCompletedLoan != null || isCompletedModalOpening || isCompletedModalClosing) return
        isCompletedModalOpening = true
        scope.launch {
            selectedCompletedLoan = loan
            completedModalWidthFraction.snapTo(0f)
            completedModalHeightFraction.snapTo(CRT_LINE_HEIGHT_FRACTION)
            completedModalFlashAlpha.snapTo(0f)
            // Fase 1 (inversa): destello central del fósforo.
            completedModalFlashAlpha.snapTo(1f)
            completedModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            // Fase 2: la línea se expande horizontalmente.
            completedModalWidthFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            // Fase 3: la línea crece en vertical hasta mostrar la card.
            completedModalHeightFraction.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_OPEN_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            completedModalFlashAlpha.snapTo(0f)
            isCompletedModalOpening = false
        }
    }

    fun closeCompletedLoanModal() {
        if (isCompletedModalClosing || selectedCompletedLoan == null || isCompletedModalOpening) return
        isCompletedModalClosing = true
        scope.launch {
            // Fase 1: imagen se aplasta hasta una línea horizontal (TV CRT).
            completedModalHeightFraction.animateTo(
                CRT_LINE_HEIGHT_FRACTION,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_HEIGHT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            // Fase 2: la línea se encoge hacia el centro.
            completedModalWidthFraction.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_WIDTH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            // Fase 3: destello del fósforo en el centro.
            completedModalFlashAlpha.snapTo(1f)
            completedModalFlashAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = CRT_MODAL_CLOSE_FLASH_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
            selectedCompletedLoan = null
            completedModalWidthFraction.snapTo(1f)
            completedModalHeightFraction.snapTo(1f)
            completedModalFlashAlpha.snapTo(0f)
            isCompletedModalClosing = false
        }
    }

    val totalBalance = pending.sumOf { it.monto_desembolsado ?: 0.0 }
    val activeCount = pending.size

    val nextPaymentGlobal =
        pending
            .flatMap { loan ->
                loan.historial_pagos
                    .filter { !it.cancelada.equals("SI", ignoreCase = true) }
                    .mapNotNull { cuota ->
                        val date = cuota.fecha_pago ?: return@mapNotNull null
                        val amount = (cuota.pp ?: 0.0) + (cuota.interes ?: 0.0)
                        Triple(date, amount, loan.iddesembolso ?: "")
                    }
            }
            .minByOrNull { it.first }

    val summary =
        LoanSummary(
            totalBalance = formatCordoba(totalBalance),
            activeLoansCount = activeCount,
            nextPaymentAmount =
                if (nextPaymentGlobal != null) formatCordoba(nextPaymentGlobal.second) else "—"
        )

    Box(Modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                painter = painterResource(Res.drawable.icon_back),
                contentDescription = "Volver",
                tint = Color.White,
                modifier = Modifier.size(24.dp).clickable { onBack() }
            )

            Text(
                text = "Mis Préstamos",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        LoansSummaryCard(
            summary = summary,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = boroSurfaceSheetColor()
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                // Préstamos activos: un poco más compacto.
                val activeLoansInnerHeight =
                    (maxHeight * 0.46f).coerceIn(280.dp, 420.dp)
                // Historial: más alto para ver mejor varias filas.
                val historyInnerHeight =
                    (maxHeight * 0.44f).coerceIn(240.dp, 420.dp)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp)
                ) {
                    item {
                        NewLoanButton(onClick = onApplyClick)
                    }

                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                        Text(
                            text = "Préstamos Activos",
                            style =
                                androidx.compose.ui.text.TextStyle(
                                    fontFamily = interFontFamily(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = boroOnSurfacePrimary()
                                ),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                    }

                    item {
                        if (activeLoans.isNotEmpty()) {
                            LazyColumn(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(activeLoansInnerHeight),
                                userScrollEnabled = true,
                            ) {
                                items(activeLoans, key = { it.id }) { loan ->
                                    ActiveLoanCard(loan = loan)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                        Text(
                            text = "Historial Completado",
                            style =
                                androidx.compose.ui.text.TextStyle(
                                    fontFamily = interFontFamily(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = boroOnSurfacePrimary()
                                ),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                    }

                    item {
                        if (history.isNotEmpty()) {
                            LazyColumn(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(historyInnerHeight),
                                userScrollEnabled = true,
                            ) {
                                items(history, key = { it.id }) { loan ->
                                    HistoricalLoanItem(
                                        loan = loan,
                                        onClick = {
                                            completedLoanDetailsById[loan.id]?.let { openCompletedLoanModal(it) }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        if (selectedCompletedLoan != null || isCompletedModalOpening || isCompletedModalClosing) {
            CompletedLoanDetailOverlay(
                loan = selectedCompletedLoan,
                modalWidthFraction = completedModalWidthFraction.value,
                modalHeightFraction = completedModalHeightFraction.value,
                centerFlashAlpha = completedModalFlashAlpha.value,
                isOpening = isCompletedModalOpening,
                isClosing = isCompletedModalClosing,
                canDismiss = !isCompletedModalOpening && !isCompletedModalClosing,
                onDismiss = { closeCompletedLoanModal() },
            )
        }
    }
}
