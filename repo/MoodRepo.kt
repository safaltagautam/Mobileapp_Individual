package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.MoodModel

interface MoodRepo {

    fun saveMood(
        mood: MoodModel,
        callback: (Boolean, String) -> Unit
    )

    fun getMoods(
        userId: String,
        callback: (List<MoodModel>, Boolean, String) -> Unit
    )

    fun deleteMood(
        userId: String,
        date: String,
        callback: (Boolean, String) -> Unit
    )
}