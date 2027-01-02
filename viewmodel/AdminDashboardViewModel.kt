package com.example.mindspaceindividual.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mindspaceindividual.model.AdminDashboardModel
import com.example.mindspaceindividual.repo.AdminDashboardRepo
import com.example.mindspaceindividual.repo.AdminDashboardRepoImpl
import com.google.firebase.auth.FirebaseAuth

class AdminDashboardViewModel : ViewModel() {

    private val repository: AdminDashboardRepo =
        AdminDashboardRepoImpl()

    private val auth = FirebaseAuth.getInstance()

    var dashboardData by mutableStateOf(AdminDashboardModel())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadDashboard() {

        isLoading = true
        errorMessage = null

        repository.getDashboardData { data, error ->

            isLoading = false

            if (data != null) {
                dashboardData = data
            } else {
                errorMessage = error ?: "Failed to load dashboard"
            }
        }
    }

    fun logout() {
        auth.signOut()
    }
}