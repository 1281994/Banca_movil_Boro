package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.notifications.model.AppNotification

actual object NotificationInboxPreferences {
    private val inboxByUser = mutableMapOf<String, List<AppNotification>>()

    private fun userId(): String = NotificationUserScope.activeUserId.ifBlank { "_default" }

    actual fun loadInbox(): List<AppNotification> = inboxByUser[userId()].orEmpty()

    actual fun saveInbox(notifications: List<AppNotification>) {
        inboxByUser[userId()] = notifications
    }

    actual fun clearForActiveUser() {
        inboxByUser.remove(userId())
    }
}
