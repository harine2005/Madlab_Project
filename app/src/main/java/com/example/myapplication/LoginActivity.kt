package com.example.myapplication

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_screen)

        prefs = getSharedPreferences("StudyPlannerPrefs", MODE_PRIVATE)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty()) {
                etUsername.error = "Enter username"
                etUsername.requestFocus()
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                etPassword.error = "Enter password"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            val savedUsername = prefs.getString("username", "") ?: ""
            val savedPassword = prefs.getString("password", "") ?: ""

            when {
                savedUsername.isEmpty() -> {
                    Toast.makeText(this,
                        "No account found. Please register first.",
                        Toast.LENGTH_LONG).show()
                }
                username != savedUsername -> {
                    etUsername.error = "Username not found"
                }
                password != savedPassword -> {
                    etPassword.error = "Incorrect password"
                }
                else -> {
                    // Login success
                    prefs.edit()
                        .putBoolean("isLoggedIn", true)
                        .apply()
                    Toast.makeText(this,
                        "Welcome back $username! 👋",
                        Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            }
        }

        findViewById<TextView>(R.id.btnGoRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}