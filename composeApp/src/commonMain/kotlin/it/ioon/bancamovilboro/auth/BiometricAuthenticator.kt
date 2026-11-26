package it.ioon.bancamovilboro.auth

/**
 * Abstracción multiplataforma para autenticación biométrica.
 */
expect object BiometricAuthenticator {
    fun isAvailable(): Boolean

    suspend fun authenticate(reason: String): Boolean
}
