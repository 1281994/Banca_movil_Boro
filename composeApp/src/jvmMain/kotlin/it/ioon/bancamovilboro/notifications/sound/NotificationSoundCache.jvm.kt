package it.ioon.bancamovilboro.notifications.sound

actual object NotificationSoundCache {
    actual fun ensureCached(bytes: ByteArray): Boolean = bytes.isNotEmpty()
}
