package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.notifications.model.AppNotification

/**
 * Registro de notificaciones ya enviadas al sistema operativo (para no repetir en bandeja del SO).
 */
internal object NotificationSystemDelivery {
    fun isDelivered(dedupKey: String): Boolean =
        when {
            dedupKey.startsWith("payment_success|") ->
                dedupKey in NotificationsDedupPreferences.getNotifiedPaymentSuccessKeys()
            dedupKey.startsWith("points_earned|") ->
                dedupKey in NotificationsDedupPreferences.getNotifiedPointsEarnedKeys()
            dedupKey.startsWith("reward_available|") ->
                dedupKey in NotificationsDedupPreferences.getNotifiedRewardAvailableKeys()
            else -> dedupKey in NotificationsDedupPreferences.getNotifiedPaymentReminderKeys()
        }

    fun markDelivered(dedupKey: String) {
        when {
            dedupKey.startsWith("payment_success|") ->
                NotificationsDedupPreferences.addNotifiedPaymentSuccessKeys(setOf(dedupKey))
            dedupKey.startsWith("points_earned|") ->
                NotificationsDedupPreferences.addNotifiedPointsEarnedKeys(setOf(dedupKey))
            dedupKey.startsWith("reward_available|") ->
                NotificationsDedupPreferences.addNotifiedRewardAvailableKeys(setOf(dedupKey))
            else -> NotificationsDedupPreferences.addNotifiedPaymentReminderKeys(setOf(dedupKey))
        }
    }

    fun filterUndelivered(notifications: List<AppNotification>): List<AppNotification> =
        notifications.filter { !isDelivered(it.dedupKey) }
}
