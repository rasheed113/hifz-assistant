package com.hifzassistant.app.domain.repository

import com.hifzassistant.app.domain.model.Sabaq
import kotlinx.coroutines.flow.Flow

interface SabaqRepository {
    fun observeAllSabaq(): Flow<List<Sabaq>>
    suspend fun getSabaqById(id: Long): Sabaq?
    suspend fun getSabaqForDate(date: Long): List<Sabaq>
    suspend fun saveSabaq(sabaq: Sabaq): Long
    suspend fun updateSabaq(sabaq: Sabaq): Boolean
    suspend fun deleteSabaq(id: Long): Boolean
}
