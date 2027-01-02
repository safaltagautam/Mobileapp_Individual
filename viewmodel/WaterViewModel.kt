package com.example.mindspaceindividual.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mindspaceindividual.model.WaterModel
import com.example.mindspaceindividual.repo.WaterRepo
import com.example.mindspaceindividual.repo.WaterRepoImpl
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WaterViewModel(
    private val repo: WaterRepo = WaterRepoImpl()
) : ViewModel() {

    var waterLogs by mutableStateOf<List<WaterModel>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    private val auth = FirebaseAuth.getInstance()

    fun loadLogs(date: String) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            waterLogs = emptyList()
            errorMessage = "Please log in first"
            return
        }

        if (date.isBlank()) {
            errorMessage = "Invalid date"
            return
        }

        isLoading = true
        errorMessage = ""

        repo.getLogs(userId, date) { list, success, message ->

            isLoading = false

            if (success) {

                waterLogs = list
                errorMessage = ""

            } else {

                errorMessage = message
            }
        }
    }

    fun addWater(
        date: String,
        glasses: Int,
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

        if (glasses <= 0) {
            callback(false, "Glasses must be greater than zero")
            return
        }

        val logId = repo.newLogId(userId, date)

        val currentTime = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        ).format(Date())

        val waterModel = WaterModel(
            id = logId,
            time = currentTime,
            glasses = glasses
        )

        saveWater(date, waterModel, callback)
    }

    fun saveWater(
        date: String,
        model: WaterModel,
        callback: (Boolean, String) -> Unit
    ) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        if (date.isBlank() || model.id.isBlank()) {
            callback(false, "Invalid water log")
            return
        }

        isLoading = true
        errorMessage = ""

        repo.saveLog(userId, date, model) { success, message ->

            isLoading = false

            if (success) {

                waterLogs = waterLogs.filterNot {
                    it.id == model.id
                } + model

                errorMessage = ""

            } else {

                errorMessage = message
            }

            callback(success, message)
        }
    }

    fun deleteWater(
        date: String,
        logId: String,
        callback: (Boolean, String) -> Unit
    ) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        if (date.isBlank() || logId.isBlank()) {
            callback(false, "Invalid water log")
            return
        }

        isLoading = true
        errorMessage = ""

        repo.deleteLog(userId, date, logId) { success, message ->

            isLoading = false

            if (success) {

                waterLogs = waterLogs.filterNot {
                    it.id == logId
                }

                errorMessage = ""

            } else {

                errorMessage = message
            }

            callback(success, message)
        }
    }

    fun getTotalGlasses(): Int {
        return waterLogs.sumOf { it.glasses }
    }
}