package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditProfileActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.edit_profile_screen)

        prefs = getSharedPreferences("StudyPlannerPrefs", MODE_PRIVATE)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etCourse   = findViewById<EditText>(R.id.etCourse)
        val etYear     = findViewById<EditText>(R.id.etYear)

        // Pre-fill with existing data
        etFullName.setText(prefs.getString("fullName", ""))
        etCourse.setText(prefs.getString("course", ""))
        etYear.setText(prefs.getString("year", ""))

        // Back
        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Save
        findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val course   = etCourse.text.toString().trim()
            val year     = etYear.text.toString().trim()

            if (fullName.isEmpty()) {
                etFullName.error = "Name cannot be empty"
                etFullName.requestFocus()
                return@setOnClickListener
            }

            // Save locally
            prefs.edit()
                .putString("fullName", fullName)
                .putString("course",   course)
                .putString("year",     year)
                .apply()

            // Save to Firestore
            val username = prefs.getString("username", "") ?: ""
            FirestoreHelper.saveUser(
                username  = username,
                fullName  = fullName,
                course    = course,
                onSuccess = { },
                onError   = { }
            )

            Toast.makeText(this,
                "Profile updated! ✅",
                Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}