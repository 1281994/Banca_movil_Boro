package it.ioon.bancamovilboro.notifications.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

private const val PREFS_NAME = "boro_notifications_dedup_prefs"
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
    private var prefs: SharedPreferences? = null

    /** Necesario en Android (SharedPreferences). */
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    actual fun getNotifiedPaymentReminderKeys(): Set<String> =
        decodeSet(prefs?.getString(KEY_REMINDERS, null))

    actual fun addNotifiedPaymentReminderKeys(keys: Set<String>) {
        val current = getNotifiedPaymentReminderKeys()
        val merged = current + keys
        prefs?.edit()?.putString(KEY_REMINDERS, encodeSet(merged))?.apply()
    }

    actual fun getNotifiedPaymentSuccessKeys(): Set<String> =
        decodeSet(prefs?.getString(KEY_PAYMENTS, null))

    actual fun addNotifiedPaymentSuccessKeys(keys: Set<String>) {
        val current = getNotifiedPaymentSuccessKeys()
        val merged = current + keys
        prefs?.edit()?.putString(KEY_PAYMENTS, encodeSet(merged))?.apply()
    }

    actual fun getNotifiedPointsEarnedKeys(): Set<String> =
        decodeSet(prefs?.getString(KEY_POINTS, null))

    actual fun addNotifiedPointsEarnedKeys(keys: Set<String>) {
        val current = getNotifiedPointsEarnedKeys()
        val merged = current + keys
        prefs?.edit()?.putString(KEY_POINTS, encodeSet(merged))?.apply()
    }

    actual fun getNotifiedRewardAvailableKeys(): Set<String> =
        decodeSet(prefs?.getString(KEY_REWARDS, null))

    actual fun addNotifiedRewardAvailableKeys(keys: Set<String>) {
        val current = getNotifiedRewardAvailableKeys()
        val merged = current + keys
        prefs?.edit()?.putString(KEY_REWARDS, encodeSet(merged))?.apply()
    }
}

