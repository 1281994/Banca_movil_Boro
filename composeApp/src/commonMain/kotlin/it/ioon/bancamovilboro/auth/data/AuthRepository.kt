package it.ioon.bancamovilboro.auth.data

import it.ioon.bancamovilboro.auth.model.LoginResponse

/**
 * Repositorio de autenticación.
 * Actúa como única fuente de verdad para operaciones de login/registro.
 * Orquesta entre el servicio API y cualquier caché/storage local futuro.
 */
class AuthRepository(
    private val apiService: AuthApiService = AuthApiService()
) {

    /**
     * Realiza el proceso de login.
     * @return [Result.success] con [LoginResponse] si el login fue exitoso
     * @return [Result.failure] con la excepción si ocurrió un error
     */
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(username, password)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Valida que el username tenga un formato básico válido
     * antes de proceder al paso de contraseña.
     */
    fun isValidUsername(username: String): Boolean {
        return username.trim().length >= 3
    }
}
