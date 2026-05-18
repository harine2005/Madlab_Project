package com.example.myapplication

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.register_screen)

        prefs = getSharedPreferences("StudyPlannerPrefs", MODE_PRIVATE)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etCourse   = findViewById<EditText>(R.id.etCourse)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Register button
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val course   = etCourse.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Validation
            if (fullName.isEmpty()) {
                etFullName.error = "Enter your full name"
                etFullName.requestFocus()
                return@setOnClickListener
            }
            if (username.isEmpty()) {
                etUsername.error = "Choose a username"
                etUsername.requestFocus()
                return@setOnClickListener
            }
            if (course.isEmpty()) {
                etCourse.error = "Enter your course"
                etCourse.requestFocus()
                return@setOnClickListener
            }
            if (password.length < 4) {
                etPassword.error = "Password must be at least 4 characters"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            // Step 1 — Save locally immediately
            prefs.edit()
                .putString("fullName",  fullName)
                .putString("username",  username)
                .putString("course",    course)
                .putString("password",  password)
                .putBoolean("isLoggedIn", true)
                .apply()

            // Step 2 — Try saving to Firestore in background
            // App navigates regardless of Firestore result
            FirestoreHelper.saveUser(
                username  = username,
                fullName  = fullName,
                course    = course,
                onSuccess = {
                    // Firestore saved successfully — silent
                },
                onError = { error ->
                    // Firestore failed but we still continue
                    // Data is saved locally so app works fine
                }
            )

            // Step 3 — Navigate immediately without waiting for Firestore
            Toast.makeText(this,
                "Welcome $fullName! 🎉",
                Toast.LENGTH_SHORT).show()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // Go to Login
        findViewById<TextView>(R.id.btnGoLogin).setOnClickListener {
            finish()
        }
    }
}