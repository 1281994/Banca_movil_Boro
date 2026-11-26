package it.ioon.bancamovilboro.notifications

import it.ioon.bancamovilboro.notifications.sound.NotificationSoundPlayer
import it.ioon.bancamovilboro.notifications.system.ensureIosNotificationPermission

actual fun ensurePlatformNotificationSetup() {
    NotificationSoundPlayer.init()
    ensureIosNotificationPermission()
}
