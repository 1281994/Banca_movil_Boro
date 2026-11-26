package it.ioon.bancamovilboro.notifications.data

/**
 * Usuario activo para persistir bandeja y estado leído por cuenta.
 */
object NotificationUserScope {
    var activeUserId: String = ""
        private set

    fun setActiveUser(userId: String) {
        activeUserId = userId.trim()
    }

    fun clearActiveUser() {
        activeUserId = ""
    }
}
