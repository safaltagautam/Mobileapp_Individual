package com.example.mindspaceindividual.model

data class GoalModel(
    val text: String = "",
    val done: Boolean = false
)

data class JournalModel(
    val mood: Int = 0,
    val gratitude: String = "",
    val journal: String = "",
    val goals: List<GoalModel> = emptyList()
)