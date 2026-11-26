package it.ioon.bancamovilboro.notifications.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val PREFS_NAME = "boro_notifications_dedup_prefs"

private val json = Json { ignoreUnknownKeys = true }

actual object NotificationReadPreferences {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun storageKey(): String {
        val userId = NotificationUserScope.activeUserId
        return if (userId.isBlank()) "notification_read_keys_json" else "notification_read_keys_json_$userId"
    }

    actual fun getReadKeys(): Set<String> =
        runCatching {
            val raw = prefs?.getString(storageKey(), null) ?: return@runCatching emptySet()
            if (raw.isBlank()) emptySet() else json.decodeFromString<List<String>>(raw).toSet()
        }.getOrDefault(emptySet())

    actual fun markRead(keys: Set<String>) {
        if (keys.isEmpty()) return
        val merged = getReadKeys() + keys
        prefs?.edit()?.putString(storageKey(), json.encodeToString(merged.toList()))?.apply()
    }

    actual fun removeReadKeys(keys: Set<String>) {
        if (keys.isEmpty()) return
        val merged = getReadKeys() - keys
        prefs?.edit()?.putString(storageKey(), json.encodeToString(merged.toList()))?.apply()
    }

    actual fun clearForActiveUser() {
        prefs?.edit()?.remove(storageKey())?.apply()
    }
}
