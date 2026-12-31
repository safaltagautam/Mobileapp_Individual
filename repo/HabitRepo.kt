package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.HabitModel

interface HabitRepo {
    fun newHabitId(userId: String): String
    fun saveHabit(userId: String, model: HabitModel, callback: (Boolean, String) -> Unit)
    fun getHabits(userId: String, callback: (List<HabitModel>, Boolean, String) -> Unit)
    fun deleteHabit(userId: String, habitId: String, callback: (Boolean, String) -> Unit)
}