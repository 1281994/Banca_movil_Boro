package it.ioon.bancamovilboro

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import it.ioon.bancamovilboro.notifications.ensurePlatformNotificationSetup
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import it.ioon.bancamovilboro.auth.ui.*
import it.ioon.bancamovilboro.home.ui.HomeScreen
import it.ioon.bancamovilboro.theme.AppThemeController
import it.ioon.bancamovilboro.theme.BoroDarkCardContainer
import it.ioon.bancamovilboro.theme.BoroDarkSheetBackground
import it.ioon.bancamovilboro.theme.LocalAppDarkMode

// ---------------------------------------------------------------------------
// Colores de tema global Boro
// ---------------------------------------------------------------------------
private val BoroLightColorScheme =
    lightColorScheme(
        primary = Color(0xFF1A2744),
        onPrimary = Color.White,
        secondary = Color(0xFFD4A843),
        onSecondary = Color(0xFF1A2744),
        background = Color(0xFFF0F2F8),
        surface = Color.White,
        onBackground = Color(0xFF1A2744),
        onSurface = Color(0xFF1A2744),
    )

private val BoroDarkColorScheme =
    darkColorScheme(
        primary = Color(0xFFD4A843),
        onPrimary = Color(0xFF1A2744),
        secondary = Color(0xFF94A3B8),
        onSecondary = Color.White,
        background = BoroDarkSheetBackground,
        surface = BoroDarkCardContainer,
        onBackground = Color.White,
        onSurface = Color.White,
        surfaceVariant = Color(0xFF2A3038),
        onSurfaceVariant = Color(0xFFCBD5E1),
    )

// ---------------------------------------------------------------------------
// Punto de entrada de la app
// ---------------------------------------------------------------------------

@Composable
fun App() {
    val systemIsDark = isSystemInDarkTheme()
    val followsSystem by AppThemeController.followsSystem.collectAsState()
    val manualDarkMode by AppThemeController.manualDarkMode.collectAsState()
    val isDarkMode = if (followsSystem) systemIsDark else manualDarkMode
    val colorScheme =
        when {
            isDarkMode -> BoroDarkColorScheme
            else -> BoroLightColorScheme
        }

    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(LocalAppDarkMode provides isDarkMode) {
            // Permisos de notificación: después del primer frame (evita bloquear el arranque en iOS).
            LaunchedEffect(Unit) {
                delay(400)
                ensurePlatformNotificationSetup()
            }

            // En iOS no siempre hay Lifecycle/ViewModelStoreOwner disponible en commonMain.
            val viewModel = remember { LoginViewModel() }
            val uiState by viewModel.uiState.collectAsState()

            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    when {
                        initialState is LoginUiState.Splash && targetState is LoginUiState.UsernameStep ->
                            fadeIn(animationSpec = tween(420)) togetherWith
                                fadeOut(animationSpec = tween(360))
                        initialState is LoginUiState.PasswordStep && targetState is LoginUiState.UsernameStep ->
                            slideInHorizontally(
                                initialOffsetX = { -it },
                                animationSpec = tween(300)
                            ) togetherWith slideOutHorizontally(
                                targetOffsetX = { it },
                                animationSpec = tween(300)
                            )
                        else ->
                            slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(300)
                            ) togetherWith slideOutHorizontally(
                                targetOffsetX = { -it },
                                animationSpec = tween(300)
                            )
                    }
                },
                // ⚠️ IMPORTANTE: Solo anima cuando CAMBIA EL TIPO de pantalla,
                // no cuando cambia el texto dentro del mismo estado (ej: al escribir).
                contentKey = { state ->
                    when (state) {
                        is LoginUiState.Idle -> 0
                        is LoginUiState.Splash -> -1
                        is LoginUiState.UsernameStep -> 1
                        is LoginUiState.PasswordStep -> 2
                        is LoginUiState.Loading -> 3
                        is LoginUiState.BiometricStep -> 4
                        is LoginUiState.Success -> 5
                    }
                },
                label = "screen_transition"
            ) { state ->
                when (state) {
                    is LoginUiState.Splash -> {
                        SplashScreen()
                    }

                    is LoginUiState.UsernameStep -> {
                        LoginScreen(
                            state = state,
                            onUsernameChanged = viewModel::onUsernameChanged,
                            onContinue = viewModel::onContinue,
                        )
                    }

                    is LoginUiState.PasswordStep -> {
                        PasswordScreen(
                            state = state,
                            onPasswordChanged = viewModel::onPasswordChanged,
                            onToggleVisibility = viewModel::onTogglePasswordVisibility,
                            onLogin = viewModel::onLogin,
                            onBackToUsername = viewModel::onBackToUsername,
                        )
                    }

                    is LoginUiState.Loading -> {
                        LoadingScreen()
                    }

                    is LoginUiState.BiometricStep -> {
                        BiometricLoginScreen(
                            error = state.error,
                            onBiometricLogin = viewModel::onBiometricLogin,
                            onUsePassword = viewModel::onBiometricLoginWithPasswordFallback
                        )
                    }

                    is LoginUiState.Success -> {
                        HomeScreen(
                            fullName = state.loginResponse.fullName,
                            loyaltyPoints = state.loginResponse.loyaltyPoints,
                            estadosCuenta = state.loginResponse.estadosCuenta,
                            userId = state.loginResponse.userId,
                            direccion = state.loginResponse.direccion,
                            barrio = state.loginResponse.barrio,
                            fechaNacimiento = state.loginResponse.fechaNacimiento,
                            celular = state.loginResponse.celular,
                            apellidos = state.loginResponse.apellidos,
                            cedula = state.loginResponse.cedula,
                            onLogout = viewModel::onResetToUsername,
                        )
                    }

                    is LoginUiState.Idle -> {
                        // Estado inicial transitorio — no renderiza nada
                    }
                }
            }
        }
    }
}
