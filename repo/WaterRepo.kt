package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.WaterModel

interface WaterRepo {
    fun newLogId(userId: String, date: String): String
    fun saveLog(userId: String, date: String, model: WaterModel, callback: (Boolean, String) -> Unit)
    fun getLogs(userId: String, date: String, callback: (List<WaterModel>, Boolean, String) -> Unit)
    fun deleteLog(userId: String, date: String, logId: String, callback: (Boolean, String) -> Unit)
}