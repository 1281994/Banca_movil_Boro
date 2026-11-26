package it.ioon.bancamovilboro.notifications.sound

/**
 * Reproductor de sonido para notificaciones.
 *
 * En Android requiere inicialización con Context (ver MainActivity).
 * En otros targets puede ser no-op.
 */
expect object NotificationSoundPlayer {
    fun init()
    fun playMp3(bytes: ByteArray)
}

