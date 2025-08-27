package com.example.votingapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.Executor

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        registerButton = findViewById(R.id.registerButton)

        // Set up biometric authentication
        val executor: Executor = ContextCompat.getMainExecutor(this)
        biometricPrompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                // Log message
                Log.d("LoginActivity", "Authentication succeeded")
                Toast.makeText(applicationContext, "Authentication succeeded", Toast.LENGTH_SHORT).show()
                navigateToManifestoesScreen()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                // Log message
                Log.d("LoginActivity", "Authentication failed")
                Toast.makeText(applicationContext, "Authentication failed", Toast.LENGTH_SHORT).show()
            }
        })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Authentication")
            .setSubtitle("Please authenticate to proceed")
            .setDeviceCredentialAllowed(true) // Allows fallback to device PIN/fingerprint
            .build()

        // Handle login button click
        loginButton.setOnClickListener {
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()

            // Authenticate user with email/password
            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Check if user has biometric authentication enabled in Firestore
                    val currentUser = auth.currentUser
                    currentUser?.let { user ->
                        db.collection("users").document(user.uid).get().addOnSuccessListener { document ->
                            if (document.exists()) {
                                val biometricRegistered = document.getBoolean("biometricRegistered") ?: false
                                if (biometricRegistered) {
                                    // Log message
                                    Log.d("LoginActivity", "User has biometric data, proceeding with biometric authentication")
                                    // Prompt for biometric authentication
                                    biometricPrompt.authenticate(promptInfo)
                                } else {
                                    // Log message
                                    Log.d("LoginActivity", "No biometric data, proceeding to next screen")
                                    // No biometric, proceed to the next screen
                                    navigateToManifestoesScreen()
                                }
                            }
                        }
                    }
                } else {
                    // Authentication failed, show error message
                    Toast.makeText(this, "Authentication failed. Please check your credentials.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        registerButton.setOnClickListener {
            // Navigate to the RegisterActivity screen
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun navigateToManifestoesScreen() {
        // Navigate to the ManifestoesActivity screen after successful login
        val intent = Intent(this, ManifestoesActivity::class.java)
        startActivity(intent)
        finish()  // Optionally finish the LoginActivity if you don't want to keep it in the back stack
    }
}
