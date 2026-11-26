package it.ioon.bancamovilboro.notifications.sound

/**
 * JVM/desktop: no-op.
 */
actual object NotificationSoundPlayer {
    actual fun init() = Unit
    actual fun playMp3(bytes: ByteArray) = Unit
}

