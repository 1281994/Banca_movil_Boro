package it.ioon.bancamovilboro.auth

/**
 * Preferencia del usuario para habilitar/deshabilitar inicio biométrico.
 */
expect object BiometricPreferences {
    fun isEnabled(): Boolean

    fun setEnabled(enabled: Boolean)
}
