package com.example.mindspaceindividual.repo

import com.example.mindspaceindividual.model.JournalModel

interface JournalRepo {
    fun saveJournal(userId: String, date: String, model: JournalModel, callback: (Boolean, String) -> Unit)
    fun getJournal(userId: String, date: String, callback: (JournalModel?, Boolean, String) -> Unit)
    fun getAllJournals(userId: String, callback: (Map<String, JournalModel>, Boolean, String) -> Unit)
}