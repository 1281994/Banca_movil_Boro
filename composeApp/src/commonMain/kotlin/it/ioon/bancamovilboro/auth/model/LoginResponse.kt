package it.ioon.bancamovilboro.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String,
    val userId: String,
    val fullName: String,
    /** Desde `apellidos` en la respuesta del cliente. */
    val apellidos: String = "",
    val loyaltyPoints: Int = 0,
    val estadosCuenta: List<EstadoCuentaItemDto> = emptyList(),
    val direccion: String? = null,
    val barrio: String? = null,
    /** ISO `yyyy-MM-dd` desde `fecha_nacimiento`. */
    val fechaNacimiento: String? = null,
    val celular: String? = null,
    val cedula: String = ""
)
