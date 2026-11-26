package it.ioon.bancamovilboro.notifications.data

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.Foundation.NSUserDefaults

private val json = Json { ignoreUnknownKeys = true }

actual object NotificationReadPreferences {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults()

    private fun storageKey(): String {
        val userId = NotificationUserScope.activeUserId
        return if (userId.isBlank()) "notification_read_keys_json" else "notification_read_keys_json_$userId"
    }

    actual fun getReadKeys(): Set<String> =
        runCatching {
            val raw = defaults.stringForKey(storageKey()) ?: return@runCatching emptySet()
            if (raw.isBlank()) emptySet() else json.decodeFromString<List<String>>(raw).toSet()
        }.getOrDefault(emptySet())

    actual fun markRead(keys: Set<String>) {
        if (keys.isEmpty()) return
        val merged = getReadKeys() + keys
        defaults.setObject(json.encodeToString(merged.toList()), forKey = storageKey())
    }

    actual fun removeReadKeys(keys: Set<String>) {
        if (keys.isEmpty()) return
        val merged = getReadKeys() - keys
        defaults.setObject(json.encodeToString(merged.toList()), forKey = storageKey())
    }

    actual fun clearForActiveUser() {
        defaults.removeObjectForKey(storageKey())
    }
}
