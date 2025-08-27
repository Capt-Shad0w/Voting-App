package com.example.votingapp

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import java.util.concurrent.Executor

@Suppress("DEPRECATION")
class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        registerButton = findViewById(R.id.registerButton)

        // Set up biometric authentication for biometric registration
        val executor: Executor = ContextCompat.getMainExecutor(this)
        biometricPrompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                // Biometric authentication succeeded, now check if the biometric is already registered
                checkBiometricAlreadyRegistered()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(applicationContext, "Authentication failed, try again.", Toast.LENGTH_SHORT).show()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(applicationContext, "Authentication error: $errString", Toast.LENGTH_SHORT).show()
            }
        })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Authentication")
            .setSubtitle("Please authenticate to register your fingerprint")
            .setDeviceCredentialAllowed(true)
            .build()

        registerButton.setOnClickListener {
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()

            // Create a new user with Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // User created successfully, prompt for biometric authentication
                    biometricPrompt.authenticate(promptInfo)
                } else {
                    // If registration fails, show an error message
                    Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun checkBiometricAlreadyRegistered() {
        // Get the device's unique ID
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)

        // Check Firestore if the device ID is already registered
        db.collection("users")
            .whereEqualTo("deviceId", deviceId)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    // If no user is registered with this device ID, save user data
                    saveUserData(deviceId)
                } else {
                    // If the device ID is already registered, show an error message
                    Toast.makeText(this, "This biometric is already registered with another account.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error checking biometric registration: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveUserData(deviceId: String) {
        val currentUser = auth.currentUser
        currentUser?.let { user ->
            // Store the user data (email, device ID, and biometricRegistered flag) in Firestore
            val userData = hashMapOf(
                "email" to user.email,
                "deviceId" to deviceId,
                "biometricRegistered" to true
            )

            db.collection("users").document(user.uid)
                .set(userData)
                .addOnSuccessListener {
                    // After successfully storing user data, proceed to next screen
                    Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
                    // Navigate to the next activity (e.g., MainActivity or VotingActivity)
                    navigateToMainScreen()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error storing user data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun navigateToMainScreen() {
        // Redirect user to the main screen or voting screen after successful registration
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()  // Optional, depending on your app structure
    }
}
