package it.ioon.bancamovilboro.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

actual fun createHttpClientEngine(): HttpClientEngine =
    OkHttp.create {
        config {
            // Dev-only: permite HTTPS con certificados self-signed (evita CertPathValidatorException).
            val (sslSocketFactory, trustManager) = trustAllSslSocketFactory()
            sslSocketFactory(sslSocketFactory, trustManager)
            hostnameVerifier(HostnameVerifier { _, _ -> true })

            // Evita seguir redirects automáticos (http -> https) si tu backend ya responde en HTTP.
            followRedirects(false)
            followSslRedirects(false)
        }
    }

private fun trustAllSslSocketFactory(): Pair<SSLSocketFactory, X509TrustManager> {
    val trustAllCerts =
        arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            }
        )

    val trustManager = trustAllCerts[0] as X509TrustManager
    val sslContext = SSLContext.getInstance("SSL")
    sslContext.init(null, trustAllCerts, SecureRandom())
    return sslContext.socketFactory to trustManager
}

/** Mismo dev tunnel que iOS (ver [DEV_API_TUNNEL_BASE_URL] en commonMain). */
actual fun devApiBaseUrl(): String = DEV_API_TUNNEL_BASE_URL
