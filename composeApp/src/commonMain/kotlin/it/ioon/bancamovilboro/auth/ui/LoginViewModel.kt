package it.ioon.bancamovilboro.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.ioon.bancamovilboro.auth.BiometricAuthenticator
import it.ioon.bancamovilboro.auth.BiometricPreferences
import it.ioon.bancamovilboro.auth.SessionPreferences
import it.ioon.bancamovilboro.auth.UserSessionCache
import it.ioon.bancamovilboro.notifications.NotificationDeliveryCoordinator
import it.ioon.bancamovilboro.notifications.data.NotificationsRepository
import it.ioon.bancamovilboro.auth.data.AuthRepository
import it.ioon.bancamovilboro.auth.model.LoginResponse
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Estado de la UI
// ---------------------------------------------------------------------------

sealed interface LoginUiState {
    data object Idle : LoginUiState
    /** Pantalla de arranque (Figma Loading Page) antes del login. */
    data object Splash : LoginUiState
    data object Loading : LoginUiState
    data class UsernameStep(
        val username: String = "",
        val error: String? = null
    ) : LoginUiState
    data class PasswordStep(
        val username: String,
        val password: String = "",
        val passwordVisible: Boolean = false,
        val error: String? = null
    ) : LoginUiState
    data class BiometricStep(
        val savedSession: LoginResponse,
        val error: String? = null
    ) : LoginUiState
    data class Success(val loginResponse: LoginResponse) : LoginUiState
}

// ---------------------------------------------------------------------------
// ViewModel
// ---------------------------------------------------------------------------

class LoginViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Splash)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(SPLASH_DISPLAY_MS)
            if (_uiState.value is LoginUiState.Splash) {
                val savedSession = SessionPreferences.loadSession()
                if (savedSession != null) {
                    val shouldUseBiometric =
                        BiometricPreferences.isEnabled() && BiometricAuthenticator.isAvailable()
                    if (shouldUseBiometric) {
                        _uiState.update { LoginUiState.BiometricStep(savedSession = savedSession) }
                    } else {
                        UserSessionCache.syncFromLogin(savedSession)
                        _uiState.update { LoginUiState.Success(savedSession) }
                    }
                } else {
                    _uiState.update { LoginUiState.UsernameStep() }
                }
            }
        }
    }

    // ---- Paso 1: Username ------------------------------------------------

    fun onUsernameChanged(value: String) {
        val current = _uiState.value
        if (current is LoginUiState.UsernameStep) {
            _uiState.update { LoginUiState.UsernameStep(username = value, error = null) }
        }
    }

    fun onContinue() {
        val current = _uiState.value as? LoginUiState.UsernameStep ?: return
        val username = current.username.trim()

        if (username.isEmpty()) {
            _uiState.update {
                LoginUiState.UsernameStep(
                    username = current.username,
                    error = "Ingresa tu usuario",
                )
            }
            return
        }

        if (!repository.isValidUsername(username)) {
            _uiState.update {
                LoginUiState.UsernameStep(
                    username = current.username,
                    error = "El usuario debe tener al menos 3 caracteres",
                )
            }
            return
        }

        // Usuario válido → avanzar al paso de contraseña
        _uiState.update { LoginUiState.PasswordStep(username = username) }
    }

    // ---- Paso 2: Password ------------------------------------------------

    fun onPasswordChanged(value: String) {
        val current = _uiState.value
        if (current is LoginUiState.PasswordStep) {
            _uiState.update { current.copy(password = value, error = null) }
        }
    }

    fun onTogglePasswordVisibility() {
        val current = _uiState.value as? LoginUiState.PasswordStep ?: return
        _uiState.update { current.copy(passwordVisible = !current.passwordVisible) }
    }

    fun onLogin() {
        val current = _uiState.value as? LoginUiState.PasswordStep ?: return

        if (current.password.isBlank()) {
            _uiState.update { current.copy(error = "Ingresa tu contraseña") }
            return
        }

        viewModelScope.launch {
            _uiState.update { LoginUiState.Loading }
            val result = repository.login(current.username, current.password)
            result.fold(
                onSuccess = { response ->
                    UserSessionCache.syncFromLogin(response)
                    SessionPreferences.saveSession(response)
                    _uiState.update { LoginUiState.Success(response) }
                },
                onFailure = { error ->
                    _uiState.update {
                        LoginUiState.PasswordStep(
                            username = current.username,
                            password = current.password,
                            error = error.message ?: "Error al iniciar sesión"
                        )
                    }
                }
            )
        }
    }

    // ---- Navegación -------------------------------------------------------

    fun onBackToUsername() {
        val current = _uiState.value as? LoginUiState.PasswordStep ?: return
        _uiState.update { LoginUiState.UsernameStep(username = current.username) }
    }

    fun onResetToUsername() {
        UserSessionCache.clear()
        SessionPreferences.clear()
        NotificationsRepository.onLogout()
        _uiState.update { LoginUiState.UsernameStep() }
    }

    fun onBiometricLogin() {
        val current = _uiState.value as? LoginUiState.BiometricStep ?: return
        viewModelScope.launch {
            _uiState.update { LoginUiState.Loading }
            val authenticated =
                BiometricAuthenticator.authenticate(
                    reason = "Usa tu desbloqueo del dispositivo para continuar"
                )

            if (authenticated) {
                UserSessionCache.syncFromLogin(current.savedSession)
                _uiState.update { LoginUiState.Success(current.savedSession) }
            } else {
                _uiState.update {
                    current.copy(
                        error = "No se pudo validar tu identidad biométrica. Intenta de nuevo."
                    )
                }
            }
        }
    }

    fun onBiometricLoginWithPasswordFallback() {
        _uiState.update { LoginUiState.UsernameStep() }
    }

    companion object {
        private const val SPLASH_DISPLAY_MS = 5_000L
    }
}
