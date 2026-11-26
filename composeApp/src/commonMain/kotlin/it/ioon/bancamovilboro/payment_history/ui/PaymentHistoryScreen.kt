package it.ioon.bancamovilboro.payment_history.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import it.ioon.bancamovilboro.payment_history.data.buildPaymentHistoryLists
import it.ioon.bancamovilboro.payment_history.ui.components.PaymentFilterChips
import it.ioon.bancamovilboro.payment_history.ui.components.PaymentHistoryItemCard
import it.ioon.bancamovilboro.payment_history.ui.components.PaymentSummaryCard
import it.ioon.bancamovilboro.theme.boroOnSurfaceSecondary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.painterResource

@Composable
fun PaymentHistoryScreen(
    onBack: () -> Unit,
    estadosCuenta: List<EstadoCuentaItemDto> = emptyList(),
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("Todos") }

    val lists = remember(estadosCuenta) { buildPaymentHistoryLists(estadosCuenta) }

    val filteredPayments =
        remember(selectedFilter, lists) {
            when (selectedFilter) {
                "Exitosos" -> lists.completedOnly
                "Pendientes" -> lists.pendingOnly
                else -> lists.allItems
            }
        }

    Box(modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.icon_back),
                    contentDescription = "Regresar",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp).clickable { onBack() }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Historial de Pagos",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            PaymentSummaryCard(
                summary = lists.summary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
            )

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = boroSurfaceSheetColor()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.height(24.dp))

                    PaymentFilterChips(
                        selectedFilter = selectedFilter,
                        onFilterSelected = { selectedFilter = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredPayments.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hay pagos que mostrar",
                                color = boroOnSurfaceSecondary(),
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredPayments, key = { it.id }) { payment ->
                                PaymentHistoryItemCard(item = payment)
                            }
                        }
                    }
                }
            }
        }
    }
}
