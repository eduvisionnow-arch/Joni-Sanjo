package com.example.data

import kotlinx.coroutines.flow.Flow

class CalculationRepository(private val dao: CalculationHistoryDao) {
    val allHistory: Flow<List<CalculationHistory>> = dao.getAllHistory()

    suspend fun insert(history: CalculationHistory) {
        dao.insertHistory(history)
    }

    suspend fun clearAll() {
        dao.clearAllHistory()
    }

    suspend fun deleteById(id: Int) {
        dao.deleteHistoryById(id)
    }
}
