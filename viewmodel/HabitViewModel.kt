package com.example.mindspaceindividual.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mindspaceindividual.model.HabitModel
import com.example.mindspaceindividual.repo.HabitRepo
import com.example.mindspaceindividual.repo.HabitRepoImpl
import com.google.firebase.auth.FirebaseAuth

class HabitViewModel(
    private val repo: HabitRepo = HabitRepoImpl()
) : ViewModel() {

    var habits by mutableStateOf<List<HabitModel>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    private val auth = FirebaseAuth.getInstance()

    fun loadHabits() {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            habits = emptyList()
            errorMessage = "Please log in first"
            return
        }

        isLoading = true
        errorMessage = ""

        repo.getHabits(userId) { list, success, message ->

            isLoading = false

            if (success) {
                habits = list
                errorMessage = ""
            } else {
                errorMessage = message
            }
        }
    }

    fun addHabit(
        name: String,
        callback: (Boolean, String) -> Unit
    ) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        if (name.isBlank()) {
            callback(false, "Habit name cannot be empty")
            return
        }

        val habitId = repo.newHabitId(userId)

        val habit = HabitModel(
            id = habitId,
            name = name.trim(),
            weeks = emptyMap()
        )

        saveHabit(habit, callback)
    }

    fun saveHabit(
        habit: HabitModel,
        callback: (Boolean, String) -> Unit
    ) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        isLoading = true
        errorMessage = ""

        repo.saveHabit(userId, habit) { success, message ->

            isLoading = false

            if (success) {

                habits = habits.filterNot {
                    it.id == habit.id
                } + habit

                errorMessage = ""

            } else {
                errorMessage = message
            }

            callback(success, message)
        }
    }

    fun deleteHabit(
        habitId: String,
        callback: (Boolean, String) -> Unit
    ) {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in first")
            return
        }

        isLoading = true
        errorMessage = ""

        repo.deleteHabit(userId, habitId) { success, message ->

            isLoading = false

            if (success) {

                habits = habits.filterNot {
                    it.id == habitId
                }

                errorMessage = ""

            } else {
                errorMessage = message
            }

            callback(success, message)
        }
    }

    fun toggleHabitDay(
        habitId: String,
        weekKey: String,
        dayIndex: Int,
        callback: (Boolean, String) -> Unit
    ) {

        val habit = habits.firstOrNull {
            it.id == habitId
        }

        if (habit == null) {
            callback(false, "Habit not found")
            return
        }

        if (dayIndex !in 0..6) {
            callback(false, "Invalid day")
            return
        }

        val currentDays = (
                habit.weeks[weekKey] ?: List(7) { false }
                ).toMutableList()

        if (currentDays.size != 7) {
            callback(false, "Invalid weekly habit data")
            return
        }

        currentDays[dayIndex] = !currentDays[dayIndex]

        val updatedHabit = habit.copy(
            weeks = habit.weeks + (weekKey to currentDays)
        )

        saveHabit(updatedHabit, callback)
    }
}