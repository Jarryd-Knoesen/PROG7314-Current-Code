package com.example.prog7314_mobile_app_v2.helper

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class BiometricHelper(
    private val context: Context,
    private val onResult: (Boolean) -> Unit
) {

    private val executor = ContextCompat.getMainExecutor(context)

    private val biometricPrompt = BiometricPrompt(
        context as androidx.fragment.app.FragmentActivity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onResult(true)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onResult(false)
            }

            override fun onAuthenticationFailed() {
                onResult(false)
            }
        }
    )

    private val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Biometric Login")
        .setSubtitle("Use fingerprint or face to sign in")
        .setNegativeButtonText("Cancel")
        .build()

    fun isBiometricAvailable(): Boolean {
        val result = BiometricManager.from(context)
            .canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
                        or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )

        return result == BiometricManager.BIOMETRIC_SUCCESS
    }


    fun authenticate() {
        biometricPrompt.authenticate(promptInfo)
    }
}
