package it.ioon.bancamovilboro.notifications.sound

import android.content.Context
import android.net.Uri
import java.io.File

actual object NotificationSoundCache {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    actual fun ensureCached(bytes: ByteArray): Boolean {
        val file = soundFile() ?: return false
        return runCatching {
            if (!file.exists() || file.length() != bytes.size.toLong()) {
                file.outputStream().use { it.write(bytes) }
            }
            true
        }.getOrDefault(false)
    }

    fun soundFile(): File? =
        appContext?.let { File(it.cacheDir, NotificationSoundAsset.FILE_NAME) }

    fun soundUri(): Uri? =
        soundFile()
            ?.takeIf { it.exists() && it.length() > 0L }
            ?.let { Uri.fromFile(it) }
}
