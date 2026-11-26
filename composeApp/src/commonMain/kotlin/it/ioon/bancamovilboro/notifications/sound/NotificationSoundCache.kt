package it.ioon.bancamovilboro.notifications.sound

/**
 * Copia el mp3 de composeResources al almacenamiento local para reproducirlo
 * in-app y en notificaciones del sistema operativo.
 */
expect object NotificationSoundCache {
    fun ensureCached(bytes: ByteArray): Boolean
}
