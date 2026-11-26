package it.ioon.bancamovilboro.reusable_components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.closed
import bancamovilboro.composeapp.generated.resources.pregunta
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material3.Icon
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import org.jetbrains.compose.resources.Font
import it.ioon.bancamovilboro.theme.boroIsDarkTheme

private val LogoutCardDarkBg = Color(0xFF191D21)
/** Fondo del botón «Cerrar sesión» en menú oscuro (tinte rojo semitransparente). */
private val LogoutMenuDarkTintBg = Color(0x15EF4444)
private val LogoutDialogDarkBg = Color(0xFF191D21)
private val LogoutConfirmDarkBg = Color(0xFF19233E)
private val LogoutDialogIconCircleDark = Color(0xFF19233E)
private val LogoutConfirmDarkShadow = Color(0xCC2660F3)
private val LogoutConfirmShape = RoundedCornerShape(14.dp)

/** Resplandor azul Figma alrededor del botón Confirmar en modo oscuro. */
private fun Modifier.logoutConfirmDarkButtonStyle(): Modifier =
    this
        .shadow(
            elevation = 4.dp,
            shape = LogoutConfirmShape,
            spotColor = LogoutConfirmDarkShadow,
            ambientColor = LogoutConfirmDarkShadow,
        )
        .shadow(
            elevation = 8.dp,
            shape = LogoutConfirmShape,
            spotColor = LogoutConfirmDarkShadow,
            ambientColor = LogoutConfirmDarkShadow,
        )
        .shadow(
            elevation = 12.dp,
            shape = LogoutConfirmShape,
            spotColor = Color(0x802660F3),
            ambientColor = Color(0x802660F3),
        )
        .border(
            width = 1.5.dp,
            color = LogoutConfirmDarkShadow,
            shape = LogoutConfirmShape,
        )
        .background(color = LogoutConfirmDarkBg, shape = LogoutConfirmShape)

@Composable
fun LogoutCard(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    showConfirmDialog: Boolean = true,
    title: String = "¿Está seguro?",
    message: String = "Al confirmar, aprueba que se\ncierre la sesión de su\ndispositivo.",
    confirmText: String = "Confirmar",
    dismissText: String = "Cancelar",
    /** En menú oscuro: fondo rojo semitransparente con texto rojo. */
    lightBarInDarkMode: Boolean = false,
) {
    var showDialog by remember { mutableStateOf(false) }
    val isDarkMode = boroIsDarkTheme()
    val cardBg =
        when {
            isDarkMode && lightBarInDarkMode -> LogoutMenuDarkTintBg
            isDarkMode -> LogoutCardDarkBg
            else -> Color.White
        }
    val showLightShadows = !isDarkMode

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(bottom = 4.dp)
    ) {
        if (showLightShadows) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .offset(x = (-2).dp, y = 2.dp)
                    .background(
                        color = Color(0x12000000),
                        shape = RoundedCornerShape(16.dp),
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .offset(x = 2.dp, y = 2.dp)
                    .background(
                        color = Color(0x12000000),
                        shape = RoundedCornerShape(16.dp),
                    )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .then(
                    if (showLightShadows) {
                        Modifier
                            .shadow(
                                elevation = 4.dp,
                                spotColor = Color(0x1A000000),
                                ambientColor = Color(0x1A000000),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .shadow(
                                elevation = 6.dp,
                                spotColor = Color(0x1A000000),
                                ambientColor = Color(0x1A000000),
                                shape = RoundedCornerShape(16.dp),
                            )
                    } else {
                        Modifier
                    },
                )
                .background(color = cardBg, shape = RoundedCornerShape(16.dp))
                .clickable {
                    if (showConfirmDialog) showDialog = true else onLogout()
                }
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.closed),
                    contentDescription = "Cerrar sesión",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )

                Text(
                    text = "Cerrar Sesión",
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFFB2C36),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showConfirmDialog && showDialog) {
        LogoutConfirmDialog(
            title = title,
            message = message,
            confirmText = confirmText,
            dismissText = dismissText,
            onDismiss = { showDialog = false },
            onConfirm = {
                showDialog = false
                onLogout()
            }
        )
    }
}

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
private fun LogoutConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val interFont = interFontFamily()
    val isDarkMode = boroIsDarkTheme()
    val dialogBg = if (isDarkMode) LogoutDialogDarkBg else Color.White
    val titleColor = if (isDarkMode) Color.White else Color(0xFF2E3B61)
    val messageColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF4A5565)
    val dismissTextColor = if (isDarkMode) Color(0xFFCBD5E1) else Color(0xFF364153)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = dialogBg,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Icono circular (estilo Figma)
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                color =
                                    if (isDarkMode) {
                                        LogoutDialogIconCircleDark
                                    } else {
                                        Color(0xFFFFF7CC)
                                    },
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.pregunta),
                            contentDescription = "Pregunta",
                            modifier = Modifier.size(34.dp),
                            colorFilter =
                                if (isDarkMode) {
                                    ColorFilter.tint(Color.White)
                                } else {
                                    null
                                },
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = title,
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 24.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            textAlign = TextAlign.Center,
                            letterSpacing = 0.07.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = message,
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Normal,
                            color = messageColor,
                            textAlign = TextAlign.Center
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = dismissText,
                                style = TextStyle(
                                    fontFamily = interFont,
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = dismissTextColor,
                                    textAlign = TextAlign.Center
                                ),
                                textAlign = TextAlign.Center
                            )
                        }

                        if (isDarkMode) {
                            Box(
                                modifier = Modifier.padding(start = 4.dp, top = 4.dp, end = 2.dp),
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .height(60.dp)
                                            .width(144.dp)
                                            .logoutConfirmDarkButtonStyle()
                                            .clickable { onConfirm() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = confirmText,
                                        style =
                                            TextStyle(
                                                fontFamily = interFont,
                                                fontSize = 18.sp,
                                                lineHeight = 28.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                                textAlign = TextAlign.Center,
                                            ),
                                        textAlign = TextAlign.Center,
                                        modifier =
                                            Modifier.padding(
                                                start = 29.dp,
                                                top = 16.dp,
                                                end = 29.dp,
                                                bottom = 16.dp,
                                            ),
                                    )
                                }
                            }
                        } else {
                            Button(
                                onClick = onConfirm,
                                shape = LogoutConfirmShape,
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFD7FBE3),
                                        contentColor = Color(0xFF0B7A3A),
                                    ),
                                elevation =
                                    ButtonDefaults.buttonElevation(
                                        defaultElevation = 0.dp,
                                        pressedElevation = 0.dp,
                                        focusedElevation = 0.dp,
                                        hoveredElevation = 0.dp,
                                    ),
                                modifier =
                                    Modifier
                                        .height(52.dp)
                                        .width(170.dp),
                            ) {
                                Text(
                                    text = confirmText,
                                    style = TextStyle(
                                        fontFamily = interFont,
                                        fontSize = 18.sp,
                                        lineHeight = 28.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF008236),
                                        textAlign = TextAlign.Center,
                                    ),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

