package it.ioon.bancamovilboro.my_loans.apply_for_a_loan.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.*
import it.ioon.bancamovilboro.my_loans.apply_for_a_loan.model.LoanCalculationResult
import it.ioon.bancamovilboro.theme.BoroDarkCardContainer
import it.ioon.bancamovilboro.theme.boroAuthTextFieldColors
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val BoroNavy = Color(0xFF1A2744)
private val BoroGold = Color(0xFFD4A843)
private val BoroLightSlate = Color(0xFF94A3B8)
/** Botón / selector en modo oscuro (alinea con Mis Préstamos). */
private val ApplyLoanDarkAccent = Color(0xFF1F2E54)
private val LoanSuccessIconCircleDark = Color(0xFF19233E)

@Composable
fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun AmountInputCard(
    amount: String,
    onAmountChange: (String) -> Unit
) {
    val interFont = interFontFamily()
    val scheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "¿Cuánto necesitas?",
                style = TextStyle(
                    fontFamily = interFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = boroOnSurfacePrimary()
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = amount,
                onValueChange = { if (it.all { char -> char.isDigit() }) onAmountChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceVariant, RoundedCornerShape(16.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = scheme.surfaceVariant,
                    unfocusedContainerColor = scheme.surfaceVariant,
                    cursorColor = scheme.primary,
                    focusedTextColor = scheme.onSurface,
                    unfocusedTextColor = scheme.onSurface,
                ),
                leadingIcon = {
                    Text(
                        "$",
                        fontSize = 24.sp,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Normal
                    )
                },
                textStyle = TextStyle(
                    fontFamily = interFont,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "i",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoroLightSlate,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Monto mínimo: C$4,000 | Máximo: C$50,000",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 12.sp,
                        color = BoroLightSlate
                    )
                )
            }
        }
    }
}

@Composable
fun TermSelectionCard(
    selectedTerm: Int,
    onTermSelected: (Int) -> Unit
) {
    val interFont = interFontFamily()
    val scheme = MaterialTheme.colorScheme
    val terms = listOf(3, 6, 12)
    val isDark = boroIsDarkTheme()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Plazo de Pago",
                style = TextStyle(
                    fontFamily = interFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = boroOnSurfacePrimary()
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                terms.forEach { term ->
                    val isSelected = selectedTerm == term
                    val selectedBg =
                        if (isDark) ApplyLoanDarkAccent else scheme.primary
                    val selectedLabelColor =
                        if (isDark) Color.White else scheme.onPrimary
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(
                                color = if (isSelected) selectedBg else scheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = if (isSelected) 0.dp else 1.dp,
                                color = if (isSelected) Color.Transparent else scheme.outline.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onTermSelected(term) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$term meses",
                            style = TextStyle(
                                fontFamily = interFont,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color =
                                    if (isSelected) selectedLabelColor
                                    else scheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Suppress("DEPRECATION")
fun PurposeDropdownCard(
    selectedPurpose: String,
    onPurposeSelected: (String) -> Unit
) {
    val interFont = interFontFamily()
    var expanded by remember { mutableStateOf(false) }
    val purposes = listOf("Gastos Personales", "Salud", "Educación", "Negocio", "Viajes")
    val scheme = MaterialTheme.colorScheme
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "¿Para qué usarás el préstamo?",
                style = TextStyle(
                    fontFamily = interFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = boroOnSurfacePrimary()
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedPurpose,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Selecciona un motivo", color = BoroLightSlate) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = boroAuthTextFieldColors(),
                    textStyle = TextStyle(fontFamily = interFont, fontSize = 14.sp, color = boroOnSurfacePrimary())
                )
                
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    purposes.forEach { purpose ->
                        DropdownMenuItem(
                            text = { Text(purpose, fontFamily = interFont) },
                            onClick = {
                                onPurposeSelected(purpose)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ApplicationSummaryCard(result: LoanCalculationResult) {
    val interFont = interFontFamily()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(containerColor = BoroNavy),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "↗",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoroGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Resumen de tu Préstamo",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            SummaryRow("Monto solicitado", result.requestedAmount)
            SummaryRow("Tasa de interés", result.interestRate, valueColor = BoroGold)
            SummaryRow("Plazo", result.term)
            SummaryRow("Pago mensual", result.monthlyPayment)
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = Color.White.copy(alpha = 0.1f)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total a pagar",
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                )
                Text(
                    text = result.totalToPay,
                    style = TextStyle(
                        fontFamily = interFont,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = BoroGold
                    )
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = Color.White
) {
    val interFont = interFontFamily()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = interFont,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
        )
        Text(
            text = value,
            style = TextStyle(
                fontFamily = interFont,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        )
    }
}

@Composable
fun SubmitApplicationButton(onClick: () -> Unit) {
    val isDark = boroIsDarkTheme()
    val bgColor = if (isDark) ApplyLoanDarkAccent else BoroGold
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
        Text(
            text = "Enviar Solicitud",
            style = TextStyle(
                fontFamily = interFontFamily(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
    }
}
@Composable
fun LoanSuccessDialog(
    onDismiss: () -> Unit,
    onAccept: () -> Unit
) {
    val interFont = interFontFamily()
    val scheme = MaterialTheme.colorScheme
    val isDark = boroIsDarkTheme()

    val iconCircleBg =
        if (isDark) LoanSuccessIconCircleDark
        else Color(0xFFD7FBE3)
    val bodyTextColor =
        if (isDark) Color.White.copy(alpha = 0.92f)
        else scheme.onSurfaceVariant
    val acceptButtonBg =
        if (isDark) ApplyLoanDarkAccent
        else scheme.primary
    val acceptButtonLabel =
        if (isDark) Color.White
        else scheme.onPrimary
    val dialogSurfaceColor =
        if (isDark) BoroDarkCardContainer
        else Color.White

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 380.dp),
                shape = RoundedCornerShape(28.dp),
                color = dialogSurfaceColor,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(iconCircleBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.exitoso),
                            contentDescription = "Éxito",
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "¡Solicitud Enviada!",
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 24.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = boroOnSurfacePrimary()
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Clip
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Tu solicitud está siendo procesada. \nTe notificaremos pronto sobre el \nresultado.",
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Normal,
                            color = bodyTextColor
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = onAccept,
                        modifier = Modifier
                            .width(300.dp)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = acceptButtonBg),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp
                        ),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
                    ) {
                        Text(
                            text = "Aceptar",
                            style = TextStyle(
                                fontFamily = interFont,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Medium,
                                color = acceptButtonLabel,
                                textAlign = TextAlign.Center
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
