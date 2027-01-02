package com.example.mindspaceindividual.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mindspaceindividual.model.MoodModel
import com.example.mindspaceindividual.repo.MoodRepo
import com.example.mindspaceindividual.repo.MoodRepoImpl
import com.google.firebase.auth.FirebaseAuth

class MoodViewModel(
    private val repo: MoodRepo = MoodRepoImpl()
) : ViewModel() {

    var moods by mutableStateOf<List<MoodModel>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    private val auth = FirebaseAuth.getInstance()

    fun saveMood(
        date: String,
        mood: String,
        callback: (Boolean, String) -> Unit
    ) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        isLoading = true

        val moodModel = MoodModel(
            id = date,
            userId = userId,
            date = date,
            mood = mood,
            timestamp = System.currentTimeMillis()
        )

        repo.saveMood(moodModel) { success, message ->
            isLoading = false

            if (success) {
                moods = moods
                    .filterNot { it.date == date } + moodModel
                errorMessage = ""
            } else {
                errorMessage = message
            }

            callback(success, message)
        }
    }

    fun loadMoods() {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            moods = emptyList()
            errorMessage = "Please log in first"
            return
        }

        isLoading = true

        repo.getMoods(userId) { result, success, message ->
            isLoading = false

            if (success) {
                moods = result
                errorMessage = ""
            } else {
                errorMessage = message
            }
        }
    }

    fun deleteMood(
        date: String,
        callback: (Boolean, String) -> Unit
    ) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        isLoading = true

        repo.deleteMood(userId, date) { success, message ->
            isLoading = false

            if (success) {
                moods = moods.filterNot { it.date == date }
                errorMessage = ""
            } else {
                errorMessage = message
            }

            callback(success, message)
        }
    }
}