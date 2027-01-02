package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.ProfileModel
import com.google.firebase.database.FirebaseDatabase

class ProfileRepoImpl : ProfileRepo {

    private val database = FirebaseDatabase.getInstance()
        .getReference("profiles")

    override fun getProfile(
        uid: String,
        callback: (ProfileModel?, String?) -> Unit
    ) {
        database.child(uid).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val profile = snapshot.getValue(ProfileModel::class.java)
                    callback(profile, null)
                } else {
                    callback(null, "Profile not found")
                }
            }
            .addOnFailureListener { exception ->
                callback(null, exception.message)
            }
    }

    override fun updateProfile(
        profile: ProfileModel,
        callback: (Boolean, String?) -> Unit
    ) {
        if (profile.uid.isBlank()) {
            callback(false, "User ID is missing")
            return
        }

        database.child(profile.uid)
            .setValue(profile)
            .addOnSuccessListener {
                callback(true, null)
            }
            .addOnFailureListener { exception ->
                callback(false, exception.message)
            }
    }
}