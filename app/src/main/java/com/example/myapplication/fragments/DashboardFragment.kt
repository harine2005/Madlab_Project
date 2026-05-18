package com.example.myapplication.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.FirestoreHelper
import com.example.myapplication.MainActivity
import com.example.myapplication.R

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.dashboard_screen, container, false)

        val prefs    = requireContext()
            .getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "") ?: ""
        val fullName = prefs.getString("fullName", "Student") ?: "Student"

        // Show greeting with real name
        view.findViewById<TextView>(R.id.tvGreeting).text =
            "Good Morning, $fullName! 👋"

        // Load live task stats from Firestore
        FirestoreHelper.getTasks(
            username  = username,
            onSuccess = { tasks ->
                val total   = tasks.size
                val done    = tasks.count { it["status"] == "Done" }
                val pending = total - done
                val goal    = if (total > 0)
                    ((done.toFloat() / total) * 100).toInt() else 0

                view.findViewById<TextView>(R.id.tvPendingCount).text =
                    "$pending Tasks"
                view.findViewById<TextView>(R.id.tvDoneCount).text    =
                    "$done Done"
                view.findViewById<TextView>(R.id.tvGoalCount).text    =
                    "$goal%"
            },
            onError = { }
        )

        // Start Now → TodoFragment
        view.findViewById<Button>(R.id.btnStartNow).setOnClickListener {
            (activity as MainActivity).loadFragment(TodoFragment())
        }

        // Bell icon
        view.findViewById<TextView>(R.id.btnNotification).setOnClickListener {
            Toast.makeText(requireContext(),
                "No new notifications", Toast.LENGTH_SHORT).show()
        }

        // Menu icon
        view.findViewById<TextView>(R.id.btnMenu).setOnClickListener {
            Toast.makeText(requireContext(),
                "Menu coming soon", Toast.LENGTH_SHORT).show()
        }

        return view
    }
}