package it.ioon.bancamovilboro.configuration.model

import org.jetbrains.compose.resources.DrawableResource

data class AppInfo(
    val version: String,
    val lastUpdate: String,
    val buildNumber: String
)

data class SettingItem(
    val id: String,
    val title: String,
    val icon: DrawableResource,
    val subtitle: String? = null,
    val hasSwitch: Boolean = false,
    val initialSwitchState: Boolean = false
)
