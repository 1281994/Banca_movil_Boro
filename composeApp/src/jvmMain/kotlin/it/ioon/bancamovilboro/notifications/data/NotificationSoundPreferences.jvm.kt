package it.ioon.bancamovilboro.notifications.data

actual object NotificationSoundPreferences {
    private var soundPlayedKeys: Set<String> = emptySet()

    actual fun getSoundPlayedKeys(): Set<String> = soundPlayedKeys

    actual fun markSoundPlayed(keys: Set<String>) {
        soundPlayedKeys = soundPlayedKeys + keys
    }

    actual fun clearForActiveUser() {
        soundPlayedKeys = emptySet()
    }
}
