package it.ioon.bancamovilboro.auth

import platform.Foundation.NSUserDefaults

private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"

actual object BiometricPreferences {
    actual fun isEnabled(): Boolean =
        NSUserDefaults.standardUserDefaults.boolForKey(KEY_BIOMETRIC_ENABLED)

    actual fun setEnabled(enabled: Boolean) {
        NSUserDefaults.standardUserDefaults.setBool(enabled, forKey = KEY_BIOMETRIC_ENABLED)
    }
}
