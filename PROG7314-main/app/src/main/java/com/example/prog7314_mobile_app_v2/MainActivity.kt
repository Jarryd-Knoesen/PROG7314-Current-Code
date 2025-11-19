package com.example.prog7314_mobile_app_v2

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionEntity
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionRepository
import com.example.prog7314_mobile_app_v2.ViewModel.Projects.ProjectViewModel
import com.example.prog7314_mobile_app_v2.ViewModel.Projects.ProjectViewModelFactory
import kotlinx.coroutines.launch
import com.example.prog7314_mobile_app_v2.security.BiometricHelper
import com.example.prog7314_mobile_app_v2.security.SecurePrefs

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private val db = FirebaseFirestore.getInstance()

    private lateinit var projectViewModel: ProjectViewModel
    private lateinit var userPassword: String


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        projectViewModel = ViewModelProvider(
            this,
            ProjectViewModelFactory(application)
        ).get(ProjectViewModel::class.java)


        auth = FirebaseAuth.getInstance()

        val emailField = findViewById<EditText>(R.id.etEmail)
        val passwordField = findViewById<EditText>(R.id.etPassword)
        val loginButton = findViewById<Button>(R.id.btnLogin)
        val signupText = findViewById<TextView>(R.id.tvSignup)
        val googleButton = findViewById<LinearLayout>(R.id.btnGoogleLogin)
        val biometricButton = findViewById<Button>(R.id.btnBiometricLogin)

        val prefs = SecurePrefs.getPrefs(this)
        val biometricHelper = BiometricHelper(this)

        // asking permission to send notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        // ----------------------------
        // BIOMETRIC LOGIN BUTTON
        // ----------------------------
        biometricButton.setOnClickListener {
            if (!biometricHelper.isBiometricAvailable()) {
                Toast.makeText(this, "Biometric authentication not available", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            biometricHelper.authenticate { success ->
                if (success) {
                    val savedEmail = prefs.getString("email", null)
                    val savedPassword = prefs.getString("password", null)

                    if (savedEmail == null || savedPassword == null) {
                        Toast.makeText(this, "No biometric credentials saved", Toast.LENGTH_SHORT).show()
                        return@authenticate
                    }

                    auth.signInWithEmailAndPassword(savedEmail, savedPassword)
                        .addOnSuccessListener {
                            proceedLogin(auth.currentUser!!.uid)
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Biometric login failed", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        }

        // ----------------------------
        // EMAIL/PASSWORD LOGIN
        // ----------------------------
        loginButton.setOnClickListener {
            val email = emailField.text.toString()
            val password = passwordField.text.toString()
            userPassword = password

            if (email.isNotEmpty() && password.isNotEmpty()) {

                // Save for biometric login
                prefs.edit().putString("email", email).apply()
                prefs.edit().putString("password", password).apply()

                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            proceedLogin(auth.currentUser!!.uid)
                        } else {
                            Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

        // SIGNUP
        signupText.setOnClickListener {
            startActivity(Intent(this, Signup::class.java))
        }

        // GOOGLE LOGIN
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleButton.setOnClickListener {
            googleSignInClient.signOut().addOnCompleteListener {
                googleSignInClient.revokeAccess().addOnCompleteListener {
                    launcher.launch(googleSignInClient.signInIntent)
                }
            }
        }
    }

    // GOOGLE RESULT
    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            auth.signInWithCredential(credential)
                .addOnSuccessListener {
                    proceedLogin(auth.currentUser!!.uid)
                }
        } catch (e: ApiException) {
            Toast.makeText(this, "Google login failed", Toast.LENGTH_SHORT).show()
        }
    }

    // ----------------------------------------
    // HANDLE LOGIN SUCCESS - NO CHANGES MADE
    // ----------------------------------------
    private fun proceedLogin(uid: String) {
        setContentView(R.layout.activity_loading) // Shows a loading screen

        val userRef = db.collection("users").document(uid)
        userRef.get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val email = doc.getString("email") ?: ""
                val firstName = doc.getString("firstName") ?: ""
                val surname = doc.getString("surname") ?: ""
                val phone = doc.getString("phone") ?: ""

                val prefs = doc.get("preferences") as? Map<*, *>
                val language = prefs?.get("language") as? String ?: "en"
                val theme = prefs?.get("theme") as? String ?: "light"

                applyUserPreferences(language, theme)

                lifecycleScope.launch {
                    val repo = UserSessionRepository(this@MainActivity)
                    repo.clearSession()
                    repo.saveSession(
                        UserSessionEntity(
                            uid = uid,
                            email = email,
                            firstName = firstName,
                            surname = surname,
                            phone = phone,
                            theme = theme,
                            language = language,
                            password = userPassword
                        )
                    )

                    // Wait for sync to finish
                    Log.d("Projects", "Login - Fetching projects for user")
                    projectViewModel.fetchProjects(uid)
                    Log.d("Projects", "Login - Waiting for sync to finish")

                    // Start Home only AFTER sync
                    startActivity(Intent(this@MainActivity, Home::class.java))
                    finish()
                }
            } else {
                Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun applyUserPreferences(language: String, theme: String) {
        val locale = java.util.Locale(language)
        java.util.Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)

        when (theme.lowercase()) {
            "dark" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}
