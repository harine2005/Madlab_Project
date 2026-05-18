package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TaskDetailsActivity : AppCompatActivity() {

    // Class-level variables so all functions can access them
    private var taskId   = ""
    private var username = ""
    private var title    = ""
    private var desc     = ""
    private var subject  = ""
    private var date     = ""
    private var time     = ""
    private var priority = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.taskdetails_screen)

        // Receive data from TodoFragment
        taskId   = intent.getStringExtra("taskId")       ?: ""
        username = intent.getStringExtra("username")     ?: ""
        title    = intent.getStringExtra("taskTitle")    ?: "Task"
        val status = intent.getStringExtra("taskStatus") ?: "Pending"
        desc     = intent.getStringExtra("taskDesc")     ?: ""
        subject  = intent.getStringExtra("taskSubject")  ?: ""
        date     = intent.getStringExtra("taskDate")     ?: ""
        time     = intent.getStringExtra("taskTime")     ?: ""
        priority = intent.getStringExtra("taskPriority") ?: "Medium"

        // Show real data in UI
        findViewById<TextView>(R.id.tvTaskDetailTitle).text = title
        findViewById<TextView>(R.id.chipStatus).text        = status
        findViewById<TextView>(R.id.tvTaskDesc).text        =
            desc.ifEmpty { "No description added" }
        findViewById<TextView>(R.id.tvSubjectValue).text    =
            subject.ifEmpty { "Not set" }
        findViewById<TextView>(R.id.tvDateValue).text       =
            date.ifEmpty { "Not set" }
        findViewById<TextView>(R.id.tvTimeValue).text       =
            time.ifEmpty { "Not set" }
        findViewById<TextView>(R.id.tvPriorityChip).text    = priority

        // Back
        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Delete
        findViewById<TextView>(R.id.btnDelete).setOnClickListener {
            FirestoreHelper.deleteTask(
                username  = username,
                taskId    = taskId,
                onSuccess = {
                    Toast.makeText(this,
                        "Task deleted", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onError = { error ->
                    Toast.makeText(this,
                        "Error: $error", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Mark complete
        findViewById<Button>(R.id.btnMarkComplete).setOnClickListener {
            FirestoreHelper.updateTaskStatus(
                username  = username,
                taskId    = taskId,
                status    = "Done",
                onSuccess = {
                    findViewById<TextView>(R.id.chipStatus).text = "✅ Done"
                    Toast.makeText(this,
                        "Task marked as complete!", Toast.LENGTH_SHORT).show()
                },
                onError = { error ->
                    Toast.makeText(this,
                        "Error: $error", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Edit button → open EditTaskActivity with task data
        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            val intent = Intent(this, EditTaskActivity::class.java)
            intent.putExtra("taskId",      taskId)
            intent.putExtra("taskTitle",   title)
            intent.putExtra("taskDesc",    desc)
            intent.putExtra("taskSubject", subject)
            intent.putExtra("taskDate",    date)
            intent.putExtra("taskTime",    time)
            intent.putExtra("taskPriority",priority)
            intent.putExtra("username",    username)
            startActivity(intent)
        }
    }
}