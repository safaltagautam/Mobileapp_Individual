package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.HabitModel
import com.google.firebase.database.FirebaseDatabase

class HabitRepoImpl : HabitRepo {

    private val habitsRef =
        FirebaseDatabase.getInstance().getReference("habits")

    override fun newHabitId(userId: String): String =
        habitsRef.child(userId).push().key ?: System.currentTimeMillis().toString()

    override fun saveHabit(userId: String, model: HabitModel, callback: (Boolean, String) -> Unit) {
        habitsRef.child(userId).child(model.id).setValue(model)
            .addOnSuccessListener { callback(true, "Habit saved") }
            .addOnFailureListener { callback(false, "Not saved: ${it.message}") }
    }

    override fun getHabits(userId: String, callback: (List<HabitModel>, Boolean, String) -> Unit) {
        habitsRef.child(userId).get()
            .addOnSuccessListener { data ->
                val list = data.children.mapNotNull { it.getValue(HabitModel::class.java) }
                callback(list, true, "Fetched")
            }
            .addOnFailureListener { callback(emptyList(), false, "Could not load: ${it.message}") }
    }

    override fun deleteHabit(userId: String, habitId: String, callback: (Boolean, String) -> Unit) {
        habitsRef.child(userId).child(habitId).removeValue()
            .addOnSuccessListener { callback(true, "Habit deleted") }
            .addOnFailureListener { callback(false, "Not deleted: ${it.message}") }
    }
}