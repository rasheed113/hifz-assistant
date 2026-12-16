package com.hifzassistant.app.data.repository

import com.hifzassistant.app.data.local.dao.SabaqDao
import com.hifzassistant.app.data.local.entity.SabaqEntity
import com.hifzassistant.app.domain.repository.SabaqRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SabaqRepositoryImpl @Inject constructor(
    private val sabaqDao: SabaqDao
) : SabaqRepository {

    override fun observeAllSabaq(): Flow<List<SabaqEntity>> =
        sabaqDao.getAllSabaq()

    override suspend fun getSabaqById(id: Long): SabaqEntity? =
        sabaqDao.getSabaqById(id)

    override suspend fun getSabaqForDate(date: Long): List<SabaqEntity> =
        sabaqDao.getSabaqForDate(date)

    override suspend fun saveSabaq(sabaq: SabaqEntity): Long =
        sabaqDao.insertSabaq(sabaq)

    override suspend fun updateSabaq(sabaq: SabaqEntity): Boolean =
        sabaqDao.updateSabaq(sabaq) > 0

    override suspend fun deleteSabaq(id: Long): Boolean =
        sabaqDao.deleteSabaqById(id) > 0
}
