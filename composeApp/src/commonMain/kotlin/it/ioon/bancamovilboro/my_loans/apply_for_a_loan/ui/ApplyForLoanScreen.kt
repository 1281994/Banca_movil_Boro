package it.ioon.bancamovilboro.my_loans.apply_for_a_loan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.icon_back
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.my_loans.apply_for_a_loan.model.LoanApplicationForm
import it.ioon.bancamovilboro.theme.BoroDarkInputBorder
import it.ioon.bancamovilboro.theme.BoroDarkInputFill
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import it.ioon.bancamovilboro.my_loans.apply_for_a_loan.model.LoanCalculationResult
import it.ioon.bancamovilboro.my_loans.apply_for_a_loan.ui.components.*
import org.jetbrains.compose.resources.painterResource

private val BoroGold = Color(0xFFD4A843)

@Composable
fun ApplyForLoanScreen(onBack: () -> Unit) {
    var form by remember { mutableStateOf(LoanApplicationForm()) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    
    // Success Dialog logic
    if (showSuccessDialog) {
        LoanSuccessDialog(
            onDismiss = { showSuccessDialog = false },
            onAccept = {
                showSuccessDialog = false
                onBack() // Navega hacia atrás después de aceptar
            }
        )
    }

    // Mock calculation logic
    val calculationResult = remember(form.amount, form.selectedTermMonths) {
        val amountInt = form.amount.toDoubleOrNull() ?: 0.0
        val interest = 0.12
        val total = amountInt * (1 + (interest * form.selectedTermMonths / 12))
        val monthly = total / form.selectedTermMonths
        
        LoanCalculationResult(
            requestedAmount = "C$" + formatAmount(amountInt),
            interestRate = "12%",
            term = "${form.selectedTermMonths} meses",
            monthlyPayment = "C$" + formatAmount(monthly),
            totalToPay = "C$" + formatAmount(total)
        )
    }

    Box(Modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
        // Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                painter = painterResource(Res.drawable.icon_back),
                contentDescription = "Volver",
                tint = Color.White,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )

            Text(
                text = "Solicitar Préstamo",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Main Surface
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = boroSurfaceSheetColor()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AmountInputCard(
                    amount = form.amount,
                    onAmountChange = { form = form.copy(amount = it) }
                )
                
                TermSelectionCard(
                    selectedTerm = form.selectedTermMonths,
                    onTermSelected = { form = form.copy(selectedTermMonths = it) }
                )
                
                PurposeDropdownCard(
                    selectedPurpose = form.purpose,
                    onPurposeSelected = { form = form.copy(purpose = it) }
                )
                
                ApplicationSummaryCard(result = calculationResult)
                
                // Terms and Conditions Footer
                TermsFooter(
                    accepted = form.acceptsTerms,
                    onToggle = { form = form.copy(acceptsTerms = it) }
                )
                
                SubmitApplicationButton(onClick = { showSuccessDialog = true })
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
        }
    }
}

@Composable
fun TermsFooter(
    accepted: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val interFont = interFontFamily()
    val isDark = boroIsDarkTheme()

    val footerBg =
        if (isDark) BoroDarkInputFill
        else Color(0xFFEFF6FF)
    val footerBorder =
        if (isDark) BoroDarkInputBorder
        else Color(0xFFDBEAFE)
    val baseTextColor =
        if (isDark) Color.White.copy(alpha = 0.88f)
        else Color(0xFF1E3A8A)
    val linkColor =
        if (isDark) BoroGold
        else Color(0xFF1E40AF)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .background(footerBg, RoundedCornerShape(16.dp))
            .border(1.dp, footerBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = accepted,
                onCheckedChange = onToggle,
                colors =
                    CheckboxDefaults.colors(
                        checkedColor = BoroGold,
                        uncheckedColor =
                            if (isDark) Color.White.copy(alpha = 0.5f)
                            else Color(0xFF64748B),
                    ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buildAnnotatedString {
                    append("Acepto los ")
                    withStyle(
                        SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.SemiBold,
                        )
                    ) {
                        append("términos y condiciones")
                    }
                    append(" y la ")
                    withStyle(
                        SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.SemiBold,
                        )
                    ) {
                        append("política de privacidad")
                    }
                    append(" del préstamo")
                },
                style = TextStyle(
                    fontFamily = interFont,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = baseTextColor
                )
            )
        }
    }
}

private fun formatAmount(value: Double): String {
    return try {
        val parts = value.toString().split(".")
        val integerPart = parts[0].reversed().chunked(3).joinToString(",").reversed()
        val decimalPart = if (parts.size > 1) {
            val d = parts[1]
            if (d.length >= 2) d.substring(0, 2) else d.padEnd(2, '0')
        } else "00"
        "$integerPart.$decimalPart"
    } catch (_: Exception) {
        "0.00"
    }
}
