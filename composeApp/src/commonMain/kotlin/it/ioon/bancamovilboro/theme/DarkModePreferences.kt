package it.ioon.bancamovilboro.theme

/** Lectura/escritura persistente del modo oscuro (SharedPreferences en Android, NSUserDefaults en iOS). */
expect object DarkModePreferences {
    fun isFollowSystemEnabled(): Boolean

    fun setFollowSystemEnabled(enabled: Boolean)

    fun isDarkModeEnabled(): Boolean

    fun setDarkModeEnabled(enabled: Boolean)
}
