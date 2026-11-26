package it.ioon.bancamovilboro.my_loans.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import it.ioon.bancamovilboro.ui.components.CRT_LINE_HEIGHT_FRACTION
import it.ioon.bancamovilboro.ui.components.TvCrtLineEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.*
import it.ioon.bancamovilboro.my_loans.model.ActiveLoan
import it.ioon.bancamovilboro.my_loans.ui.formatDiasMoraDisplay
import it.ioon.bancamovilboro.my_loans.model.HistoricalLoan
import it.ioon.bancamovilboro.my_loans.model.LoanSummary
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.BoroDarkCardContainer
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val BoroNavy = Color(0xFF1A2744)
private val BoroGold = Color(0xFFD4A843)
private val BoroLightSlate = Color(0xFF94A3B8)
private val ActiveLoanDarkCardBg = Color(0xFF191D21)
private val ActiveLoanDarkCardBorder = Color(0xCC2660F3)
private val HistoricalLoanDarkCardBg = Color(0xFF1F2E54)
private val HistoricalLoanDarkCardBorder = Color(0x1A000000)
private val NewLoanButtonDarkBg = Color(0xFF1F2E54)

@Composable
fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun LoansSummaryCard(
    summary: LoanSummary,
    modifier: Modifier = Modifier,
) {
    val interFont = interFontFamily()
    val isDark = boroIsDarkTheme()
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .shadow(16.dp, cardShape, ambientColor = Color.Black.copy(alpha = 0.2f))
                .clip(cardShape)
                .background(
                    color = if (isDark) BoroDarkCardContainer else Color.Transparent,
                    shape = cardShape,
                ),
    ) {
        if (!isDark) {
            Image(
                painter = painterResource(Res.drawable.Container),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Catidad aprobada",
                style =
                    TextStyle(
                        fontFamily = interFont,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Normal
                    )
            )
            Text(
                text = summary.totalBalance,
                style =
                    TextStyle(
                        fontFamily = interFont,
                        fontSize = 32.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Préstamos Activos",
                        style =
                            TextStyle(
                                fontFamily = interFont,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                    )
                    Text(
                        text = summary.activeLoansCount.toString(),
                        style =
                            TextStyle(
                                fontFamily = interFont,
                                fontSize = 20.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Próximo Pago",
                        style =
                            TextStyle(
                                fontFamily = interFont,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                    )
                    Text(
                        text = summary.nextPaymentAmount,
                        style =
                            TextStyle(
                                fontFamily = interFont,
                                fontSize = 20.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun NewLoanButton(onClick: () -> Unit) {
    val isDark = boroIsDarkTheme()
    val bgColor = if (isDark) NewLoanButtonDarkBg else BoroGold
    val shadowSpot =
        if (isDark) Color(0x44000000)
        else BoroGold.copy(alpha = 0.4f)

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(56.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = shadowSpot),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("+", fontSize = 24.sp, fontWeight = FontWeight.Light, color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Solicitar Nuevo Préstamo",
                style = TextStyle(
                    fontFamily = interFontFamily(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun ActiveLoanCard(loan: ActiveLoan) {
    val interFont = interFontFamily()
    val isDark = boroIsDarkTheme()
    val primaryText = if (isDark) boroOnSurfacePrimary() else BoroNavy
    val trackColor = if (isDark) Color(0xFF3D4550) else Color(0xFFE2E8F0)

    val nextPaymentBg =
        if (isDark) Color(0xFF3D3520)
        else Color(0xFFFFF7ED)
    val nextPaymentBorder =
        if (isDark) Color(0x66F59E0B)
        else Color(0xFFFED7AA)
    val nextPaymentText =
        if (isDark) Color(0xFFFBBF24)
        else Color(0xFF9A3412)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.05f)),
        colors =
            CardDefaults.cardColors(
                containerColor = if (isDark) ActiveLoanDarkCardBg else Color.White,
            ),
        shape = RoundedCornerShape(20.dp),
        border =
            if (isDark) BorderStroke(1.dp, ActiveLoanDarkCardBorder)
            else null,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = loan.programa,
                style = TextStyle(
                    fontFamily = interFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BoroLightSlate
                )
            )
            Spacer(modifier = Modifier.height(4.dp))

            // Header: Loan number and Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Préstamo ${loan.loanNumber}",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 13.sp,
                        color = BoroLightSlate
                    )
                )
                Text(
                    text = "Tasa",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 13.sp,
                        color = BoroLightSlate
                    )
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = loan.totalAmount,
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryText
                    )
                )
                Text(
                    text = loan.interestRate,
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BoroGold
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Progreso de Pagos",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 12.sp,
                        color = BoroLightSlate
                    )
                )
                Text(
                    text = "${loan.paidInstallments}/${loan.totalInstallments}",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryText
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val totalInst = loan.totalInstallments.coerceAtLeast(1)
            val paidClamped = loan.paidInstallments.coerceIn(0, totalInst)
            val progress = paidClamped.toFloat() / totalInst.toFloat()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(trackColor, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .background(BoroGold, CircleShape)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val completedPaymentBg =
                if (isDark) Color(0xFF0C4A6E)
                else Color(0xFF0284C7)
            val completedPaymentBorder =
                if (isDark) Color(0xFF38BDF8)
                else Color(0xFF7DD3FC)
            val completedPaymentText = Color.White
            val paymentBoxBg = if (loan.isCompleted) completedPaymentBg else nextPaymentBg
            val paymentBoxBorder = if (loan.isCompleted) completedPaymentBorder else nextPaymentBorder
            val paymentBoxText = if (loan.isCompleted) completedPaymentText else nextPaymentText

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(paymentBoxBg, RoundedCornerShape(12.dp))
                    .border(1.dp, paymentBoxBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(
                                if (loan.isCompleted) Res.drawable.linea_verde
                                else Res.drawable.signo_de_exclamacion
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            colorFilter =
                                if (loan.isCompleted) ColorFilter.tint(Color.White)
                                else null,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (loan.isCompleted) "Préstamo completado" else "Próximo Pago",
                            style = TextStyle(
                                fontFamily = interFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = paymentBoxText
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(Res.drawable.calendario),
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    colorFilter =
                                        if (loan.isCompleted) ColorFilter.tint(Color.White)
                                        else null,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = loan.nextPayment.date,
                                    style = TextStyle(
                                        fontFamily = interFont,
                                        fontSize = 13.sp,
                                        color = paymentBoxText
                                    )
                                )
                            }
                            if (loan.isCompleted) {
                                Text(
                                    text = "Total pagado",
                                    style = TextStyle(
                                        fontFamily = interFont,
                                        fontSize = 12.sp,
                                        color = paymentBoxText.copy(alpha = 0.7f)
                                    ),
                                    modifier = Modifier.padding(start = 20.dp)
                                )
                            } else if (
                                loan.nextPayment.daysRemaining != 0 ||
                                loan.nextPayment.date != "—"
                            ) {
                                Text(
                                    text = "En ${loan.nextPayment.daysRemaining} días",
                                    style = TextStyle(
                                        fontFamily = interFont,
                                        fontSize = 12.sp,
                                        color = paymentBoxText.copy(alpha = 0.7f)
                                    ),
                                    modifier = Modifier.padding(start = 20.dp)
                                )
                            }
                        }

                        Text(
                            text = loan.nextPayment.amount,
                            style = TextStyle(
                                fontFamily = interFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = paymentBoxText
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer: Pagado y días de mora
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pagado",
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 11.sp,
                            color = BoroLightSlate
                        )
                    )
                    Text(
                        text = loan.paidAmount,
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = "Días en mora",
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 11.sp,
                            color = BoroLightSlate
                        )
                    )
                    val diasMoraText = formatDiasMoraDisplay(loan.diasMora)
                    val diasMoraColor =
                        when {
                            loan.diasMora < 0 -> Color(0xFF10B981)
                            loan.diasMora > 0 -> Color(0xFFEF4444)
                            else -> primaryText
                        }
                    Text(
                        text = diasMoraText,
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = diasMoraColor
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun CompletedLoanDetailOverlay(
    loan: ActiveLoan?,
    modalWidthFraction: Float,
    modalHeightFraction: Float,
    centerFlashAlpha: Float = 0f,
    isOpening: Boolean = false,
    isClosing: Boolean = false,
    canDismiss: Boolean,
    onDismiss: () -> Unit,
) {
    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val widthProgress = modalWidthFraction.coerceIn(0f, 1f)
    val heightProgress = modalHeightFraction.coerceIn(0f, 1f)
    val scrimAlpha = 0.65f * ((widthProgress + heightProgress) / 2f).coerceIn(0f, 1f)
    val showCrtLine =
        centerFlashAlpha > 0.01f ||
            ((isOpening || isClosing) && heightProgress <= 0.12f)
    val cardScaleY =
        if (showCrtLine && heightProgress <= 0.12f) {
            0f
        } else {
            ((heightProgress - CRT_LINE_HEIGHT_FRACTION) / (1f - CRT_LINE_HEIGHT_FRACTION))
                .coerceIn(0f, 1f)
        }

    Box(modifier = Modifier.fillMaxSize()) {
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

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (loan != null && !showCrtLine) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth(widthProgress.coerceAtLeast(0.01f))
                            .graphicsLayer {
                                scaleY = cardScaleY.coerceAtLeast(0.001f)
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                                alpha = cardScaleY.coerceIn(0.4f, 1f)
                            }
                            .padding(horizontal = 12.dp)
                            .clickable(
                                interactionSource = cardInteraction,
                                indication = null,
                                onClick = {},
                            )
                            .verticalScroll(rememberScrollState()),
                ) {
                    ActiveLoanCard(loan = loan)
                    Spacer(modifier = Modifier.height(16.dp))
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

@Composable
fun HistoricalLoanItem(
    loan: HistoricalLoan,
    onClick: () -> Unit = {},
) {
    val interFont = interFontFamily()
    val isDark = boroIsDarkTheme()
    val amountColor = if (isDark) boroOnSurfacePrimary() else BoroNavy

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (isDark) HistoricalLoanDarkCardBg
                    else Color.White,
            ),
        shape = RoundedCornerShape(16.dp),
        border =
            BorderStroke(
                width = 1.dp,
                color =
                    if (isDark) HistoricalLoanDarkCardBorder
                    else Color(0xFFF1F5F9),
            ),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFD1FAE5), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.linea_verde),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = loan.programa,
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BoroLightSlate
                    )
                )
                Text(
                    text = "Préstamo ${loan.loanNumber}",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 13.sp,
                        color = BoroLightSlate
                    )
                )
                Text(
                    text = loan.amount,
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = amountColor
                    )
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFD1FAE5), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = loan.status,
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF065F46)
                        )
                    )
                }
                Text(
                    text = loan.completionDate,
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 11.sp,
                        color = BoroLightSlate
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
