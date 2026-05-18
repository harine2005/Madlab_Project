package com.example.myapplication.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.myapplication.FirestoreHelper
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.TaskDetailsActivity

class CalendarFragment : Fragment() {

    private lateinit var username: String
    private lateinit var taskListView: ListView
    private lateinit var tvEmpty: TextView
    private val taskList = mutableListOf<Map<String, Any>>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.calendar_screen, container, false)

        val prefs = requireContext()
            .getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
        username = prefs.getString("username", "") ?: ""

        taskListView = view.findViewById(R.id.calendarTaskList)
        tvEmpty      = view.findViewById(R.id.tvCalendarEmpty)

        // Load all tasks
        loadTasks()

        // Calendar date change → filter tasks for that date
        view.findViewById<CalendarView>(R.id.calendarView)
            .setOnDateChangeListener { _, year, month, day ->
                val selected = "$year-${(month + 1).toString()
                    .padStart(2, '0')}-${day.toString().padStart(2, '0')}"
                filterByDate(selected)
            }

        // Back button
        view.findViewById<TextView>(R.id.btnBack).setOnClickListener {
            (activity as MainActivity).loadFragment(DashboardFragment())
        }

        // See All → TodoFragment
        view.findViewById<TextView>(R.id.btnSeeAll).setOnClickListener {
            (activity as MainActivity).loadFragment(TodoFragment())
        }

        // Task click → TaskDetailsActivity
        taskListView.setOnItemClickListener { _, _, position, _ ->
            val task   = taskList[position]
            val intent = Intent(requireContext(), TaskDetailsActivity::class.java)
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
                refreshList(taskList)
            },
            onError = { error ->
                Toast.makeText(requireContext(),
                    "Error: $error", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun filterByDate(date: String) {
        val filtered = taskList.filter {
            it["dueDate"].toString() == date
        }
        refreshList(filtered)
    }

    private fun refreshList(tasks: List<Map<String, Any>>) {
        if (tasks.isEmpty()) {
            taskListView.visibility = View.GONE
            tvEmpty.visibility      = View.VISIBLE
        } else {
            taskListView.visibility = View.VISIBLE
            tvEmpty.visibility      = View.GONE
        }

        val adapter = object : ArrayAdapter<Map<String, Any>>(
            requireContext(), R.layout.task_item, tasks
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val row = convertView ?: LayoutInflater.from(context)
                    .inflate(R.layout.task_item, parent, false)

                val task   = tasks[position]
                val title  = task["title"].toString()
                val status = task["status"].toString()
                val time   = task["dueTime"].toString()

                row.findViewById<TextView>(R.id.tvTaskTitle).text  = title
                row.findViewById<TextView>(R.id.tvTaskStatus).text =
                    if (time.isNotEmpty()) "🕐 $time" else status

                val chip  = row.findViewById<TextView>(R.id.tvTaskChip)
                val check = row.findViewById<LinearLayout>(R.id.btnCheck)

                if (status == "Done") {
                    chip.text = "✅ Done"
                    chip.setTextColor(
                        resources.getColor(android.R.color.holo_green_dark, null))
                    chip.setBackgroundResource(R.drawable.chip_green)
                    check.setBackgroundResource(R.drawable.checkbox_checked)
                } else {
                    chip.text = "Pending"
                    chip.setTextColor(
                        resources.getColor(android.R.color.holo_purple, null))
                    chip.setBackgroundResource(R.drawable.chip_purple)
                    check.setBackgroundResource(R.drawable.checkbox_empty)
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