package it.ioon.bancamovilboro.notifications.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import platform.Foundation.NSUserDefaults

private const val KEY_REMINDERS = "notified_payment_reminders_json"
private const val KEY_PAYMENTS = "notified_payment_success_json"
private const val KEY_POINTS = "notified_points_earned_json"
private const val KEY_REWARDS = "notified_reward_available_json"

private val json = Json { ignoreUnknownKeys = true }

private fun decodeSet(raw: String?): Set<String> =
    runCatching {
        if (raw.isNullOrBlank()) emptyList<String>().toSet()
        else json.decodeFromString<List<String>>(raw).toSet()
    }.getOrDefault(emptySet())

private fun encodeSet(keys: Set<String>): String =
    json.encodeToString(keys.toList())

actual object NotificationsDedupPreferences {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults()

    actual fun getNotifiedPaymentReminderKeys(): Set<String> =
        decodeSet(defaults.stringForKey(KEY_REMINDERS))

    actual fun addNotifiedPaymentReminderKeys(keys: Set<String>) {
        val current = getNotifiedPaymentReminderKeys()
        val merged = current + keys
        defaults.setObject(encodeSet(merged), forKey = KEY_REMINDERS)
    }

    actual fun getNotifiedPaymentSuccessKeys(): Set<String> =
        decodeSet(defaults.stringForKey(KEY_PAYMENTS))

    actual fun addNotifiedPaymentSuccessKeys(keys: Set<String>) {
        val current = getNotifiedPaymentSuccessKeys()
        val merged = current + keys
        defaults.setObject(encodeSet(merged), forKey = KEY_PAYMENTS)
    }

    actual fun getNotifiedPointsEarnedKeys(): Set<String> =
        decodeSet(defaults.stringForKey(KEY_POINTS))

    actual fun addNotifiedPointsEarnedKeys(keys: Set<String>) {
        val current = getNotifiedPointsEarnedKeys()
        val merged = current + keys
        defaults.setObject(encodeSet(merged), forKey = KEY_POINTS)
    }

    actual fun getNotifiedRewardAvailableKeys(): Set<String> =
        decodeSet(defaults.stringForKey(KEY_REWARDS))

    actual fun addNotifiedRewardAvailableKeys(keys: Set<String>) {
        val current = getNotifiedRewardAvailableKeys()
        val merged = current + keys
        defaults.setObject(encodeSet(merged), forKey = KEY_REWARDS)
    }
}

