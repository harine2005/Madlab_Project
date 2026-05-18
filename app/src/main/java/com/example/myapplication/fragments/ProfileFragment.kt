package com.example.myapplication.fragments

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.*
import java.io.ByteArrayOutputStream
import java.util.Calendar

class ProfileFragment : Fragment() {

    private lateinit var prefs: SharedPreferences
    private var ivAvatar: ImageView? = null

    // ── Image picker ─────────────────────────────────────
    private val pickImageLauncher =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let { saveAndShowImage(it) }
        }

    // ── Storage permission launcher ───────────────────────
    private val storagePermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                pickImageLauncher.launch("image/*")
            } else {
                Toast.makeText(
                    requireContext(),
                    "Permission needed to pick image",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    // ── Notification permission launcher ─────────────────
    private val notifPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                showTimePicker()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Notification permission denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.profile_screen, container, false)

        prefs = requireContext()
            .getSharedPreferences("StudyPlannerPrefs", Context.MODE_PRIVATE)

        val username = prefs.getString("username", "") ?: ""

        ivAvatar = view.findViewById(R.id.ivAvatar)

        // Load saved profile picture
        loadSavedImage()

        // Load user data
        loadUserData(view, username)

        // Load task stats
        loadTaskStats(view, username)

        // ── Click listeners ───────────────────────────────

        // Change photo
        view.findViewById<FrameLayout>(R.id.btnChangePhoto)
            .setOnClickListener {
                checkStoragePermission()
            }

        // Back
        view.findViewById<TextView>(R.id.btnBack)
            .setOnClickListener {
                (activity as MainActivity).loadFragment(DashboardFragment())
            }

        // Edit profile
        view.findViewById<TextView>(R.id.btnEdit)
            .setOnClickListener {
                startActivity(
                    Intent(requireContext(), EditProfileActivity::class.java)
                )
            }

        // Notifications
        view.findViewById<LinearLayout>(R.id.rowNotifications)
            .setOnClickListener {
                handleNotificationToggle()
            }

        // Dark mode
        view.findViewById<LinearLayout>(R.id.rowDarkMode)
            .setOnClickListener {

                val currentMode = AppCompatDelegate.getDefaultNightMode()

                if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {

                    AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO
                    )

                    Toast.makeText(
                        requireContext(),
                        "Light mode enabled ☀️",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                    )

                    Toast.makeText(
                        requireContext(),
                        "Dark mode enabled 🌙",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        // Logout
        view.findViewById<Button>(R.id.btnLogout)
            .setOnClickListener {

                prefs.edit()
                    .putBoolean("isLoggedIn", false)
                    .apply()

                val intent = Intent(
                    requireContext(),
                    LoginActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
            }

        return view
    }

    override fun onResume() {
        super.onResume()

        // Refresh when returning from EditProfileActivity
        view?.let {

            val username = prefs.getString("username", "") ?: ""

            loadUserData(it, username)
        }
    }

    // ── Helpers ───────────────────────────────────────────

    private fun loadUserData(view: View, username: String) {

        FirestoreHelper.getUser(
            username = username,

            onSuccess = { data ->

                view.findViewById<TextView>(R.id.tvUserName).text =
                    data["fullName"].toString()

                view.findViewById<TextView>(R.id.tvUsername).text =
                    "@$username"

                view.findViewById<TextView>(R.id.tvCourseValue).text =
                    data["course"].toString()

                view.findViewById<TextView>(R.id.tvEmailValue).text =
                    "$username@studyplanner.com"

                view.findViewById<TextView>(R.id.tvYearValue).text =
                    prefs.getString(
                        "year",
                        "2nd Year · Semester 4"
                    ) ?: ""
            },

            onError = {

                // fallback to SharedPreferences
                view.findViewById<TextView>(R.id.tvUserName).text =
                    prefs.getString("fullName", "User") ?: "User"

                view.findViewById<TextView>(R.id.tvUsername).text =
                    "@$username"

                view.findViewById<TextView>(R.id.tvCourseValue).text =
                    prefs.getString("course", "Not set") ?: "Not set"

                view.findViewById<TextView>(R.id.tvEmailValue).text =
                    "$username@studyplanner.com"

                view.findViewById<TextView>(R.id.tvYearValue).text =
                    prefs.getString(
                        "year",
                        "2nd Year · Semester 4"
                    ) ?: ""
            }
        )
    }

    private fun loadTaskStats(view: View, username: String) {

        FirestoreHelper.getTasks(
            username = username,

            onSuccess = { tasks ->

                val total = tasks.size

                val done = tasks.count {
                    it["status"] == "Done"
                }

                val goalRate =
                    if (total > 0)
                        ((done.toFloat() / total) * 100).toInt()
                    else
                        0

                view.findViewById<TextView>(R.id.tvTasksDone).text =
                    done.toString()

                view.findViewById<TextView>(R.id.tvGoalRate).text =
                    "$goalRate%"
            },

            onError = { }
        )
    }

    private fun loadSavedImage() {

        val savedImage = prefs.getString("profileImage", null)

        if (savedImage != null) {

            try {

                val bytes = Base64.decode(savedImage, Base64.DEFAULT)

                val bitmap = BitmapFactory.decodeByteArray(
                    bytes,
                    0,
                    bytes.size
                )

                ivAvatar?.setImageBitmap(bitmap)

            } catch (e: Exception) {
                // ignore — use default icon
            }
        }
    }

    private fun checkStoragePermission() {

        val permission =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                Manifest.permission.READ_MEDIA_IMAGES
            else
                Manifest.permission.READ_EXTERNAL_STORAGE

        if (
            ContextCompat.checkSelfPermission(
                requireContext(),
                permission
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            pickImageLauncher.launch("image/*")

        } else {

            storagePermissionLauncher.launch(permission)
        }
    }

    private fun handleNotificationToggle() {

        val notifEnabled =
            prefs.getBoolean("notifEnabled", false)

        if (notifEnabled) {

            NotificationHelper.cancelReminder(requireContext())

            prefs.edit()
                .putBoolean("notifEnabled", false)
                .apply()

            Toast.makeText(
                requireContext(),
                "Notifications disabled 🔕",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                if (
                    ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {

                    notifPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )

                    return
                }
            }

            showTimePicker()
        }
    }

    private fun showTimePicker() {

        val cal = Calendar.getInstance()

        TimePickerDialog(
            requireContext(),

            { _, hour, minute ->

                NotificationHelper.createNotificationChannel(
                    requireContext()
                )

                NotificationHelper.scheduleDailyReminder(
                    requireContext(),
                    hour,
                    minute
                )

                prefs.edit()
                    .putBoolean("notifEnabled", true)
                    .putInt("notifHour", hour)
                    .putInt("notifMinute", minute)
                    .apply()

                val amPm =
                    if (hour < 12) "AM" else "PM"

                val hour12 =
                    when {
                        hour == 0 -> 12
                        hour > 12 -> hour - 12
                        else -> hour
                    }

                Toast.makeText(
                    requireContext(),
                    "Reminder set for $hour12:${
                        minute.toString().padStart(2, '0')
                    } $amPm 🔔",
                    Toast.LENGTH_SHORT
                ).show()
            },

            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            false

        ).show()
    }

    private fun saveAndShowImage(uri: Uri) {

        try {

            val inputStream =
                requireContext()
                    .contentResolver
                    .openInputStream(uri)

            val bitmap =
                BitmapFactory.decodeStream(inputStream)

            ivAvatar?.setImageBitmap(bitmap)

            val stream = ByteArrayOutputStream()

            bitmap.compress(
                android.graphics.Bitmap.CompressFormat.JPEG,
                60,
                stream
            )

            val base64 = Base64.encodeToString(
                stream.toByteArray(),
                Base64.DEFAULT
            )

            prefs.edit()
                .putString("profileImage", base64)
                .apply()

            Toast.makeText(
                requireContext(),
                "Profile picture updated! 📸",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                requireContext(),
                "Failed to load image: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}