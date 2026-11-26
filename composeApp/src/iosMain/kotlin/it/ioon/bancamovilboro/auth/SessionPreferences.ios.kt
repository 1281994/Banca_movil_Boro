package it.ioon.bancamovilboro.auth

import it.ioon.bancamovilboro.auth.model.LoginResponse
import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults

private const val KEY_SESSION_JSON = "session_json"

actual object SessionPreferences {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    actual fun saveSession(response: LoginResponse) {
        val encoded = json.encodeToString(LoginResponse.serializer(), response)
        NSUserDefaults.standardUserDefaults.setObject(encoded, forKey = KEY_SESSION_JSON)
    }

    actual fun loadSession(): LoginResponse? {
        val raw = NSUserDefaults.standardUserDefaults.stringForKey(KEY_SESSION_JSON) ?: return null
        return runCatching { json.decodeFromString(LoginResponse.serializer(), raw) }.getOrNull()
    }

    actual fun clear() {
        NSUserDefaults.standardUserDefaults.removeObjectForKey(KEY_SESSION_JSON)
    }
}
