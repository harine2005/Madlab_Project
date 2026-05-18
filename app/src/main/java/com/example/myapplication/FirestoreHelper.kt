package com.example.myapplication

import com.google.firebase.firestore.FirebaseFirestore

object FirestoreHelper {

    private val db = FirebaseFirestore.getInstance()

    // ── User ─────────────────────────────────────────────

    fun saveUser(
        username: String,
        fullName: String,
        course: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Guard — prevent empty username
        if (username.isEmpty()) {
            onError("Username is empty")
            return
        }

        val user = hashMapOf(
            "fullName" to fullName,
            "username" to username,
            "course"   to course
        )

        db.collection("users")
            .document(username)
            .set(user)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Error saving user")
            }
    }

    fun getUser(
        username: String,
        onSuccess: (Map<String, Any>) -> Unit,
        onError: (String) -> Unit
    ) {
        // Guard — prevent empty username
        if (username.isEmpty()) {
            onError("Username is empty")
            return
        }

        db.collection("users")
            .document(username)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    onSuccess(doc.data ?: emptyMap())
                } else {
                    onError("User not found")
                }
            }
            .addOnFailureListener {
                onError(it.message ?: "Error fetching user")
            }
    }

    // ── Tasks ─────────────────────────────────────────────

    fun addTask(
        username: String,
        title: String,
        description: String = "",
        subject: String = "",
        dueDate: String = "",
        dueTime: String = "",
        priority: String = "Medium",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Guard — prevent empty username
        if (username.isEmpty()) {
            onError("Username is empty")
            return
        }

        val task = hashMapOf(
            "title"       to title,
            "description" to description,
            "subject"     to subject,
            "dueDate"     to dueDate,
            "dueTime"     to dueTime,
            "priority"    to priority,
            "status"      to "Pending"
        )

        db.collection("users")
            .document(username)
            .collection("tasks")
            .add(task)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Error adding task")
            }
    }

    fun getTasks(
        username: String,
        onSuccess: (List<Map<String, Any>>) -> Unit,
        onError: (String) -> Unit
    ) {
        // Guard — if username is empty don't call Firestore
        if (username.isEmpty()) {
            onSuccess(emptyList())
            return
        }

        db.collection("users")
            .document(username)
            .collection("tasks")
            .get()
            .addOnSuccessListener { result ->

                val tasks = result.documents.map { doc ->
                    val data = doc.data?.toMutableMap() ?: mutableMapOf()

                    // Save document ID for update/delete
                    data["id"] = doc.id

                    data
                }

                onSuccess(tasks)
            }
            .addOnFailureListener {
                onError(it.message ?: "Error fetching tasks")
            }
    }

    fun updateTaskStatus(
        username: String,
        taskId: String,
        status: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Guard — prevent invalid values
        if (username.isEmpty() || taskId.isEmpty()) {
            return
        }

        db.collection("users")
            .document(username)
            .collection("tasks")
            .document(taskId)
            .update("status", status)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Error updating task")
            }
    }

    fun updateTask(
        username: String,
        taskId: String,
        title: String,
        description: String,
        subject: String,
        dueDate: String,
        dueTime: String,
        priority: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Guard — prevent invalid values
        if (username.isEmpty() || taskId.isEmpty()) {
            return
        }

        val updates = hashMapOf<String, Any>(
            "title"       to title,
            "description" to description,
            "subject"     to subject,
            "dueDate"     to dueDate,
            "dueTime"     to dueTime,
            "priority"    to priority
        )

        db.collection("users")
            .document(username)
            .collection("tasks")
            .document(taskId)
            .update(updates)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Error updating task")
            }
    }

    fun deleteTask(
        username: String,
        taskId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Guard — prevent invalid values
        if (username.isEmpty() || taskId.isEmpty()) {
            return
        }

        db.collection("users")
            .document(username)
            .collection("tasks")
            .document(taskId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Error deleting task")
            }
    }
}