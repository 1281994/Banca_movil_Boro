package it.ioon.bancamovilboro.auth

import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.auth.model.LoginResponse
import it.ioon.bancamovilboro.notifications.data.NotificationUserScope

/**
 * Copia en memoria de los datos de sesión tras el login. Se mantiene al enviar la app
 * a segundo plano; se limpia solo con [clear] (p. ej. cerrar sesión).
 */
object UserSessionCache {
    private var _estadosCuenta: List<EstadoCuentaItemDto> = emptyList()
    private var _loyaltyPoints: Int = 0
    private var _direccion: String? = null
    private var _barrio: String? = null
    private var _fechaNacimiento: String? = null
    private var _userId: String = ""
    private var _fullName: String = ""
    private var _apellidos: String = ""
    private var _cedula: String = ""
    private var _celular: String? = null

    val estadosCuenta: List<EstadoCuentaItemDto> get() = _estadosCuenta
    val loyaltyPoints: Int get() = _loyaltyPoints
    val userId: String get() = _userId
    val fullName: String get() = _fullName
    val apellidos: String get() = _apellidos
    val cedula: String get() = _cedula
    val celular: String? get() = _celular
    val direccion: String? get() = _direccion
    val barrio: String? get() = _barrio
    val fechaNacimiento: String? get() = _fechaNacimiento

    fun syncFromLogin(response: LoginResponse) {
        NotificationUserScope.setActiveUser(response.userId)
        _estadosCuenta = response.estadosCuenta
        _userId = response.userId
        _loyaltyPoints = response.loyaltyPoints
        _direccion = response.direccion
        _barrio = response.barrio
        _fechaNacimiento = response.fechaNacimiento
        _fullName = response.fullName
        _apellidos = response.apellidos
        _cedula = response.cedula
        _celular = response.celular
    }

    fun clear() {
        NotificationUserScope.clearActiveUser()
        _estadosCuenta = emptyList()
        _userId = ""
        _loyaltyPoints = 0
        _direccion = null
        _barrio = null
        _fechaNacimiento = null
        _fullName = ""
        _apellidos = ""
        _cedula = ""
        _celular = null
    }
}
