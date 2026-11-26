package it.ioon.bancamovilboro.notifications.data

/**
 * Claves de notificaciones marcadas como leídas/vistas por el usuario.
 * Persisten entre sesiones (por [NotificationUserScope.activeUserId]).
 */
expect object NotificationReadPreferences {
    fun getReadKeys(): Set<String>
    fun markRead(keys: Set<String>)
    fun removeReadKeys(keys: Set<String>)
    fun clearForActiveUser()
}
