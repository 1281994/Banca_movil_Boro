package it.ioon.bancamovilboro.theme

import platform.Foundation.NSUserDefaults

private const val KEY_DARK_MODE = "dark_mode"
private const val KEY_FOLLOW_SYSTEM = "follow_system_theme"

actual object DarkModePreferences {
    actual fun isFollowSystemEnabled(): Boolean =
        NSUserDefaults.standardUserDefaults.objectForKey(KEY_FOLLOW_SYSTEM)?.let {
            NSUserDefaults.standardUserDefaults.boolForKey(KEY_FOLLOW_SYSTEM)
        } ?: true

    actual fun setFollowSystemEnabled(enabled: Boolean) {
        NSUserDefaults.standardUserDefaults.setBool(enabled, forKey = KEY_FOLLOW_SYSTEM)
    }

    actual fun isDarkModeEnabled(): Boolean =
        NSUserDefaults.standardUserDefaults.boolForKey(KEY_DARK_MODE)

    actual fun setDarkModeEnabled(enabled: Boolean) {
        NSUserDefaults.standardUserDefaults.setBool(enabled, forKey = KEY_DARK_MODE)
    }
}
