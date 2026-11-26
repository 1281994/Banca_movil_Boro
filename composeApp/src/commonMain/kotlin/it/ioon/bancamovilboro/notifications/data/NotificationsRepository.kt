package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.auth.UserSessionCache
import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.notifications.model.AppNotification

object NotificationsRepository {

    /**
     * Sincroniza candidatos nuevos con la bandeja persistente y aplica estado leído.
     */
    fun syncAndGetNotifications(
        estadosCuenta: List<EstadoCuentaItemDto> = UserSessionCache.estadosCuenta,
    ): List<AppNotification> {
        val readKeys = NotificationReadPreferences.getReadKeys()
        val existing = NotificationInboxPreferences.loadInbox().associateBy { it.dedupKey }.toMutableMap()

        val fresh = buildFreshCandidates(estadosCuenta).associateBy { it.dedupKey }

        fresh.forEach { (key, notification) ->
            if (key !in existing) {
                existing[key] = notification
            }
        }

        val merged =
            existing.values
                .map { n ->
                    val isRead = n.dedupKey in readKeys || n.isRead
                    n.copy(isRead = isRead)
                }
                .sortedWith(compareBy<AppNotification> { it.isRead }.thenByDescending { it.id })

        NotificationInboxPreferences.saveInbox(merged)
        return merged
    }

    fun markAsRead(dedupKey: String) {
        NotificationReadPreferences.markRead(setOf(dedupKey))
        val updated =
            NotificationInboxPreferences.loadInbox().map { n ->
                if (n.dedupKey == dedupKey) n.copy(isRead = true) else n
            }
        NotificationInboxPreferences.saveInbox(updated)
    }

    fun markAllAsRead() {
        val inbox = NotificationInboxPreferences.loadInbox()
        if (inbox.isEmpty()) return
        NotificationReadPreferences.markRead(inbox.map { it.dedupKey }.toSet())
        NotificationInboxPreferences.saveInbox(inbox.map { it.copy(isRead = true) })
    }

    /**
     * Elimina de la bandeja las notificaciones ya marcadas como leídas/vistas.
     */
    fun clearReadNotifications(): List<AppNotification> {
        val inbox = NotificationInboxPreferences.loadInbox()
        val readToRemove = inbox.filter { it.isRead }.map { it.dedupKey }.toSet()
        if (readToRemove.isEmpty()) return inbox

        val remaining = inbox.filter { !it.isRead }
        NotificationReadPreferences.removeReadKeys(readToRemove)
        NotificationInboxPreferences.saveInbox(remaining)
        return remaining
    }

    fun onLogout() {
        NotificationUserScope.clearActiveUser()
    }

    private fun buildFreshCandidates(estadosCuenta: List<EstadoCuentaItemDto>): List<AppNotification> {
        val reminders = PaymentReminderNotificationBuilder.build(estadosCuenta)
        val paymentsSuccess = PaymentSuccessNotificationBuilder.build(estadosCuenta)
        val pointsEarned = PointsEarnedNotificationBuilder.build(estadosCuenta)
        val rewardAvailable = RewardAvailableNotificationBuilder.build()

        return (reminders + paymentsSuccess + pointsEarned + rewardAvailable)
            .distinctBy { it.dedupKey }
    }
}
