package com.example.mindspaceindividual.model

data class ProfileModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val currentStreak: Int = 0,
    val totalEntries: Int = 0,
    val totalHabits: Int = 0,
    val averageMood: Double = 0.0,
    val eveningJournalReminder: Boolean = true,
    val waterReminder: Boolean = true,
    val habitStreakReminder: Boolean = false,
    val weeklyReflectionReminder: Boolean = true,
    val appearance: String = "Night mode",
    val ambience: String = "Sage calm"
)