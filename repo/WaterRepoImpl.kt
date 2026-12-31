package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.WaterModel
import com.google.firebase.database.FirebaseDatabase

class WaterRepoImpl : WaterRepo {

    private val waterRef =
        FirebaseDatabase.getInstance().getReference("water")

    override fun newLogId(userId: String, date: String): String =
        waterRef.child(userId).child(date).push().key ?: System.currentTimeMillis().toString()

    override fun saveLog(userId: String, date: String, model: WaterModel, callback: (Boolean, String) -> Unit) {
        waterRef.child(userId).child(date).child(model.id).setValue(model)
            .addOnSuccessListener { callback(true, "Water saved") }
            .addOnFailureListener { callback(false, "Not saved: ${it.message}") }
    }

    override fun getLogs(userId: String, date: String, callback: (List<WaterModel>, Boolean, String) -> Unit) {
        waterRef.child(userId).child(date).get()
            .addOnSuccessListener { data ->
                val list = data.children.mapNotNull { it.getValue(WaterModel::class.java) }
                callback(list, true, "Fetched")
            }
            .addOnFailureListener { callback(emptyList(), false, "Could not load: ${it.message}") }
    }

    override fun deleteLog(userId: String, date: String, logId: String, callback: (Boolean, String) -> Unit) {
        waterRef.child(userId).child(date).child(logId).removeValue()
            .addOnSuccessListener { callback(true, "Deleted") }
            .addOnFailureListener { callback(false, "Not deleted: ${it.message}") }
    }
}