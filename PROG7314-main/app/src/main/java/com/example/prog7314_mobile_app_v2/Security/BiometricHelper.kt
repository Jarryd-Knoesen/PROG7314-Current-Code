package com.example.prog7314_mobile_app_v2.security

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class BiometricHelper(private val context: Context) {

    fun isBiometricAvailable(): Boolean {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticate(callback: (Boolean) -> Unit) {
        val executor = ContextCompat.getMainExecutor(context)

        val prompt = BiometricPrompt(
            context as androidx.fragment.app.FragmentActivity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    callback(true)
                }

                override fun onAuthenticationFailed() {
                    callback(false)
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Login with Fingerprint")
            .setDescription("Authenticate to continue")
            .setNegativeButtonText("Cancel")
            .build()

        prompt.authenticate(info)
    }
}
