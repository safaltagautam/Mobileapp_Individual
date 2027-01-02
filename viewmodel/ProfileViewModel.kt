package com.example.mindspaceindividual.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mindspaceindividual.model.ProfileModel
import com.example.mindspaceindividual.repo.ProfileRepo
import com.example.mindspaceindividual.repo.ProfileRepoImpl
import com.google.firebase.auth.FirebaseAuth

class ProfileViewModel : ViewModel() {

    private val repository: ProfileRepo = ProfileRepoImpl()
    private val auth = FirebaseAuth.getInstance()

    var profile by mutableStateOf(ProfileModel())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    fun loadProfile() {
        val user = auth.currentUser

        if (user == null) {
            errorMessage = "User not logged in"
            return
        }

        isLoading = true
        errorMessage = null

        repository.getProfile(user.uid) { result, error ->
            isLoading = false

            if (result != null) {
                profile = result
            } else if (error == "Profile not found") {
                profile = ProfileModel(
                    uid = user.uid,
                    name = user.displayName ?: "",
                    email = user.email ?: ""
                )
            } else {
                errorMessage = error ?: "Failed to load profile"
            }
        }
    }

    fun updateName(name: String) {
        profile = profile.copy(name = name)
    }

    fun updateEmail(email: String) {
        profile = profile.copy(email = email)
    }

    fun updateReminder(
        type: String,
        enabled: Boolean
    ) {
        profile = when (type) {
            "eveningJournal" ->
                profile.copy(eveningJournalReminder = enabled)

            "water" ->
                profile.copy(waterReminder = enabled)

            "habitStreak" ->
                profile.copy(habitStreakReminder = enabled)

            "weeklyReflection" ->
                profile.copy(weeklyReflectionReminder = enabled)

            else -> profile
        }
    }

    fun updateAppearance(appearance: String) {
        profile = profile.copy(appearance = appearance)
    }

    fun updateAmbience(ambience: String) {
        profile = profile.copy(ambience = ambience)
    }

    fun saveProfile() {
        if (auth.currentUser == null) {
            errorMessage = "User not logged in"
            return
        }

        isLoading = true
        errorMessage = null
        successMessage = null

        repository.updateProfile(profile) { success, error ->
            isLoading = false

            if (success) {
                successMessage = "Profile updated successfully"
            } else {
                errorMessage = error ?: "Failed to update profile"
            }
        }
    }

    fun signOut() {
        auth.signOut()
    }
}