package com.example.prog7314_mobile_app_v2

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class Signup : AppCompatActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var firebaseAuth: FirebaseAuth
    private val RC_SIGN_IN = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val firstNameInput = findViewById<TextView>(R.id.edFirstName)
        val surnameInput = findViewById<TextView>(R.id.edSurname)
        val phoneNumberInput = findViewById<TextView>(R.id.edPhoneNumber)
        val emailInput = findViewById<TextView>(R.id.etEmail)
        val passwordInput = findViewById<TextView>(R.id.etPassword)
        val signupButton = findViewById<Button>(R.id.btnSignup)
        val loginButton = findViewById<TextView>(R.id.tvLogin)

        loginButton.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        signupButton.setOnClickListener {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()
            val firstName = firstNameInput.text.toString()
            val surname = surnameInput.text.toString()
            val phoneNumber = phoneNumberInput.text.toString()

            if (!isValidName(firstName)) {
                firstNameInput.error = "Please enter your first name\nYour name cannot contain a number!!!"
                return@setOnClickListener
            }

            if (!isValidName(surname)) {
                surnameInput.error = "Please enter your surname\nYour name cannot contain a number!!!"
                return@setOnClickListener
            }

            if (!isValidPhoneNumber(phoneNumber)) {
                phoneNumberInput.error = "Please enter a valid phone number"
                return@setOnClickListener
            }

            if (!isValidEmail(email)) {
                emailInput.error = "Please enter a valid email address"
                return@setOnClickListener
            }

            if (!isValidPassword(password)) {
                passwordInput.error = "Password must contain 8+ characters, 1 upper, 1 lower, 1 number, and 1 symbol"
                return@setOnClickListener
            }

            startActivity(Intent(this, Home::class.java))
            finish()
        }

        // --- GOOGLE SIGN-IN SETUP ---
        firebaseAuth = FirebaseAuth.getInstance()
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        val googleSignInButton = findViewById<Button>(R.id.btnGoogleSignIn)
        googleSignInButton.setOnClickListener { signInWithGoogle() }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                e.printStackTrace()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    startActivity(Intent(this, Home::class.java))
                    finish()
                } else {
                    // Handle failure
                }
            }
    }

    // --- VALIDATION FUNCTIONS ---
    fun isValidName(name: String): Boolean = name.isNotEmpty() && name.all { it.isLetter() }
    fun isValidEmail(email: String): Boolean = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    fun isValidPassword(password: String): Boolean {
        val regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$"
        return password.matches(regex.toRegex())
    }
    fun isValidPhoneNumber(phoneNumber: String): Boolean {
        val regex = "^\\d{10}$"
        return phoneNumber.matches(regex.toRegex())
    }
}
