package it.ioon.bancamovilboro.notifications.data

/**
 * Claves de notificaciones para las que ya se reprodujo el sonido de alerta in-app.
 */
expect object NotificationSoundPreferences {
    fun getSoundPlayedKeys(): Set<String>
    fun markSoundPlayed(keys: Set<String>)
    fun clearForActiveUser()
}
