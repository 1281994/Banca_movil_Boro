package it.ioon.bancamovilboro.auth.data

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import it.ioon.bancamovilboro.auth.model.ClienteEstadoCuentaResponse
import it.ioon.bancamovilboro.auth.model.LoginResponse
import it.ioon.bancamovilboro.network.createBoroHttpClient
import it.ioon.bancamovilboro.network.devApiBasesToTry

/**
 * Servicio de API para autenticación.
 */
class AuthApiService {

    /**
     * Login contra el endpoint:
     * `GET /api/clientes/estados-cuenta/cliente?codcliente=...&cedula=...`
     *
     * Reglas:
     * - `username` = cédula
     * - `password` = código de cliente (numérico)
     */
    suspend fun login(username: String, password: String): LoginResponse {
        val cedula = username.trim()
        val codcliente =
            password.trim().toIntOrNull()
                ?: throw Exception("La contraseña debe ser un código numérico de cliente")

        val client = createBoroHttpClient()
        try {
            val basesToTry = devApiBasesToTry()

            var lastError: Throwable? = null
            var response: HttpResponse? = null

            for (base in basesToTry) {
                try {
                    val r =
                        client.get("$base/api/clientes/estados-cuenta/cliente") {
                            url {
                                parameters.append("codcliente", codcliente.toString())
                                parameters.append("cedula", cedula)
                            }
                        }
                    // Si el backend redirige (p.ej. http -> https), seguimos probando con la otra base.
                    if (r.status.value in 300..399) {
                        val location = r.headers["Location"].orEmpty()
                        lastError = Exception("Redirect ${r.status.value} -> $location")
                        continue
                    }
                    response = r
                    lastError = null
                    break
                } catch (t: Throwable) {
                    lastError = t
                }
            }

            if (lastError != null) {
                throw Exception(
                    "No se pudo conectar al servidor (${basesToTry.joinToString(" | ")}). " +
                        "Detalle: ${lastError.message ?: lastError::class.simpleName}"
                )
            }

            val r = response ?: throw Exception("No se recibió respuesta del servidor")
            if (!r.status.isSuccess()) {
                // Backend puede devolver 401/404/etc. En login queremos mensaje claro.
                throw Exception("Usuario o contraseña incorrectos")
            }

            val body: ClienteEstadoCuentaResponse = r.body()
            val nombres = body.nombres?.trim().orEmpty()
            val fullName = if (nombres.isNotBlank()) nombres else (body.nombre_cliente ?: cedula)
            val loyaltyPoints = (body.resumen?.puntos_lealtad ?: 0.0).toInt()

            val apellidos = body.apellidos?.trim().orEmpty()

            return LoginResponse(
                token = "api_session",
                userId = body.codcliente.toString(),
                fullName = fullName,
                apellidos = apellidos,
                loyaltyPoints = loyaltyPoints,
                estadosCuenta = body.estados_cuenta,
                direccion = body.direccion?.trim()?.takeIf { it.isNotBlank() },
                barrio = body.barrio?.trim()?.takeIf { it.isNotBlank() },
                fechaNacimiento = body.fecha_nacimiento?.trim()?.takeIf { it.isNotBlank() },
                celular =
                    body.celular?.trim()?.takeIf { it.isNotBlank() }
                        ?: body.telefono?.trim()?.takeIf { it.isNotBlank() },
                cedula = body.cedula.trim()
            )
        } catch (e: Exception) {
            // Mensaje consistente para el flujo de login
            if (e.message?.contains("incorrectos", ignoreCase = true) == true) throw e
            throw Exception(e.message ?: "No se pudo iniciar sesión")
        } finally {
            client.close()
        }
    }
}
