package it.ioon.bancamovilboro.perfil.data

import it.ioon.bancamovilboro.my_loans.ui.formatIsoDateSpanish
import it.ioon.bancamovilboro.perfil.model.PerfilUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PerfilRepository(
    initialFullName: String,
    apellidos: String? = null,
    userId: String = "",
    cedula: String = "",
    direccion: String? = null,
    barrio: String? = null,
    fechaNacimientoIso: String? = null,
    celular: String? = null
) {
    private val birthDisplay =
        fechaNacimientoIso?.takeIf { it.isNotBlank() }?.let { formatIsoDateSpanish(it) } ?: "—"

    private val _perfil =
        MutableStateFlow(
            PerfilUsuario(
                id = userId.ifBlank { "—" },
                fullName = initialFullName,
                apellidos = apellidos?.trim()?.takeIf { it.isNotBlank() } ?: "—",
                cedula = cedula.ifBlank { "—" },
                phone = celular?.trim()?.takeIf { it.isNotBlank() } ?: "—",
                birthDate = birthDisplay,
                address = direccion?.trim()?.takeIf { it.isNotBlank() } ?: "—",
                barrio = barrio?.trim()?.takeIf { it.isNotBlank() } ?: "—",
                occupation = "—",
                memberSince = "—"
            )
        )

    val perfil: StateFlow<PerfilUsuario> = _perfil.asStateFlow()

    fun updatePerfil(nuevoPerfil: PerfilUsuario) {
        _perfil.value = nuevoPerfil
    }
}
