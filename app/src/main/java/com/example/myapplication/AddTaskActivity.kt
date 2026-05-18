package com.example.myapplication

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class AddTaskActivity : AppCompatActivity() {

    private var selectedDate     = ""
    private var selectedTime     = ""
    private var selectedPriority = "Medium"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.addtask_screen)

        val prefs    = getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "") ?: ""

        val etTitle   = findViewById<EditText>(R.id.etTaskTitle)
        val etDesc    = findViewById<EditText>(R.id.etDescription)
        val etSubject = findViewById<EditText>(R.id.etSubject)
        val tvDate    = findViewById<TextView>(R.id.tvSelectedDate)
        val tvTime    = findViewById<TextView>(R.id.tvSelectedTime)

        // Back button
        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Date Picker
        findViewById<LinearLayout>(R.id.btnPickDate).setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    selectedDate = "$year-${(month + 1).toString()
                        .padStart(2, '0')}-${day.toString().padStart(2, '0')}"
                    tvDate.text      = selectedDate
                    tvDate.setTextColor(resources.getColor(
                        android.R.color.black, null))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Time Picker
        findViewById<LinearLayout>(R.id.btnPickTime).setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    val amPm  = if (hour < 12) "AM" else "PM"
                    val hour12 = when {
                        hour == 0  -> 12
                        hour > 12  -> hour - 12
                        else       -> hour
                    }
                    selectedTime = "$hour12:${minute.toString()
                        .padStart(2, '0')} $amPm"
                    tvTime.text      = selectedTime
                    tvTime.setTextColor(resources.getColor(
                        android.R.color.black, null))
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            ).show()
        }

        // Priority chips
        val chipHigh   = findViewById<TextView>(R.id.chipHigh)
        val chipMedium = findViewById<TextView>(R.id.chipMedium)
        val chipLow    = findViewById<TextView>(R.id.chipLow)

        chipHigh.setOnClickListener {
            selectedPriority = "High"
            chipHigh.setBackgroundResource(R.drawable.button_gradient)
            chipHigh.setTextColor(resources.getColor(android.R.color.white, null))
            chipMedium.setBackgroundResource(R.drawable.chip_purple)
            chipMedium.setTextColor(resources.getColor(android.R.color.holo_purple, null))
            chipLow.setBackgroundResource(R.drawable.chip_green)
            chipLow.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
            Toast.makeText(this, "Priority: High", Toast.LENGTH_SHORT).show()
        }

        chipMedium.setOnClickListener {
            selectedPriority = "Medium"
            chipMedium.setBackgroundResource(R.drawable.button_gradient)
            chipMedium.setTextColor(resources.getColor(android.R.color.white, null))
            chipHigh.setBackgroundResource(R.drawable.chip_purple)
            chipHigh.setTextColor(resources.getColor(android.R.color.holo_purple, null))
            chipLow.setBackgroundResource(R.drawable.chip_green)
            chipLow.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
            Toast.makeText(this, "Priority: Medium", Toast.LENGTH_SHORT).show()
        }

        chipLow.setOnClickListener {
            selectedPriority = "Low"
            chipLow.setBackgroundResource(R.drawable.button_gradient)
            chipLow.setTextColor(resources.getColor(android.R.color.white, null))
            chipHigh.setBackgroundResource(R.drawable.chip_purple)
            chipHigh.setTextColor(resources.getColor(android.R.color.holo_purple, null))
            chipMedium.setBackgroundResource(R.drawable.chip_purple)
            chipMedium.setTextColor(resources.getColor(android.R.color.holo_purple, null))
            Toast.makeText(this, "Priority: Low", Toast.LENGTH_SHORT).show()
        }

        // Save Task
        findViewById<Button>(R.id.btnSaveTask).setOnClickListener {
            val title   = etTitle.text.toString().trim()
            val desc    = etDesc.text.toString().trim()
            val subject = etSubject.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(this,
                    "Please enter a task title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirestoreHelper.addTask(
                username    = username,
                title       = title,
                description = desc,
                subject     = subject,
                dueDate     = selectedDate,
                dueTime     = selectedTime,
                priority    = selectedPriority,
                onSuccess   = {
                    Toast.makeText(this,
                        "Task saved! ✅", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onError = { error ->
                    Toast.makeText(this,
                        "Error: $error", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}