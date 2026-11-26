package it.ioon.bancamovilboro.auth.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.icon_back
import bancamovilboro.composeapp.generated.resources.icon_eye
import bancamovilboro.composeapp.generated.resources.icon_lock
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import it.ioon.bancamovilboro.reusable_components.buttons.BoroPrimaryButton
import it.ioon.bancamovilboro.theme.boroAuthFieldBorderColor
import it.ioon.bancamovilboro.theme.boroAuthPlaceholderColor
import it.ioon.bancamovilboro.theme.boroAuthLoginTextFieldColors
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

// Colores privados (BoroNavyUi, BoroGoldUi vienen de LoginScreen.kt, mismo paquete)
private val BoroInputBg = Color(0xFFF5F7FA)
private val BoroError   = Color(0xFFE53935)

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

// ---------------------------------------------------------------------------
// PasswordScreen — Paso 2: contraseña
// ---------------------------------------------------------------------------

@Composable
fun PasswordScreen(
    state: LoginUiState.PasswordStep,
    onPasswordChanged: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    onLogin: () -> Unit,
    onForgotPassword: () -> Unit = {},
    onBackToUsername: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
    ) {
        BoroAuthBackground()
        Column(Modifier.fillMaxSize()) {
        // ── Header de PasswordScreen: logo + saludo + mensaje
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 87.dp, bottom = 24.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoroAuthHeaderLogo()

            Spacer(modifier = Modifier.height(16.dp))

            // Saludo personalizado
            Text(
                text = "¡Hola, ${state.username}!",
                style = TextStyle(
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = Color(0xFFFFFFFF),
                    textAlign = TextAlign.Center,
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mensaje de apoyo
            Text(
                text = "Ingresa tu contraseña para continuar",
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(400),
                    color = Color(0xB2FFFFFF),
                    textAlign = TextAlign.Center,
                )
            )
        }

        // ── Panel blanco
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 3.dp),
            ) {
                Spacer(modifier = Modifier.height(31.dp))

                Text(
                    text = "Contraseña",
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(500),
                        color = boroOnSurfacePrimary(),
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))

                val highlightEmptyPassword =
                    state.error != null && state.password.isBlank()
                val passwordInteractionSource = remember { MutableInteractionSource() }
                val isPasswordFocused by passwordInteractionSource.collectIsFocusedAsState()
                val passwordBorderColor =
                    boroAuthFieldBorderColor(
                        isFocused = isPasswordFocused,
                        isError = state.error != null,
                        highlightEmptyValidation = highlightEmptyPassword,
                    )
                val passwordFieldShape = RoundedCornerShape(12.dp)

                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (highlightEmptyPassword) 2.dp else 1.dp,
                                    color = passwordBorderColor,
                                    shape = passwordFieldShape,
                                ),
                    ) {
                        OutlinedTextField(
                            value = state.password,
                            onValueChange = onPasswordChanged,
                            interactionSource = passwordInteractionSource,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Ingresa tu contraseña",
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontFamily = interFontFamily(),
                                        fontWeight = FontWeight(400),
                                        color = boroAuthPlaceholderColor(),
                                    ),
                                )
                            },
                            leadingIcon = {
                                Image(
                                    painter = painterResource(Res.drawable.icon_lock),
                                    contentDescription = "Contraseña",
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = onToggleVisibility) {
                                    Image(
                                        painter = painterResource(Res.drawable.icon_eye),
                                        contentDescription = if (state.passwordVisible) "Ocultar" else "Mostrar",
                                        modifier = Modifier.size(22.dp),
                                        alpha = if (state.passwordVisible) 1f else 0.45f,
                                    )
                                }
                            },
                            visualTransformation =
                                if (state.passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                            singleLine = true,
                            isError = false,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = { onLogin() }),
                            shape = passwordFieldShape,
                            colors = boroAuthLoginTextFieldColors(),
                        )
                    }
                    if (state.error != null) {
                        Text(
                            text = state.error,
                            modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                            style =
                                TextStyle(
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontFamily = interFontFamily(),
                                    fontWeight = FontWeight(400),
                                    color = BoroError,
                                ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                BoroPrimaryButton(
                    text = "Iniciar Sesión",
                    onClick = onLogin,
                    darkContainerColor = Color(0xFF1F2E54),
                )

                /*
                Spacer(modifier = Modifier.height(24.dp))

                TextButton(
                    onClick = onForgotPassword,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight(400),
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center,
                        )
                    )
                }
                */

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(
                    onClick = onBackToUsername,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.icon_back),
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            colorFilter =
                                if (boroIsDarkTheme()) ColorFilter.tint(Color(0xFFCBD5E1)) else null
                        )
                        Text(
                            text = "Ingresar con otro usuario",
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight(500),
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center,
                            )
                        )
                     }
                 }
            }
        }
        }
    }
}

// ---------------------------------------------------------------------------
// LoadingScreen
// ---------------------------------------------------------------------------

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        BoroAuthBackground()
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = BoroGoldUi,
                strokeWidth = 3.dp,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Iniciando sesión...",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 15.sp
            )
        }
    }
}
