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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.boro_leon
import bancamovilboro.composeapp.generated.resources.icon_user
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import it.ioon.bancamovilboro.reusable_components.buttons.BoroPrimaryButton
import it.ioon.bancamovilboro.theme.boroAuthFieldBorderColor
import it.ioon.bancamovilboro.theme.boroAuthPlaceholderColor
import it.ioon.bancamovilboro.theme.boroAuthLoginTextFieldColors
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

// ── Colores de auth (compartidos vía mismo paquete)
internal val BoroNavyUi = Color(0xFF1A2744)
internal val BoroGoldUi = Color(0xFFD4A843)

private val BoroInputBg = Color(0xFFF5F7FA)
private val BoroError   = Color(0xFFE53935)

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

/** Imagen de fondo compartida por login y contraseña (`composeResources/drawable/Container.png`). */
@Composable
internal fun BoroAuthBackground(modifier: Modifier = Modifier) {
    SplashGifBackground(modifier = modifier.fillMaxSize())
}

/** Logo `boro_leon.png` (PNG con alpha); sin fondo opaco para que se vea [BoroAuthBackground] detrás. */
@Composable
internal fun BoroAuthHeaderLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(400.dp)
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(Res.drawable.boro_leon),
            contentDescription = "Boro",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ---------------------------------------------------------------------------
// LoginScreen — Paso 1: usuario
// ---------------------------------------------------------------------------

@Composable
fun LoginScreen(
    state: LoginUiState.UsernameStep,
    onUsernameChanged: (String) -> Unit,
    onContinue: () -> Unit,
    onForgotUsername: () -> Unit = {},
    onRegister: () -> Unit = {},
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
        // ── Header de LoginScreen
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 87.dp, bottom = 24.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoroAuthHeaderLogo()
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tu aplicación de microfinanzas de confianza",
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(400),
                    color = Color(0xB2FFFFFF),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "¡Bienvenid@!",
                style = TextStyle(
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = Color(0xFFFFFFFF),
                    textAlign = TextAlign.Center,
                )
            )
            Spacer(modifier = Modifier.height(31.dp))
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
                    text = "Usuario",
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(500),
                        color = boroOnSurfacePrimary(),
                    ),
                 )
                Spacer(modifier = Modifier.height(8.dp))

                val highlightEmptyUsername =
                    state.error != null && state.username.trim().isEmpty()
                val usernameInteractionSource = remember { MutableInteractionSource() }
                val isUsernameFocused by usernameInteractionSource.collectIsFocusedAsState()
                val usernameBorderColor =
                    boroAuthFieldBorderColor(
                        isFocused = isUsernameFocused,
                        isError = state.error != null,
                        highlightEmptyValidation = highlightEmptyUsername,
                    )
                val usernameFieldShape = RoundedCornerShape(12.dp)

                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (highlightEmptyUsername) 2.dp else 1.dp,
                                    color = usernameBorderColor,
                                    shape = usernameFieldShape,
                                ),
                    ) {
                        OutlinedTextField(
                            value = state.username,
                            onValueChange = onUsernameChanged,
                            interactionSource = usernameInteractionSource,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Ingresa tu usuario",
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
                                    painter = painterResource(Res.drawable.icon_user),
                                    contentDescription = "Usuario",
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            singleLine = true,
                            isError = false,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = { onContinue() }),
                            shape = usernameFieldShape,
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

                Spacer(modifier = Modifier.height(31.dp))

                BoroPrimaryButton(
                    text = "Continuar",
                    onClick = onContinue,
                    darkContainerColor = Color(0xFF1F2E54),
                )

                /*
                Spacer(modifier = Modifier.height(24.dp))

                TextButton(
                    onClick = onForgotUsername,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "¿Olvidaste tu usuario?",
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

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onRegister,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append("¿No tienes cuenta? ")
                            withStyle(style = SpanStyle(color = Color(210, 154, 33))) {
                                append("Registrarse")
                            }
                        },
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
            }
        }
        }
    }
}
