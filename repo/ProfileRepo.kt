package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.ProfileModel

interface ProfileRepo {

    fun getProfile(
        uid: String,
        callback: (ProfileModel?, String?) -> Unit
    )

    fun updateProfile(
        profile: ProfileModel,
        callback: (Boolean, String?) -> Unit
    )
}