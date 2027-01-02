package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.GoalModel
import com.example.mindspaceindividual.model.JournalModel
import com.google.firebase.database.FirebaseDatabase

class JournalRepoImpl : JournalRepo {

    private val journalsRef =
        FirebaseDatabase.getInstance().getReference("journals")

    override fun saveJournal(
        userId: String,
        date: String,
        model: JournalModel,
        callback: (Boolean, String) -> Unit
    ) {
        journalsRef.child(userId).child(date).setValue(model)
            .addOnSuccessListener { callback(true, "Entry saved") }
            .addOnFailureListener { callback(false, "Not saved: ${it.message}") }
    }

    override fun getJournal(
        userId: String,
        date: String,
        callback: (JournalModel?, Boolean, String) -> Unit
    ) {
        journalsRef.child(userId).child(date).get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    callback(JournalModel(), true, "Fetched")
                    return@addOnSuccessListener
                }
                val mood = snapshot.child("mood").getValue(Int::class.java) ?: 0
                val gratitude = snapshot.child("gratitude").getValue(String::class.java) ?: ""
                val journalText = snapshot.child("journal").getValue(String::class.java) ?: ""
                val goalsList = snapshot.child("goals").children.mapNotNull { goalSnap ->
                    val text = goalSnap.child("text").getValue(String::class.java) ?: ""
                    val done = goalSnap.child("done").getValue(Boolean::class.java) ?: false
                    if (text.isNotBlank()) GoalModel(text, done) else null
                }
                val model = JournalModel(mood, gratitude, journalText, goalsList)
                callback(model, true, "Fetched")
            }
            .addOnFailureListener { callback(null, false, "Could not load: ${it.message}") }
    }

    override fun getAllJournals(
        userId: String,
        callback: (Map<String, JournalModel>, Boolean, String) -> Unit
    ) {
        journalsRef.child(userId).get()
            .addOnSuccessListener { data ->
                val entries = data.children.mapNotNull { dateSnap ->
                    val date = dateSnap.key
                    if (date != null) {
                        val mood = dateSnap.child("mood").getValue(Int::class.java) ?: 0
                        val gratitude = dateSnap.child("gratitude").getValue(String::class.java) ?: ""
                        val journalText = dateSnap.child("journal").getValue(String::class.java) ?: ""
                        val goalsList = dateSnap.child("goals").children.mapNotNull { goalSnap ->
                            val text = goalSnap.child("text").getValue(String::class.java) ?: ""
                            val done = goalSnap.child("done").getValue(Boolean::class.java) ?: false
                            if (text.isNotBlank()) GoalModel(text, done) else null
                        }
                        date to JournalModel(mood, gratitude, journalText, goalsList)
                    } else null
                }.toMap()
                callback(entries, true, "Fetched")
            }
            .addOnFailureListener { callback(emptyMap(), false, "Could not load: ${it.message}") }
    }
}