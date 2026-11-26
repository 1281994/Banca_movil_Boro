package it.ioon.bancamovilboro

// Interfaz de plataforma para KMP (expect/actual pattern)
interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
