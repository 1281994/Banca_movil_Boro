package it.ioon.bancamovilboro.theme

import android.content.Context
import android.content.SharedPreferences

private const val PREFS_NAME = "boro_app_prefs"
private const val KEY_DARK_MODE = "dark_mode"
private const val KEY_FOLLOW_SYSTEM = "follow_system_theme"

actual object DarkModePreferences {
    private var prefs: SharedPreferences? = null

    /** Llamar desde [it.ioon.bancamovilboro.MainActivity] antes de componer la UI. */
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    actual fun isFollowSystemEnabled(): Boolean =
        prefs?.getBoolean(KEY_FOLLOW_SYSTEM, true) ?: true

    actual fun setFollowSystemEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_FOLLOW_SYSTEM, enabled)?.apply()
    }

    actual fun isDarkModeEnabled(): Boolean = prefs?.getBoolean(KEY_DARK_MODE, false) ?: false

    actual fun setDarkModeEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_DARK_MODE, enabled)?.apply()
    }
}
