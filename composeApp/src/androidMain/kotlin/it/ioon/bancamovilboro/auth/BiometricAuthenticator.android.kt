package it.ioon.bancamovilboro.auth

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.lang.ref.WeakReference
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

actual object BiometricAuthenticator {
    private var activityRef: WeakReference<FragmentActivity>? = null

    private val authenticators: Int =
        BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL

    fun init(activity: FragmentActivity) {
        activityRef = WeakReference(activity)
    }

    actual fun isAvailable(): Boolean {
        val activity = activityRef?.get() ?: return false
        val biometricManager = BiometricManager.from(activity)
        return biometricManager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    actual suspend fun authenticate(reason: String): Boolean =
        suspendCancellableCoroutine { continuation ->
            val activity = activityRef?.get()
            if (activity == null) {
                continuation.resume(false)
                return@suspendCancellableCoroutine
            }

            val executor = ContextCompat.getMainExecutor(activity)
            val prompt =
                BiometricPrompt(
                    activity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(
                            result: BiometricPrompt.AuthenticationResult
                        ) {
                            if (continuation.isActive) continuation.resume(true)
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            if (continuation.isActive) continuation.resume(false)
                        }

                        override fun onAuthenticationFailed() {
                            // El sistema mantiene el prompt; esperamos éxito o cancelación/error.
                        }
                    }
                )

            val promptInfo =
                BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Verificación de identidad")
                    .setSubtitle(reason)
                    .setAllowedAuthenticators(authenticators)
                    .build()

            continuation.invokeOnCancellation { prompt.cancelAuthentication() }
            prompt.authenticate(promptInfo)
        }
}
