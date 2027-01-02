package com.example.mindspaceindividual.model

data class AdminDashboardModel(
    val totalUsers: Int = 0,
    val activeThisWeek: Int = 0,
    val entriesThisWeek: Int = 0,
    val averageMood: Double = 0.0,
    val recentSignups: List<RecentSignupModel> = emptyList()
)

data class RecentSignupModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val registeredAt: Long = 0L
)