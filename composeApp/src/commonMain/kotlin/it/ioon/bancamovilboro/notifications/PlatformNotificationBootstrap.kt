package it.ioon.bancamovilboro.notifications

/**
 * Inicialización de notificaciones del sistema (permisos, canal, etc.) por plataforma.
 * Debe llamarse después del primer frame, no en [MainViewController].
 */
expect fun ensurePlatformNotificationSetup()
