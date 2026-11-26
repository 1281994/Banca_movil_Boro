package it.ioon.bancamovilboro.notifications.data

actual object NotificationReadPreferences {
    private val readKeysByUser = mutableMapOf<String, MutableSet<String>>()

    private fun keysForActiveUser(): MutableSet<String> {
        val userId = NotificationUserScope.activeUserId.ifBlank { "_default" }
        return readKeysByUser.getOrPut(userId) { mutableSetOf() }
    }

    actual fun getReadKeys(): Set<String> = keysForActiveUser().toSet()

    actual fun markRead(keys: Set<String>) {
        if (keys.isEmpty()) return
        keysForActiveUser().addAll(keys)
    }

    actual fun removeReadKeys(keys: Set<String>) {
        if (keys.isEmpty()) return
        keysForActiveUser().removeAll(keys)
    }

    actual fun clearForActiveUser() {
        val userId = NotificationUserScope.activeUserId.ifBlank { "_default" }
        readKeysByUser.remove(userId)
    }
}
