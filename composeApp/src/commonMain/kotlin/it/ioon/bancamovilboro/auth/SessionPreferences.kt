package it.ioon.bancamovilboro.auth

import it.ioon.bancamovilboro.auth.model.LoginResponse

/**
 * Persistencia de sesión entre reinicios de la app.
 * - Android: SharedPreferences
 * - iOS: NSUserDefaults
 */
expect object SessionPreferences {
    fun saveSession(response: LoginResponse)

    fun loadSession(): LoginResponse?

    fun clear()
}
