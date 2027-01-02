package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.AdminDashboardModel
import com.example.mindspaceindividual.model.RecentSignupModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AdminDashboardRepoImpl : AdminDashboardRepo {

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    override fun getDashboardData(
        callback: (AdminDashboardModel?, String?) -> Unit
    ) {
        val currentUser = auth.currentUser

        if (currentUser == null) {
            callback(null, "Please log in first")
            return
        }


        database.child("users")
            .child(currentUser.uid)
            .child("role")
            .get()
            .addOnSuccessListener { roleSnapshot ->

                val role = roleSnapshot.getValue(String::class.java)

                if (role != "admin") {
                    callback(null, "Admin access required")
                    return@addOnSuccessListener
                }

                loadUsers(callback)
            }
            .addOnFailureListener { exception ->
                callback(null, exception.localizedMessage)
            }
    }

    private fun loadUsers(
        callback: (AdminDashboardModel?, String?) -> Unit
    ) {
        database.child("users")
            .get()
            .addOnSuccessListener { snapshot ->

                val users = snapshot.children
                    .filter { userSnapshot ->
                        userSnapshot.child("role")
                            .getValue(String::class.java) != "admin"
                    }

                val recentSignups = users.map { userSnapshot ->

                    RecentSignupModel(
                        uid = userSnapshot.key ?: "",
                        name = userSnapshot.child("name")
                            .getValue(String::class.java) ?: "",
                        email = userSnapshot.child("email")
                            .getValue(String::class.java) ?: "",
                        registeredAt = userSnapshot.child("registeredAt")
                            .getValue(Long::class.java) ?: 0L
                    )
                }
                    .filter { it.registeredAt > 0L }
                    .sortedByDescending { it.registeredAt }
                    .take(4)

                val dashboard = AdminDashboardModel(
                    totalUsers = users.size,
                    activeThisWeek = 0,
                    entriesThisWeek = 0,
                    averageMood = 0.0,
                    recentSignups = recentSignups
                )

                callback(dashboard, null)
            }
            .addOnFailureListener { exception ->
                callback(
                    null,
                    exception.localizedMessage
                        ?: "Failed to load dashboard"
                )
            }
    }
}