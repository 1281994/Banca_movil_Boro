package it.ioon.bancamovilboro.notifications.sound

import android.content.Context

/**
 * Inicializador Android-only para el sonido de notificaciones.
 * (No forma parte del expect/actual para evitar exponer Context en commonMain.)
 */
object NotificationSoundPlayerAndroidInit {
    fun init(context: Context) {
        NotificationSoundPlayer.init(context)
    }
}

