package com.example.prog7314_mobile_app_v2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.prog7314_mobile_app_v2.helper.BiometricHelper

class MainActivity : AppCompatActivity() {

    private lateinit var biometricHelper: BiometricHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val emailInput = findViewById<EditText>(R.id.etEmail)
        val passwordInput = findViewById<EditText>(R.id.etPassword)

        val loginButton = findViewById<Button>(R.id.btnLogin)
        val signupButton = findViewById<TextView>(R.id.tvSignup)
        val biometricButton = findViewById<Button>(R.id.btnBiometric)

        biometricHelper = BiometricHelper(this) { success ->
            if (success) {
                startActivity(Intent(this, Home::class.java))
                finish()
            } else {
                Toast.makeText(this, "Biometric Authentication Failed", Toast.LENGTH_SHORT).show()
            }
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()

            if (!isUserValid(password, email)) {
                emailInput.error = "Email or Password is invalid"
                return@setOnClickListener
            }

            startActivity(Intent(this, Home::class.java))
            finish()
        }

        signupButton.setOnClickListener {
            startActivity(Intent(this, Signup::class.java))
            finish()
        }

        biometricButton.setOnClickListener {
            if (biometricHelper.isBiometricAvailable()) {
                biometricHelper.authenticate()
            } else {
                Toast.makeText(this, "Biometric not available on this device", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun isUserValid(password: String, email: String): Boolean {
        return true
    }
}
