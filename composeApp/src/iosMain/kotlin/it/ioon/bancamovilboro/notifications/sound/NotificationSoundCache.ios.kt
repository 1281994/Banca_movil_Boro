@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package it.ioon.bancamovilboro.notifications.sound

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.Foundation.NSFileManager
import platform.Foundation.NSLibraryDirectory
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.UserNotifications.UNNotificationSound
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fwrite

actual object NotificationSoundCache {
    actual fun ensureCached(bytes: ByteArray): Boolean {
        if (bytes.isEmpty()) return false
        val path = cachedSoundPath() ?: return false
        ensureSoundsDirectory()
        return writeBytesToFile(bytes, path)
    }

    fun notificationSound(): UNNotificationSound? {
        val path = cachedSoundPath() ?: return null
        if (!NSFileManager.defaultManager.fileExistsAtPath(path)) return null
        return UNNotificationSound.soundNamed(NotificationSoundAsset.FILE_NAME)
    }

    fun cachedSoundPath(): String? {
        val libraryPaths =
            NSSearchPathForDirectoriesInDomains(
                NSLibraryDirectory,
                NSUserDomainMask,
                true,
            ) as? List<*> ?: return null
        val libraryPath = libraryPaths.firstOrNull() as? String ?: return null
        return "$libraryPath/Sounds/${NotificationSoundAsset.FILE_NAME}"
    }

    private fun ensureSoundsDirectory() {
        val path = cachedSoundPath() ?: return
        val directory = path.substringBeforeLast('/')
        val manager = NSFileManager.defaultManager
        if (!manager.fileExistsAtPath(directory)) {
            manager.createDirectoryAtPath(
                path = directory,
                withIntermediateDirectories = true,
                attributes = null,
                error = null,
            )
        }
    }
}

private fun writeBytesToFile(bytes: ByteArray, path: String): Boolean {
    val file = fopen(path, "wb") ?: return false
    val written =
        bytes.usePinned { pinned ->
            fwrite(
                pinned.addressOf(0),
                1.convert(),
                bytes.size.convert(),
                file,
            )
        }
    fclose(file)
    return written.toInt() == bytes.size
}
