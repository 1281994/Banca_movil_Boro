package it.ioon.bancamovilboro.notifications.data

/**
 * Implementación dummy para el target JVM (por ejemplo, linter/tests).
 * En desktop no usamos notificaciones persistentes.
 */
actual object NotificationsDedupPreferences {
    private var reminders: Set<String> = emptySet()
    private var payments: Set<String> = emptySet()
    private var points: Set<String> = emptySet()
    private var rewards: Set<String> = emptySet()

    actual fun getNotifiedPaymentReminderKeys(): Set<String> = reminders
    actual fun addNotifiedPaymentReminderKeys(keys: Set<String>) {
        reminders = reminders + keys
    }

    actual fun getNotifiedPaymentSuccessKeys(): Set<String> = payments
    actual fun addNotifiedPaymentSuccessKeys(keys: Set<String>) {
        payments = payments + keys
    }

    actual fun getNotifiedPointsEarnedKeys(): Set<String> = points
    actual fun addNotifiedPointsEarnedKeys(keys: Set<String>) {
        points = points + keys
    }

    actual fun getNotifiedRewardAvailableKeys(): Set<String> = rewards
    actual fun addNotifiedRewardAvailableKeys(keys: Set<String>) {
        rewards = rewards + keys
    }
}

