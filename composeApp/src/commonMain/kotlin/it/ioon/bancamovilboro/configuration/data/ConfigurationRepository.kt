package it.ioon.bancamovilboro.configuration.data

import bancamovilboro.composeapp.generated.resources.*
import bancamovilboro.composeapp.generated.resources.Res
import it.ioon.bancamovilboro.configuration.model.*

object ConfigurationRepository {
    
    val appInfo = AppInfo(
        version = "1.0.0",
        lastUpdate = "27 Mar 2026",
        buildNumber = "2026.03.17"
    )

    val preferenceOptions = listOf(
        SettingItem(
            id = "notifications",
            title = "Notificaciones",
            icon = Res.drawable.notificaciones,
            hasSwitch = true,
            initialSwitchState = true
        ),
        SettingItem(
            id = "dark_mode",
            title = "Modo Oscuro",
            icon = Res.drawable.modo_oscuro,
            hasSwitch = true,
            initialSwitchState = false
        )
    )

    val securityOptions = listOf(
        SettingItem(
            id = "change_password",
            title = "Cambiar Contraseña",
            icon = Res.drawable.cambiar_contrasena
        ),
        SettingItem(
            id = "biometric",
            title = "Autenticación Biométrica",
            icon = Res.drawable.autenticacion,
            hasSwitch = true,
            initialSwitchState = false
        ),
        SettingItem(
            id = "two_step",
            title = "Verificación en Dos Pasos",
            subtitle = "Activada",
            icon = Res.drawable.verificacion
        ),
        SettingItem(
            id = "privacy",
            title = "Privacidad",
            icon = Res.drawable.privacidad
        )
    )

    val footerOptions = listOf(
        SettingItem(id = "terms", title = "Términos y Condiciones", icon = Res.drawable.adelante),
        SettingItem(id = "policy", title = "Política de Privacidad", icon = Res.drawable.adelante),
        SettingItem(id = "licenses", title = "Licencias", icon = Res.drawable.adelante)
    )
}
