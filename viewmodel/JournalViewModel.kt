package com.example.mindspaceindividual.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mindspaceindividual.model.JournalModel
import com.example.mindspaceindividual.repo.JournalRepo
import com.example.mindspaceindividual.repo.JournalRepoImpl
import com.google.firebase.auth.FirebaseAuth

class JournalViewModel(
    private val repo: JournalRepo = JournalRepoImpl()
) : ViewModel() {

    var journal by mutableStateOf(JournalModel())
        private set

    var allJournals by mutableStateOf<Map<String, JournalModel>>(emptyMap())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    private val auth = FirebaseAuth.getInstance()


    fun saveJournal(
        date: String,
        model: JournalModel,
        callback: (Boolean, String) -> Unit
    ) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        if (date.isBlank()) {
            callback(false, "Invalid date")
            return
        }

        isLoading = true
        errorMessage = ""

        repo.saveJournal(
            userId,
            date,
            model
        ) { success, message ->

            isLoading = false

            if (success) {

                journal = model

                allJournals = allJournals + (date to model)

                errorMessage = ""

            } else {

                errorMessage = message
            }

            callback(success, message)
        }
    }

    fun loadJournal(date: String) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            journal = JournalModel()
            errorMessage = "Please log in first"
            return
        }

        if (date.isBlank()) {
            errorMessage = "Invalid date"
            return
        }

        isLoading = true
        errorMessage = ""

        repo.getJournal(
            userId,
            date
        ) { result, success, message ->

            isLoading = false

            if (success) {

                journal = result ?: JournalModel()

                errorMessage = ""

            } else {

                errorMessage = message
            }
        }
    }


    fun loadAllJournals() {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            allJournals = emptyMap()
            errorMessage = "Please log in first"
            return
        }

        isLoading = true
        errorMessage = ""

        repo.getAllJournals(userId) { result, success, message ->

            isLoading = false

            if (success) {

                allJournals = result

                errorMessage = ""

            } else {

                errorMessage = message
            }
        }
    }

    fun updateJournal(model: JournalModel) {
        journal = model
    }


    fun clearJournal() {
        journal = JournalModel()
        errorMessage = ""
    }
}

