package it.ioon.bancamovilboro.details_of_the_loyalty_process.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.LoyaltyPointsCreditSummary
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.LoyaltyPointsTimeline
import it.ioon.bancamovilboro.details_of_the_loyalty_process.data.LoyaltyPointsTimelinePoint
import it.ioon.bancamovilboro.loyalty_points.data.formatLoyaltyPoints
import it.ioon.bancamovilboro.theme.BoroDarkCardContainer
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import org.jetbrains.compose.resources.Font

private val ChartLineBlue = Color(0xFF3B82F6)
private val ChartBarGreen = Color(0xFF22C55E)
private val ChartGridColor = Color(0xFF334155)
private val ChartMuted = Color(0xFF94A3B8)
private val ChartBarSlotWidth = 52.dp
private val ChartYAxisWidth = 44.dp

@Composable
private fun chartInterFont(): FontFamily =
    FontFamily(
        Font(Res.font.inter_regular, weight = FontWeight.Normal),
        Font(Res.font.inter_medium, weight = FontWeight.Medium),
        Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
        Font(Res.font.inter_bold, weight = FontWeight.Bold),
    )

@Composable
private fun chartPrimaryTextColor(): Color =
    if (boroIsDarkTheme()) Color.White else Color(0xFF1F2E54)

@Composable
fun LoyaltyPointsEarnedChartPanel(
    timeline: LoyaltyPointsTimeline,
    currentPoints: Int,
    onClose: () -> Unit,
    chartsReady: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val inter = chartInterFont()
    val primary = chartPrimaryTextColor()
    val scrollState = rememberScrollState()
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding(),
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = "Puntos ganados en el tiempo",
                style =
                    TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.SemiBold,
                        color = primary,
                    ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Barras por crédito y línea de acumulado",
                style = TextStyle(fontSize = 13.sp, fontFamily = inter, color = ChartMuted),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = if (boroIsDarkTheme()) BoroDarkCardContainer else Color.White,
                    ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Total actual: ${formatPoints(currentPoints)} pts",
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                fontFamily = inter,
                                fontWeight = FontWeight.SemiBold,
                                color = primary,
                            ),
                    )
                    if (timeline.points.isNotEmpty()) {
                        Text(
                            text =
                                "Sumado por pagos: ${formatLoyaltyPoints(timeline.totalEarnedFromPayments)} pts",
                            style = TextStyle(fontSize = 12.sp, fontFamily = inter, color = ChartMuted),
                        )
                    }
                    if (!chartsReady) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(240.dp),
                        )
                    } else if (timeline.creditSummaries.isEmpty() && timeline.points.isEmpty()) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Aún no hay cuotas pagadas que generen puntos.",
                                style =
                                    TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = inter,
                                        color = ChartMuted,
                                        textAlign = TextAlign.Center,
                                    ),
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        ChartLegendRow(inter = inter)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (timeline.creditSummaries.isNotEmpty()) {
                            ScrollableCreditBarChartSection(
                                credits = timeline.creditSummaries,
                                inter = inter,
                            )
                        }
                        if (timeline.points.size >= 2) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Avance por fecha de pago",
                                style =
                                    TextStyle(
                                        fontSize = 13.sp,
                                        fontFamily = inter,
                                        fontWeight = FontWeight.SemiBold,
                                        color = primary,
                                    ),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LoyaltyPointsTimelineLineChart(
                                points = timeline.points,
                                targetPoints = currentPoints.toDouble(),
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                            )
                        }
                    }
                }
            }
            if (chartsReady && timeline.points.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Detalle por pago",
                    style =
                        TextStyle(
                            fontSize = 16.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = primary,
                        ),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    timeline.points.forEachIndexed { index, point ->
                        if (index > 0) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        }
                        LoyaltyPointsTimelineRow(
                            point = point,
                            inter = inter,
                            primary = primary,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        Button(
            onClick = onClose,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            shape = RoundedCornerShape(12.dp),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = ChartLineBlue,
                    contentColor = Color.White,
                ),
        ) {
            Text(
                text = "Cerrar",
                fontFamily = inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }
    }
}

@Composable
private fun ChartLegendRow(inter: FontFamily) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier
                        .size(width = 12.dp, height = 12.dp)
                        .background(ChartBarGreen, RoundedCornerShape(2.dp)),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Puntos por crédito",
                style = TextStyle(fontSize = 11.sp, fontFamily = inter, color = ChartMuted),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier
                        .size(12.dp)
                        .background(ChartLineBlue, RoundedCornerShape(6.dp)),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Acumulado",
                style = TextStyle(fontSize = 11.sp, fontFamily = inter, color = ChartMuted),
            )
        }
    }
}

@Composable
private fun ScrollableCreditBarChartSection(
    credits: List<LoyaltyPointsCreditSummary>,
    inter: FontFamily,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val viewportWidth = maxWidth
        val chartWidth =
            maxOf(
                viewportWidth,
                ChartYAxisWidth + ChartBarSlotWidth * credits.size,
            )
        val horizontalScroll = rememberScrollState()
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScroll),
        ) {
            Column(modifier = Modifier.width(chartWidth)) {
                LoyaltyPointsCreditBarLineChart(
                    credits = credits,
                    inter = inter,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                CreditSummaryLabels(
                    credits = credits,
                    inter = inter,
                )
            }
        }
    }
}

@Composable
private fun CreditSummaryLabels(
    credits: List<LoyaltyPointsCreditSummary>,
    inter: FontFamily,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        credits.forEach { credit ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "#${credit.creditNumber}",
                    style =
                        TextStyle(
                            fontSize = 10.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.Medium,
                            color = ChartMuted,
                        ),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = formatLoyaltyPoints(credit.pointsEarned),
                    style =
                        TextStyle(
                            fontSize = 10.sp,
                            fontFamily = inter,
                            fontWeight = FontWeight.SemiBold,
                            color = ChartBarGreen,
                        ),
                )
            }
        }
    }
}

@Composable
private fun LoyaltyPointsCreditBarLineChart(
    credits: List<LoyaltyPointsCreditSummary>,
    inter: FontFamily,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val cumulativeLabelStyle =
        TextStyle(
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontFamily = inter,
            fontWeight = FontWeight.Bold,
            color = ChartLineBlue,
        )
    val maxY =
        credits
            .maxOfOrNull { maxOf(it.pointsEarned, it.cumulativePoints) }
            ?.coerceAtLeast(1.0)
            ?.times(1.15)
            ?: 1.0

    BoxWithConstraints(modifier = modifier) {
        val chartWidthPx = constraints.maxWidth.toFloat()
        val chartHeightPx = constraints.maxHeight.toFloat()
        val leftPad = 40f
        val rightPad = 12f
        val topPad = 28f
        val bottomPad = 8f
        val chartW = chartWidthPx - leftPad - rightPad
        val chartH = chartHeightPx - topPad - bottomPad
        val count = credits.size.coerceAtLeast(1)
        val slotW = chartW / count
        val barW = slotW * 0.52f

        fun yFor(value: Double): Float =
            topPad + chartH * (1f - (value / maxY).toFloat())

        fun centerX(index: Int): Float = leftPad + slotW * index + slotW / 2f

        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0..4) {
                val y = topPad + chartH * (i / 4f)
                drawLine(
                    color = ChartGridColor.copy(alpha = 0.4f),
                    start = Offset(leftPad, y),
                    end = Offset(leftPad + chartW, y),
                    strokeWidth = 1f,
                )
            }

            credits.forEachIndexed { index, credit ->
                val cx = centerX(index)
                val barLeft = cx - barW / 2f
                val barTop = yFor(credit.pointsEarned)
                val barHeight = topPad + chartH - barTop
                drawRoundRect(
                    color = ChartBarGreen,
                    topLeft = Offset(barLeft, barTop),
                    size = Size(barW, barHeight),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }

            val linePath = Path()
            credits.forEachIndexed { index, credit ->
                val offset = Offset(centerX(index), yFor(credit.cumulativePoints))
                if (index == 0) {
                    linePath.moveTo(offset.x, offset.y)
                } else {
                    linePath.lineTo(offset.x, offset.y)
                }
            }
            drawPath(
                path = linePath,
                color = ChartLineBlue,
                style = Stroke(width = 3f, cap = StrokeCap.Round),
            )

            credits.forEachIndexed { index, credit ->
                val center = Offset(centerX(index), yFor(credit.cumulativePoints))
                drawCircle(color = ChartLineBlue, radius = 6f, center = center)
                drawCircle(color = Color.White, radius = 2.5f, center = center)
            }

            credits.forEachIndexed { index, credit ->
                val label = formatLoyaltyPoints(credit.cumulativePoints)
                val layout = textMeasurer.measure(label, style = cumulativeLabelStyle)
                val cx = centerX(index)
                val cy = yFor(credit.cumulativePoints)
                val x = (cx - layout.size.width / 2f).coerceAtLeast(leftPad)
                val y = (cy - layout.size.height - 10f).coerceAtLeast(4f)
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(x, y),
                )
            }
        }
    }
}

@Composable
private fun LoyaltyPointsTimelineLineChart(
    points: List<LoyaltyPointsTimelinePoint>,
    targetPoints: Double,
    modifier: Modifier = Modifier,
) {
    val maxY =
        (points.maxOfOrNull { it.cumulativePoints } ?: 0.0)
            .coerceAtLeast(targetPoints)
            .coerceAtLeast(1.0) * 1.1

    Canvas(modifier = modifier) {
        val leftPad = 40f
        val rightPad = 12f
        val topPad = 12f
        val bottomPad = 8f
        val chartW = size.width - leftPad - rightPad
        val chartH = size.height - topPad - bottomPad

        fun yFor(value: Double): Float =
            topPad + chartH * (1f - (value / maxY).toFloat())

        fun xFor(index: Int): Float {
            if (points.size <= 1) return leftPad + chartW / 2f
            return leftPad + chartW * (index.toFloat() / (points.size - 1).toFloat())
        }

        for (i in 0..3) {
            val y = topPad + chartH * (i / 3f)
            drawLine(
                color = ChartGridColor.copy(alpha = 0.35f),
                start = Offset(leftPad, y),
                end = Offset(leftPad + chartW, y),
                strokeWidth = 1f,
            )
        }

        val linePath = Path()
        points.forEachIndexed { index, point ->
            val offset = Offset(xFor(index), yFor(point.cumulativePoints))
            if (index == 0) linePath.moveTo(offset.x, offset.y) else linePath.lineTo(offset.x, offset.y)
        }
        drawPath(
            path = linePath,
            color = ChartLineBlue,
            style = Stroke(width = 2.5f, cap = StrokeCap.Round),
        )

        points.forEachIndexed { index, point ->
            val center = Offset(xFor(index), yFor(point.cumulativePoints))
            drawCircle(color = ChartLineBlue, radius = 4f, center = center)
        }
    }

    val labelIndices =
        when {
            points.size <= 3 -> points.indices.toList()
            else -> listOf(0, points.size / 2, points.lastIndex)
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 32.dp, end = 8.dp, top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        labelIndices.forEach { index ->
            Text(
                text = points[index].dateLabel,
                style = TextStyle(fontSize = 9.sp, color = ChartMuted),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LoyaltyPointsTimelineRow(
    point: LoyaltyPointsTimelinePoint,
    inter: FontFamily,
    primary: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${point.creditLabel} · ${point.installmentLabel}",
                style =
                    TextStyle(
                        fontSize = 14.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.SemiBold,
                        color = primary,
                    ),
            )
            Text(
                text = point.dateLabel,
                style = TextStyle(fontSize = 12.sp, fontFamily = inter, color = ChartMuted),
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "+${formatLoyaltyPoints(point.pointsEarned)}",
                style =
                    TextStyle(
                        fontSize = 13.sp,
                        fontFamily = inter,
                        fontWeight = FontWeight.Medium,
                        color = ChartBarGreen,
                    ),
            )
            Text(
                text = "${formatLoyaltyPoints(point.cumulativePoints)} acum.",
                style = TextStyle(fontSize = 12.sp, fontFamily = inter, color = ChartMuted),
            )
        }
    }
}

private fun formatPoints(value: Int): String =
    value.toString().reversed().chunked(3).joinToString(",").reversed()
