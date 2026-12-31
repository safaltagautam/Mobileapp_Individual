package com.example.mindspaceindividual.repo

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
            .addOnSuccessListener {
                val model = it.getValue(JournalModel::class.java) ?: JournalModel()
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
                val entries = data.children.mapNotNull {
                    val date = it.key
                    val model = it.getValue(JournalModel::class.java)
                    if (date != null && model != null) date to model else null
                }.toMap()
                callback(entries, true, "Fetched")
            }
            .addOnFailureListener { callback(emptyMap(), false, "Could not load: ${it.message}") }
    }
}