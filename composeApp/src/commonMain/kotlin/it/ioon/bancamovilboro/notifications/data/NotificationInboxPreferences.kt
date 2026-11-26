package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.notifications.model.AppNotification

/**
 * Bandeja persistente por usuario: las notificaciones permanecen hasta marcarlas como leídas.
 */
expect object NotificationInboxPreferences {
    fun loadInbox(): List<AppNotification>
    fun saveInbox(notifications: List<AppNotification>)
    fun clearForActiveUser()
}
