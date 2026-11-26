@file:OptIn(ExperimentalForeignApi::class)

package it.ioon.bancamovilboro.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.engine.darwin.ChallengeHandler
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURLAuthenticationMethodServerTrust
import platform.Foundation.NSURLCredential
import platform.Foundation.NSURLSessionAuthChallengePerformDefaultHandling
import platform.Foundation.NSURLSessionAuthChallengeUseCredential
import platform.Foundation.credentialForTrust
import platform.Foundation.serverTrust

/**
 * Dev-only: acepta certificados del servidor (equivalente al trust-all de OkHttp en Android).
 */
private val devTrustAllChallengeHandler: ChallengeHandler = { _, _, challenge, completionHandler ->
    val trust = challenge.protectionSpace.serverTrust
    if (
        challenge.protectionSpace.authenticationMethod == NSURLAuthenticationMethodServerTrust &&
        trust != null
    ) {
        completionHandler(
            NSURLSessionAuthChallengeUseCredential,
            NSURLCredential.credentialForTrust(trust),
        )
    } else {
        completionHandler(NSURLSessionAuthChallengePerformDefaultHandling, null)
    }
}

actual fun createHttpClientEngine(): HttpClientEngine =
    Darwin.create {
        handleChallenge(devTrustAllChallengeHandler)
    }

/** Mismo dev tunnel que Android (ver [DEV_API_TUNNEL_BASE_URL] en commonMain). */
actual fun devApiBaseUrl(): String = DEV_API_TUNNEL_BASE_URL
