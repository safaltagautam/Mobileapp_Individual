package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.AdminDashboardModel

interface AdminDashboardRepo {

    fun getDashboardData(
        callback: (AdminDashboardModel?, String?) -> Unit
    )
}