package com.hifzassistant.app.domain.repository

import com.hifzassistant.app.data.local.entity.SabaqEntity
import kotlinx.coroutines.flow.Flow

interface SabaqRepository {
    fun observeAllSabaq(): Flow<List<SabaqEntity>>
    suspend fun getSabaqById(id: Long): SabaqEntity?
    suspend fun getSabaqForDate(date: Long): List<SabaqEntity>
    suspend fun saveSabaq(sabaq: SabaqEntity): Long
    suspend fun updateSabaq(sabaq: SabaqEntity): Boolean
    suspend fun deleteSabaq(id: Long): Boolean
}
