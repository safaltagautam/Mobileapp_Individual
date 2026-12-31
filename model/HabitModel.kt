package com.example.mindspaceindividual.model

data class HabitModel(
    val id: String = "",
    val name: String = "",
    val weeks: Map<String, List<Boolean>> = emptyMap()
)