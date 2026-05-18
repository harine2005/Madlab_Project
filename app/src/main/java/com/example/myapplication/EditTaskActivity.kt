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

class EditTaskActivity : AppCompatActivity() {

    private var selectedDate     = ""
    private var selectedTime     = ""
    private var selectedPriority = "Medium"
    private var taskId           = ""
    private var username         = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.edittask_screen)

        val prefs = getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
        username  = prefs.getString("username", "") ?: ""

        // Receive existing task data
        taskId           = intent.getStringExtra("taskId")       ?: ""
        val title        = intent.getStringExtra("taskTitle")    ?: ""
        val desc         = intent.getStringExtra("taskDesc")     ?: ""
        val subject      = intent.getStringExtra("taskSubject")  ?: ""
        val date         = intent.getStringExtra("taskDate")     ?: ""
        val time         = intent.getStringExtra("taskTime")     ?: ""
        val priority     = intent.getStringExtra("taskPriority") ?: "Medium"

        selectedDate     = date
        selectedTime     = time
        selectedPriority = priority

        // Pre-fill fields with existing data
        val etTitle   = findViewById<EditText>(R.id.etTaskTitle)
        val etDesc    = findViewById<EditText>(R.id.etDescription)
        val etSubject = findViewById<EditText>(R.id.etSubject)
        val tvDate    = findViewById<TextView>(R.id.tvSelectedDate)
        val tvTime    = findViewById<TextView>(R.id.tvSelectedTime)

        etTitle.setText(title)
        etDesc.setText(desc)
        etSubject.setText(subject)

        if (date.isNotEmpty()) {
            tvDate.text = date
            tvDate.setTextColor(resources.getColor(android.R.color.black, null))
        }
        if (time.isNotEmpty()) {
            tvTime.text = time
            tvTime.setTextColor(resources.getColor(android.R.color.black, null))
        }

        // Highlight current priority
        updatePriorityChips(priority)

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
                    tvDate.text = selectedDate
                    tvDate.setTextColor(
                        resources.getColor(android.R.color.black, null))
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
                    val amPm   = if (hour < 12) "AM" else "PM"
                    val hour12 = when {
                        hour == 0 -> 12
                        hour > 12 -> hour - 12
                        else      -> hour
                    }
                    selectedTime = "$hour12:${minute.toString()
                        .padStart(2, '0')} $amPm"
                    tvTime.text = selectedTime
                    tvTime.setTextColor(
                        resources.getColor(android.R.color.black, null))
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            ).show()
        }

        // Priority chips
        findViewById<TextView>(R.id.chipHigh).setOnClickListener {
            selectedPriority = "High"
            updatePriorityChips("High")
        }
        findViewById<TextView>(R.id.chipMedium).setOnClickListener {
            selectedPriority = "Medium"
            updatePriorityChips("Medium")
        }
        findViewById<TextView>(R.id.chipLow).setOnClickListener {
            selectedPriority = "Low"
            updatePriorityChips("Low")
        }

        // Update Task
        findViewById<Button>(R.id.btnUpdateTask).setOnClickListener {
            val newTitle   = etTitle.text.toString().trim()
            val newDesc    = etDesc.text.toString().trim()
            val newSubject = etSubject.text.toString().trim()

            if (newTitle.isEmpty()) {
                Toast.makeText(this,
                    "Please enter a task title",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirestoreHelper.updateTask(
                username    = username,
                taskId      = taskId,
                title       = newTitle,
                description = newDesc,
                subject     = newSubject,
                dueDate     = selectedDate,
                dueTime     = selectedTime,
                priority    = selectedPriority,
                onSuccess   = {
                    Toast.makeText(this,
                        "Task updated! ✅",
                        Toast.LENGTH_SHORT).show()
                    finish()
                },
                onError = { error ->
                    Toast.makeText(this,
                        "Error: $error",
                        Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Cancel
        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            finish()
        }
    }

    private fun updatePriorityChips(selected: String) {
        val chipHigh   = findViewById<TextView>(R.id.chipHigh)
        val chipMedium = findViewById<TextView>(R.id.chipMedium)
        val chipLow    = findViewById<TextView>(R.id.chipLow)

        // Reset all
        chipHigh.setBackgroundResource(R.drawable.chip_purple)
        chipHigh.setTextColor(
            resources.getColor(android.R.color.holo_purple, null))
        chipMedium.setBackgroundResource(R.drawable.chip_purple)
        chipMedium.setTextColor(
            resources.getColor(android.R.color.holo_purple, null))
        chipLow.setBackgroundResource(R.drawable.chip_green)
        chipLow.setTextColor(
            resources.getColor(android.R.color.holo_green_dark, null))

        // Highlight selected
        when (selected) {
            "High" -> {
                chipHigh.setBackgroundResource(R.drawable.button_gradient)
                chipHigh.setTextColor(
                    resources.getColor(android.R.color.white, null))
            }
            "Medium" -> {
                chipMedium.setBackgroundResource(R.drawable.button_gradient)
                chipMedium.setTextColor(
                    resources.getColor(android.R.color.white, null))
            }
            "Low" -> {
                chipLow.setBackgroundResource(R.drawable.button_gradient)
                chipLow.setTextColor(
                    resources.getColor(android.R.color.white, null))
            }
        }
    }
}