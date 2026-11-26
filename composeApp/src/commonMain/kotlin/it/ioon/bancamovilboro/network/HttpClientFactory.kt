package it.ioon.bancamovilboro.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

expect fun createHttpClientEngine(): HttpClientEngine

/**
 * Backend de desarrollo (Visual Studio dev tunnel, puerto 7009).
 * Cambiar aquí cuando renueves el túnel.
 */
const val DEV_API_TUNNEL_BASE_URL = "https://9svl3v1p-7009.use2.devtunnels.ms"

/** Base URL del API (sin barra final). */
expect fun devApiBaseUrl(): String

/**
 * Bases a probar en desarrollo (HTTP y HTTPS).
 * El backend local suele exponer solo HTTPS en el puerto 7009; el login ya probaba ambas.
 */
fun devApiBasesToTry(): List<String> =
    buildList {
        val base = devApiBaseUrl().trim().removeSuffix("/")
        add(base)
        if (base.startsWith("http://")) add(base.replaceFirst("http://", "https://"))
        if (base.startsWith("https://")) add(base.replaceFirst("https://", "http://"))

    }.distinct()

fun createBoroHttpClient(): HttpClient =
    HttpClient(createHttpClientEngine()) {
        install(HttpTimeout) {
            requestTimeoutMillis = 60_000
            connectTimeoutMillis = 30_000
            socketTimeoutMillis = 30_000
        }
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    explicitNulls = false
                }
            )
        }
    }
