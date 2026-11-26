package it.ioon.bancamovilboro.notifications.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer

actual object NotificationSoundPlayer {
    fun init(context: Context) {
        NotificationSoundCache.init(context)
    }

    actual fun init() = Unit

    actual fun playMp3(bytes: ByteArray) {
        if (!NotificationSoundCache.ensureCached(bytes)) return
        val file = NotificationSoundCache.soundFile() ?: return

        runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener { mp -> mp.release() }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    true
                }
                prepare()
                start()
            }
        }
    }
}
