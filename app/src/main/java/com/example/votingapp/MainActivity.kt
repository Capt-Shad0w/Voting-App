package com.example.votingapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.FirebaseApp

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        Thread.sleep(2000)
        installSplashScreen()
        setContentView(R.layout.activity_main)
        // Find the buttons by ID
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerButton = findViewById<Button>(R.id.registerButton)

        // Set up listeners for both buttons
        loginButton.setOnClickListener {
            // Navigate to LoginActivity when Login button is clicked
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        registerButton.setOnClickListener {
            // Navigate to RegisterActivity when Register button is clicked
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
        // You can proceed with the app's main logic after successful login
        Toast.makeText(this, "Welcome to the voting app!", Toast.LENGTH_SHORT).show()
    }
}
