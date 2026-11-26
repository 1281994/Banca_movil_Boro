package it.ioon.bancamovilboro.notifications.system

import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.sound.NotificationSoundCache
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

actual object SystemNotificationPresenter {
    actual fun show(notification: AppNotification) {
        val sound =
            NotificationSoundCache.notificationSound()
                ?: UNNotificationSound.defaultSound

        val content =
            UNMutableNotificationContent().apply {
                setTitle(notification.title)
                setBody(notification.description)
                setSound(sound)
            }

        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(0.5, false)
        val request =
            UNNotificationRequest.requestWithIdentifier(
                notification.dedupKey,
                content,
                trigger,
            )

        UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(request) { }
    }
}
