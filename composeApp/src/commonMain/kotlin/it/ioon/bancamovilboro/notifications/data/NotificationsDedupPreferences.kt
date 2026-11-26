package it.ioon.bancamovilboro.notifications.data

/**
 * Deduplicación persistente para que las notificaciones (pago / puntos / recordatorios)
 * no se disparen repetidas al abrir la pantalla.
 */
expect object NotificationsDedupPreferences {
    fun getNotifiedPaymentReminderKeys(): Set<String>
    fun addNotifiedPaymentReminderKeys(keys: Set<String>)

    fun getNotifiedPaymentSuccessKeys(): Set<String>
    fun addNotifiedPaymentSuccessKeys(keys: Set<String>)

    fun getNotifiedPointsEarnedKeys(): Set<String>
    fun addNotifiedPointsEarnedKeys(keys: Set<String>)

    fun getNotifiedRewardAvailableKeys(): Set<String>
    fun addNotifiedRewardAvailableKeys(keys: Set<String>)
}

