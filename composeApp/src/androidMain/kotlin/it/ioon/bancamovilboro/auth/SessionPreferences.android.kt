package it.ioon.bancamovilboro.auth

import android.content.Context
import android.content.SharedPreferences
import it.ioon.bancamovilboro.auth.model.LoginResponse
import kotlinx.serialization.json.Json

private const val PREFS_NAME = "boro_app_prefs"
private const val KEY_SESSION_JSON = "session_json"

actual object SessionPreferences {
    private var prefs: SharedPreferences? = null
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    /** Llamar desde MainActivity antes de componer UI. */
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    actual fun saveSession(response: LoginResponse) {
        val encoded = json.encodeToString(LoginResponse.serializer(), response)
        prefs?.edit()?.putString(KEY_SESSION_JSON, encoded)?.apply()
    }

    actual fun loadSession(): LoginResponse? {
        val raw = prefs?.getString(KEY_SESSION_JSON, null) ?: return null
        return runCatching { json.decodeFromString(LoginResponse.serializer(), raw) }.getOrNull()
    }

    actual fun clear() {
        prefs?.edit()?.remove(KEY_SESSION_JSON)?.apply()
    }
}
