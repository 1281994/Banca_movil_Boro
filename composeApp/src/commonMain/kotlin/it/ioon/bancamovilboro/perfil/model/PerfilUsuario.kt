package it.ioon.bancamovilboro.perfil.model

data class PerfilUsuario(
    val id: String,
    val fullName: String,
    val apellidos: String,
    val cedula: String,
    val phone: String,
    val birthDate: String,
    val address: String,
    val barrio: String,
    val occupation: String,
    val memberSince: String,
    val photoUrl: String? = null
)
