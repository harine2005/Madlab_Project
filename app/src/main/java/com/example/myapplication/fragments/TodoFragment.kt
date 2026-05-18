package com.example.myapplication.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.myapplication.AddTaskActivity
import com.example.myapplication.FirestoreHelper
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.TaskDetailsActivity

class TodoFragment : Fragment() {

    private lateinit var taskListView: ListView
    private lateinit var tvEmpty: TextView
    private lateinit var username: String
    private val taskList = mutableListOf<Map<String, Any>>()
    private var currentFilter = "All"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.todolist_screen, container, false)

        taskListView = view.findViewById(R.id.taskListView)
        tvEmpty      = view.findViewById(R.id.tvEmpty)
        val taskInput = view.findViewById<EditText>(R.id.taskInput)

        // Get current username
        val prefs = requireContext()
            .getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
        username = prefs.getString("username", "") ?: ""

        // Load tasks from Firestore
        loadTasks()

        // Back
        view.findViewById<TextView>(R.id.btnBack).setOnClickListener {
            (activity as MainActivity).loadFragment(DashboardFragment())
        }

        // ＋ button in header → open AddTaskActivity
        view.findViewById<TextView>(R.id.btnAddNewTask).setOnClickListener {
            startActivity(Intent(requireContext(), AddTaskActivity::class.java))
        }

        // Add task via inline search bar + button
        view.findViewById<LinearLayout>(R.id.btnAddTask).setOnClickListener {
            val title = taskInput.text.toString().trim()
            if (title.isEmpty()) {
                Toast.makeText(requireContext(),
                    "Please enter a task", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirestoreHelper.addTask(
                username  = username,
                title     = title,
                onSuccess = {
                    taskInput.text.clear()
                    Toast.makeText(requireContext(),
                        "Task added! ✅", Toast.LENGTH_SHORT).show()
                    loadTasks()
                },
                onError = { error ->
                    Toast.makeText(requireContext(),
                        "Error: $error", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Filter chips
        view.findViewById<TextView>(R.id.chipAll).setOnClickListener {
            currentFilter = "All"
            refreshList()
        }
        view.findViewById<TextView>(R.id.chipPending).setOnClickListener {
            currentFilter = "Pending"
            refreshList()
        }
        view.findViewById<TextView>(R.id.chipDone).setOnClickListener {
            currentFilter = "Done"
            refreshList()
        }

        // Task click → TaskDetailsActivity with real Firestore data
        taskListView.setOnItemClickListener { _, _, position, _ ->
            val filtered = getFilteredList()
            val task     = filtered[position]
            val intent   = Intent(requireContext(), TaskDetailsActivity::class.java)
            intent.putExtra("taskId",      task["id"].toString())
            intent.putExtra("taskTitle",   task["title"].toString())
            intent.putExtra("taskStatus",  task["status"].toString())
            intent.putExtra("taskDesc",    task["description"].toString())
            intent.putExtra("taskSubject", task["subject"].toString())
            intent.putExtra("taskDate",    task["dueDate"].toString())
            intent.putExtra("taskTime",    task["dueTime"].toString())
            intent.putExtra("taskPriority",task["priority"].toString())
            intent.putExtra("username",    username)
            startActivity(intent)
        }

        return view
    }

    private fun loadTasks() {
        FirestoreHelper.getTasks(
            username  = username,
            onSuccess = { tasks ->
                taskList.clear()
                taskList.addAll(tasks)
                refreshList()
            },
            onError = { error ->
                Toast.makeText(requireContext(),
                    "Error: $error", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun getFilteredList(): List<Map<String, Any>> {
        return if (currentFilter == "All") taskList.toList()
        else taskList.filter { it["status"] == currentFilter }
    }

    private fun refreshList() {
        val filtered = getFilteredList()

        if (filtered.isEmpty()) {
            taskListView.visibility = View.GONE
            tvEmpty.visibility      = View.VISIBLE
        } else {
            taskListView.visibility = View.VISIBLE
            tvEmpty.visibility      = View.GONE
        }

        val adapter = object : ArrayAdapter<Map<String, Any>>(
            requireContext(), R.layout.task_item, filtered
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val row = convertView ?: LayoutInflater.from(context)
                    .inflate(R.layout.task_item, parent, false)

                val task   = filtered[position]
                val title  = task["title"].toString()
                val status = task["status"].toString()

                row.findViewById<TextView>(R.id.tvTaskTitle).text  = title
                row.findViewById<TextView>(R.id.tvTaskStatus).text = status

                val chip  = row.findViewById<TextView>(R.id.tvTaskChip)
                val check = row.findViewById<LinearLayout>(R.id.btnCheck)

                if (status == "Done") {
                    chip.text = "✅ Done"
                    chip.setTextColor(
                        resources.getColor(android.R.color.holo_green_dark, null))
                    chip.setBackgroundResource(R.drawable.chip_green)
                    check.setBackgroundResource(R.drawable.checkbox_checked)
                    row.findViewById<TextView>(R.id.tvTaskTitle)
                        .setTextColor(
                            resources.getColor(android.R.color.darker_gray, null))
                } else {
                    chip.text = "Pending"
                    chip.setTextColor(
                        resources.getColor(android.R.color.holo_purple, null))
                    chip.setBackgroundResource(R.drawable.chip_purple)
                    check.setBackgroundResource(R.drawable.checkbox_empty)
                    row.findViewById<TextView>(R.id.tvTaskTitle)
                        .setTextColor(
                            resources.getColor(android.R.color.black, null))
                }

                // Checkbox tap → toggle status in Firestore
                check.setOnClickListener {
                    val taskId    = task["id"].toString()
                    val newStatus = if (status == "Pending") "Done" else "Pending"
                    FirestoreHelper.updateTaskStatus(
                        username  = username,
                        taskId    = taskId,
                        status    = newStatus,
                        onSuccess = { loadTasks() },
                        onError   = { error ->
                            Toast.makeText(requireContext(),
                                "Error: $error", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                return row
            }
        }

        taskListView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }
}