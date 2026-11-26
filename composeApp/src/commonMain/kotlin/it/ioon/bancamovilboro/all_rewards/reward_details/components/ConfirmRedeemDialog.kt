package it.ioon.bancamovilboro.all_rewards.reward_details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import it.ioon.bancamovilboro.theme.boroIsDarkTheme

private val BoroGold = Color(0xFFD4A843)
private val DialogDarkBg = Color(0xFF191D21)
private val DialogShape = RoundedCornerShape(16.dp)

@Composable
fun ConfirmRedeemDialog(
    pointsToDeduct: Int,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val dark = boroIsDarkTheme()
    val dialogBg = if (dark) DialogDarkBg else Color.White
    val titleColor = if (dark) Color.White else Color(0xFF1F2E54)
    val bodyMutedColor = if (dark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val cancelButtonBg = if (dark) Color(0xFF2A3038) else Color(0xFFF3F4F6)
    val cancelButtonText = if (dark) Color(0xFFCBD5E1) else Color(0xFF64748B)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .wrapContentHeight()
                    .background(color = dialogBg, shape = DialogShape)
                    .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(64.dp)
                        .background(color = Color(0x1AD29A21), shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedRegaloGif(modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "¿Esta accion aun no esta disponible?",
                fontSize = 20.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Medium,
                color = titleColor,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text =
                    buildAnnotatedString {
                        withStyle(style = SpanStyle(color = bodyMutedColor, fontSize = 16.sp)) {
                            append(" Cuando este disponible se descontarán ")
                        }
                        withStyle(
                            style =
                                SpanStyle(
                                    color = BoroGold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                        ) {
                            append("${pointsToDeduct} puntos")
                        }
                        withStyle(style = SpanStyle(color = bodyMutedColor, fontSize = 16.sp)) {
                            append("  que es el precio del producto si usted desea canjearlo")
                        }
                    },
                lineHeight = 24.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onConfirm,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1F2E54),
                        contentColor = Color.White,
                    ),
                contentPadding = PaddingValues(top = 11.dp, bottom = 13.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp),
            ) {
                Text(
                    text = "ACEPTAR",
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            /*Button(
                onClick = onCancel,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = cancelButtonBg,
                        contentColor = cancelButtonText,
                    ),
                contentPadding = PaddingValues(top = 11.dp, bottom = 13.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp),
            ) {
                Text(
                    text = "Cancelar",
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
            */
        }
    }
}
