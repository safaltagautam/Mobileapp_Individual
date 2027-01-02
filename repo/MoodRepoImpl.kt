package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.MoodModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MoodRepoImpl : MoodRepo {

    private val database = FirebaseDatabase.getInstance()
        .getReference("moods")

    private val auth = FirebaseAuth.getInstance()

    override fun saveMood(
        mood: MoodModel,
        callback: (Boolean, String) -> Unit
    ) {
        val currentUserId = auth.currentUser?.uid

        if (currentUserId == null || currentUserId != mood.userId) {
            callback(false, "User not authenticated")
            return
        }

        if (mood.date.isBlank()) {
            callback(false, "Invalid date")
            return
        }

        val moodId = mood.date

        database.child(currentUserId)
            .child(moodId)
            .setValue(mood.copy(id = moodId))
            .addOnSuccessListener {
                callback(true, "Mood saved successfully")
            }
            .addOnFailureListener { exception ->
                callback(
                    false,
                    exception.localizedMessage ?: "Failed to save mood"
                )
            }
    }

    override fun getMoods(
        userId: String,
        callback: (List<MoodModel>, Boolean, String) -> Unit
    ) {
        val currentUserId = auth.currentUser?.uid

        if (currentUserId == null || currentUserId != userId) {
            callback(emptyList(), false, "User not authenticated")
            return
        }

        database.child(userId)
            .get()
            .addOnSuccessListener { snapshot ->

                val moods = mutableListOf<MoodModel>()

                for (child in snapshot.children) {
                    val mood = child.getValue(MoodModel::class.java)
                    if (mood != null) {
                        moods.add(mood)
                    }
                }

                callback(moods, true, "Moods loaded successfully")
            }
            .addOnFailureListener { exception ->
                callback(
                    emptyList(),
                    false,
                    exception.localizedMessage ?: "Failed to load moods"
                )
            }
    }

    override fun deleteMood(
        userId: String,
        date: String,
        callback: (Boolean, String) -> Unit
    ) {
        val currentUserId = auth.currentUser?.uid

        if (currentUserId == null || currentUserId != userId) {
            callback(false, "User not authenticated")
            return
        }

        if (date.isBlank()) {
            callback(false, "Invalid date")
            return
        }

        database.child(userId)
            .child(date)
            .removeValue()
            .addOnSuccessListener {
                callback(true, "Mood deleted successfully")
            }
            .addOnFailureListener { exception ->
                callback(
                    false,
                    exception.localizedMessage ?: "Failed to delete mood"
                )
            }
    }
}