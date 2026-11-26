package it.ioon.bancamovilboro.notifications.system

import it.ioon.bancamovilboro.notifications.model.AppNotification

/**
 * Muestra una notificación en la bandeja del sistema operativo.
 */
expect object SystemNotificationPresenter {
    fun show(notification: AppNotification)
}
