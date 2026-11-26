package it.ioon.bancamovilboro.auth

import android.content.Context
import android.content.SharedPreferences

private const val PREFS_NAME = "boro_app_prefs"
private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"

actual object BiometricPreferences {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    actual fun isEnabled(): Boolean = prefs?.getBoolean(KEY_BIOMETRIC_ENABLED, false) ?: false

    actual fun setEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_BIOMETRIC_ENABLED, enabled)?.apply()
    }
}
