package it.ioon.bancamovilboro.notifications.system

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import it.ioon.bancamovilboro.R
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.sound.NotificationSoundCache

private const val CHANNEL_ID = "boro_app_notifications_custom_sound"
private const val CHANNEL_NAME = "Notificaciones Boro"

actual object SystemNotificationPresenter {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        ensureChannel()
    }

    actual fun show(notification: AppNotification) {
        val context = appContext ?: return
        ensureChannel()

        val builder =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(notification.title)
                .setContentText(notification.description)
                .setStyle(NotificationCompat.BigTextStyle().bigText(notification.description))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        NotificationSoundCache.soundUri()?.let { uri ->
            builder.setSound(uri)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notification.id, builder.build())
        }
    }

    private fun ensureChannel() {
        val context = appContext ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.deleteNotificationChannel("boro_app_notifications")

        val existing = manager.getNotificationChannel(CHANNEL_ID)
        val soundUri = NotificationSoundCache.soundUri()
        if (existing != null && (soundUri == null || existing.sound == soundUri)) return

        if (existing != null) {
            manager.deleteNotificationChannel(CHANNEL_ID)
        }

        val channel =
            NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Avisos de pagos, puntos y recompensas"
                enableVibration(true)
                soundUri?.let { uri ->
                    setSound(
                        uri,
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                }
            }
        manager.createNotificationChannel(channel)
    }
}
