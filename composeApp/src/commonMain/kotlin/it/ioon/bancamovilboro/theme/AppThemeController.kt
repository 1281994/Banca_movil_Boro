package it.ioon.bancamovilboro.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Estado global del tema:
 * - Por defecto sigue el tema del sistema.
 * - Si el usuario toca el switch manualmente, se guarda override local.
 */
object AppThemeController {
    private val _followsSystem = MutableStateFlow(DarkModePreferences.isFollowSystemEnabled())
    private val _manualDarkMode = MutableStateFlow(DarkModePreferences.isDarkModeEnabled())

    val followsSystem: StateFlow<Boolean> = _followsSystem.asStateFlow()
    val manualDarkMode: StateFlow<Boolean> = _manualDarkMode.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        if (!_followsSystem.value && _manualDarkMode.value == enabled) return

        DarkModePreferences.setFollowSystemEnabled(false)
        DarkModePreferences.setDarkModeEnabled(enabled)
        _followsSystem.value = false
        _manualDarkMode.value = enabled
    }
}
