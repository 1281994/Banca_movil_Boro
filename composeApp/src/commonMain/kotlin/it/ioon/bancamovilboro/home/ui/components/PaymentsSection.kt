package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.exitoso
import bancamovilboro.composeapp.generated.resources.pendiente
import it.ioon.bancamovilboro.home.model.Payment
import it.ioon.bancamovilboro.home.model.PaymentStatus
import it.ioon.bancamovilboro.theme.BoroDarkInputFill
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor
import org.jetbrains.compose.resources.painterResource

private val BoroGreen  = Color(0xFF22C55E)
private val BoroOrange = Color(0xFFF59E0B)
private val BoroRed    = Color(0xFFEF4444)

/**
 * Sección de últimos pagos con encabezado y lista de items.
 */
@Composable
fun PaymentsSection(
    payments: List<Payment>,
    onVerHistorial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // ── Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tus últimos pagos",
                style = TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Medium,
                    color = boroOnSurfacePrimary()
                )
            )
            TextButton(onClick = onVerHistorial) {
                Text(
                    text = "Ver Historial ",
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFD29A21),
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // ── Lista de pagos
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            payments.forEachIndexed { index, payment ->
                PaymentRow(payment = payment)
                if (index < payments.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 72.dp),
                        color = if (boroIsDarkTheme()) Color(0xFF2A3038) else Color(0xFFF0F0F0)
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentRow(
    payment: Payment,
    modifier: Modifier = Modifier
) {
    val statusColor = when (payment.status) {
        PaymentStatus.SUCCESS -> BoroGreen
        PaymentStatus.PENDING -> BoroOrange
        PaymentStatus.FAILED  -> BoroRed
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Ícono de dólar
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (boroIsDarkTheme()) BoroDarkInputFill else Color(0xFFF0F4FF)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = boroOnSurfacePrimary())
            }

            // ── Descripción y fecha(s)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = payment.description,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Normal,
                        color = boroOnSurfacePrimary()
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                if (payment.status == PaymentStatus.SUCCESS) {
                    Text(
                        text = "Fecha de pago: ${payment.fechaPagoFormatted ?: "—"}",
                        style = TextStyle(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF94A3B8)
                        )
                    )
                } else {
                    Text(
                        text = payment.date,
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF94A3B8)
                        )
                    )
                }
            }

            // ── Monto + estado
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = payment.amount,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Normal,
                        color = boroOnSurfacePrimary(),
                        textAlign = TextAlign.Right
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when (payment.status) {
                        PaymentStatus.SUCCESS -> Image(
                            painter = painterResource(Res.drawable.exitoso),
                            contentDescription = "Exitoso",
                            modifier = Modifier.size(12.dp)
                        )
                        PaymentStatus.PENDING -> Image(
                            painter = painterResource(Res.drawable.pendiente),
                            contentDescription = "Pendiente",
                            modifier = Modifier.size(12.dp)
                        )
                        PaymentStatus.FAILED -> Text(text = "❌", fontSize = 11.sp)
                    }
                    Text(
                        text = payment.status.label,
                        fontSize = 11.sp,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
