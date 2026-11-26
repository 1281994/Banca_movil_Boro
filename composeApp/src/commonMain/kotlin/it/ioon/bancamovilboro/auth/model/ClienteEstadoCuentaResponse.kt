package it.ioon.bancamovilboro.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class ClienteEstadoCuentaResponse(
    val codcliente: Int,
    val cedula: String,
    val nombre_cliente: String? = null,
    val nombres: String? = null,
    val apellidos: String? = null,
    /** ISO `yyyy-MM-dd` */
    val fecha_nacimiento: String? = null,
    val celular: String? = null,
    val direccion: String? = null,
    val barrio: String? = null,
    val telefono: String? = null,
    val saldo_total_cliente: Double? = null,
    val resumen: ResumenClienteDto? = null,
    val estados_cuenta: List<EstadoCuentaItemDto> = emptyList()
)

@Serializable
data class ResumenClienteDto(
    val total_cuentas: Int? = null,
    val cuentas_abiertas: Int? = null,
    val monto_total_desembolsado: Double? = null,
    val saldo_total_desembolsos: Double? = null,
    val saldo_total_cuotas: Double? = null,
    val cuotas_pendientes: Int? = null,
    // El backend puede enviar decimales (ej: 2750.0000)
    val puntos_lealtad: Double? = null
)

@Serializable
data class EstadoCuentaItemDto(
    val iddesembolso: String? = null,
    val programa: String? = null,
    val fecha_desembolso: String? = null,
    val monto_desembolsado: Double? = null,
    val intereses: Double? = null,
    val tasa: Double? = null,
    val plazo: Int? = null,
    val saldo_total: Double? = null,
    val estado: String? = null,
    val estado_cartera: String? = null,
    val condicion: String? = null,
    val situacion_cancela: String? = null,
    val fecha_vence: String? = null,
    val ult_fecha_pago: String? = null,
    val dias_mora: Int? = null,
    val total_cuotas: Int? = null,
    val cuotas_pagadas: Int? = null,
    val cuotas_pendientes: Int? = null,
    val saldo_cuotas: Double? = null,
    val historial_pagos: List<HistorialPagoDto> = emptyList()
)

@Serializable
data class HistorialPagoDto(
    val numcuota: Int? = null,
    val no: Int? = null,
    val desembolso_id: String? = null,
    val fecha_pago: String? = null,
    val pp: Double? = null,
    val interes: Double? = null,
    val cancelada: String? = null,
    val fecha_ult_pago: String? = null
)
