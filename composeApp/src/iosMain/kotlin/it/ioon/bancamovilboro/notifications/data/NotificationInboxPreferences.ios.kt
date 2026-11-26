package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.notifications.model.AppNotification
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults

private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

actual object NotificationInboxPreferences {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults()

    private fun storageKey(): String {
        val userId = NotificationUserScope.activeUserId
        return if (userId.isBlank()) "notification_inbox_json" else "notification_inbox_json_$userId"
    }

    actual fun loadInbox(): List<AppNotification> =
        runCatching {
            val raw = defaults.stringForKey(storageKey()) ?: return@runCatching emptyList()
            if (raw.isBlank()) emptyList() else json.decodeFromString<List<AppNotification>>(raw)
        }.getOrDefault(emptyList())

    actual fun saveInbox(notifications: List<AppNotification>) {
        defaults.setObject(json.encodeToString(notifications), forKey = storageKey())
    }

    actual fun clearForActiveUser() {
        defaults.removeObjectForKey(storageKey())
    }
}
