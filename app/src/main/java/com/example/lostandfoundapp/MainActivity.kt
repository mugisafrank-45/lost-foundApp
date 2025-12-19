package com.example.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Launcher activity that safely routes to the Login screen.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Always start with LoginActivity to allow users to sign up or log in.
        // This prevents crashes if Firebase is not yet fully initialized.
        startActivity(Intent(this, LoginActivity::class.java))
        finish() // Call finish() to remove MainActivity from the back stack
    }
}
