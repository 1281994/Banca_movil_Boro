package it.ioon.bancamovilboro.notifications.data

import android.content.Context
import android.content.SharedPreferences
import it.ioon.bancamovilboro.notifications.model.AppNotification
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val PREFS_NAME = "boro_notifications_inbox_prefs"

private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

actual object NotificationInboxPreferences {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun storageKey(): String {
        val userId = NotificationUserScope.activeUserId
        return if (userId.isBlank()) "notification_inbox_json" else "notification_inbox_json_$userId"
    }

    actual fun loadInbox(): List<AppNotification> =
        runCatching {
            val raw = prefs?.getString(storageKey(), null) ?: return@runCatching emptyList()
            if (raw.isBlank()) emptyList() else json.decodeFromString<List<AppNotification>>(raw)
        }.getOrDefault(emptyList())

    actual fun saveInbox(notifications: List<AppNotification>) {
        prefs?.edit()?.putString(storageKey(), json.encodeToString(notifications))?.apply()
    }

    actual fun clearForActiveUser() {
        prefs?.edit()?.remove(storageKey())?.apply()
    }
}
