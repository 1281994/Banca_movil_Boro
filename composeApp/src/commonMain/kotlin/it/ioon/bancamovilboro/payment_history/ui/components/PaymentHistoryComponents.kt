package it.ioon.bancamovilboro.payment_history.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.calendario
import bancamovilboro.composeapp.generated.resources.exitoso
import bancamovilboro.composeapp.generated.resources.pendiente
import it.ioon.bancamovilboro.home.model.PaymentStatus
import it.ioon.bancamovilboro.my_loans.ui.daysFromTodayTo
import it.ioon.bancamovilboro.payment_history.model.PaymentHistoryItem
import it.ioon.bancamovilboro.payment_history.model.PaymentHistorySummary
import it.ioon.bancamovilboro.theme.BoroDarkCardContainer
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor
import org.jetbrains.compose.resources.painterResource

private val BoroNavy = Color(0xFF1A2744)
private val BoroGreen = Color(0xFF22C55E)
private val BoroOrange = Color(0xFFF59E0B)
private val PaymentHistoryDarkBorder = Color(0xCC2660F3)

private fun dayWord(value: Int): String = if (value == 1) "dia" else "dias"

private fun pendingCuotaMessage(targetIso: String): String {
    val days = daysFromTodayTo(targetIso)
    return when {
        days == null -> "No se pudo calcular el estado de esta cuota"
        days > 0 -> "El pago de esta cuota sera en $days ${dayWord(days)}"
        days == 0 -> "El pago de esta cuota es hoy"
        else -> {
            val moraDays = -days
            "Usted tiene $moraDays ${dayWord(moraDays)} en mora con esta cuota"
        }
    }
}

private fun cuotaPrestamoLabel(item: PaymentHistoryItem): String {
    val loanLabel = item.loanNumber?.let { "Prestamo #$it" } ?: "Prestamo #—"
    val installmentLabel = item.installmentNumber?.let { "Cuota #$it" } ?: "Cuota #—"
    return "$loanLabel • $installmentLabel"
}

@Composable
fun PaymentSummaryCard(summary: PaymentHistorySummary, modifier: Modifier = Modifier) {
    val isDark = boroIsDarkTheme()
    val cardBg =
        if (isDark) BoroDarkCardContainer
        else Color.White.copy(alpha = 0.15f)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Capital pagado",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                    Text(
                        text = summary.totalPaid,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Capital deudado",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                    Text(
                        text = summary.totalDebt,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryStatItem(
                    count = summary.successCount,
                    label = "Exitosos",
                    color = Color(0xFF22C55E),
                    secondaryText = "Últ. pago: ${summary.lastSuccessPaymentDate ?: "—"}",
                )
                SummaryStatItem(
                    count = summary.pendingCount,
                    label = "Pendientes",
                    color = Color(0xFFF59E0B),
                    secondaryText = "Fecha: ${summary.nextPendingPaymentDate ?: "—"}",
                )
            }
        }
    }
}

@Composable
private fun SummaryStatItem(
    count: Int,
    label: String,
    color: Color,
    secondaryText: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            color = color,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp
        )
        Text(
            text = secondaryText,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
fun PaymentFilterChips(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf("Todos", "Exitosos", "Pendientes")
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(filters) { filter ->
            val isSelected = filter == selectedFilter
            Surface(
                modifier = Modifier.clickable { onFilterSelected(filter) },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) BoroNavy else Color.White,
                border = if (!isSelected) borderStroke() else null
            ) {
                Text(
                    text = filter,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun borderStroke() = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))

@Composable
fun PaymentHistoryItemCard(item: PaymentHistoryItem, modifier: Modifier = Modifier) {
    val isDark = boroIsDarkTheme()
    val titleColor = if (isDark) boroOnSurfacePrimary() else BoroNavy

    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        border =
            androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = if (isDark) PaymentHistoryDarkBorder else Color(0xFFF1F5F9),
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier =
                    Modifier.size(44.dp)
                        .background(
                            color =
                                when (item.status) {
                                    PaymentStatus.SUCCESS ->
                                        if (isDark) Color(0xFF1A3324) else Color(0xFFF0FDF4)
                                    PaymentStatus.PENDING ->
                                        if (isDark) Color(0xFF3D3520) else Color(0xFFFFFBEB)
                                    else ->
                                        if (isDark) Color(0xFF1A3324) else Color(0xFFF0FDF4)
                                },
                            shape = CircleShape
                        ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter =
                        painterResource(
                            when (item.status) {
                                PaymentStatus.SUCCESS -> Res.drawable.exitoso
                                PaymentStatus.PENDING -> Res.drawable.pendiente
                                else -> Res.drawable.exitoso
                            }
                        ),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.description,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = item.amount,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                }

                Text(
                    text = cuotaPrestamoLabel(item),
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (item.status == PaymentStatus.SUCCESS) {
                    Row(verticalAlignment = Alignment.Top) {
                        Image(
                            painter = painterResource(Res.drawable.calendario),
                            contentDescription = null,
                            modifier = Modifier.size(14.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Fecha de pago: ${item.fechaPagoFormatted ?: "—"}",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                } else {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(Res.drawable.calendario),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.date,
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        Text(
                            text = pendingCuotaMessage(item.sortDateIso),
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color =
                            when (item.status) {
                                PaymentStatus.SUCCESS ->
                                    if (isDark) Color(0xFF1A3324) else Color(0xFFF0FDF4)
                                PaymentStatus.PENDING ->
                                    if (isDark) Color(0xFF3D3520) else Color(0xFFFFFBEB)
                                else ->
                                    if (isDark) Color(0xFF1A3324) else Color(0xFFF0FDF4)
                            }
                    ) {
                        Text(
                            text =
                                when (item.status) {
                                    PaymentStatus.SUCCESS -> "Exitoso"
                                    PaymentStatus.PENDING -> "Pendiente"
                                    else -> "Exitoso"
                                },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color =
                                when (item.status) {
                                    PaymentStatus.SUCCESS -> BoroGreen
                                    PaymentStatus.PENDING -> BoroOrange
                                    else -> BoroGreen
                                },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
