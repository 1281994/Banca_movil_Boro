package it.ioon.bancamovilboro.notifications

import bancamovilboro.composeapp.generated.resources.Res
import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.notifications.data.NotificationSoundPreferences
import it.ioon.bancamovilboro.notifications.data.NotificationSystemDelivery
import it.ioon.bancamovilboro.notifications.data.NotificationsRepository
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.sound.NotificationSoundAsset
import it.ioon.bancamovilboro.notifications.sound.NotificationSoundCache
import it.ioon.bancamovilboro.notifications.sound.NotificationSoundPlayer
import it.ioon.bancamovilboro.notifications.system.SystemNotificationPresenter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object NotificationDeliveryCoordinator {
    suspend fun syncDeliverAndNotify(
        estadosCuenta: List<EstadoCuentaItemDto>,
    ): List<AppNotification> {
        val soundBytes = loadNotificationSoundBytes()
        val inbox = NotificationsRepository.syncAndGetNotifications(estadosCuenta)
        val undelivered = NotificationSystemDelivery.filterUndelivered(inbox)

        undelivered.forEach { notification ->
            SystemNotificationPresenter.show(notification)
            NotificationSystemDelivery.markDelivered(notification.dedupKey)
        }

        val soundPlayedKeys = NotificationSoundPreferences.getSoundPlayedKeys()
        val unreadNeedingSound =
            inbox.filter { !it.isRead && it.dedupKey !in soundPlayedKeys }
        val keysToPlaySound =
            undelivered.map { it.dedupKey }.toSet() +
                unreadNeedingSound.map { it.dedupKey }.toSet()

        if (keysToPlaySound.isNotEmpty() && soundBytes != null) {
            NotificationSoundPlayer.playMp3(soundBytes)
            NotificationSoundPreferences.markSoundPlayed(keysToPlaySound)
        }

        return inbox
    }

    private suspend fun loadNotificationSoundBytes(): ByteArray? =
        runCatching {
            val bytes =
                withContext(Dispatchers.Default) {
                    Res.readBytes(NotificationSoundAsset.COMPOSE_RESOURCE_PATH)
                }
            if (NotificationSoundCache.ensureCached(bytes)) bytes else null
        }.getOrNull()
}
