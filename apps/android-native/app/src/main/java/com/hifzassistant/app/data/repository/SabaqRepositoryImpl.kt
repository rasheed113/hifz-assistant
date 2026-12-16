package com.hifzassistant.app.data.repository

import com.hifzassistant.app.data.local.dao.SabaqDao
import com.hifzassistant.app.data.local.entity.SabaqEntity
import com.hifzassistant.app.domain.model.Sabaq
import com.hifzassistant.app.domain.repository.SabaqRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SabaqRepositoryImpl @Inject constructor(
    private val sabaqDao: SabaqDao
) : SabaqRepository {

    override fun observeAllSabaq(): Flow<List<Sabaq>> =
        sabaqDao.getAllSabaq().map { records -> records.map(SabaqEntity::toDomain) }

    override suspend fun getSabaqById(id: Long): Sabaq? =
        sabaqDao.getSabaqById(id)?.toDomain()

    override suspend fun getSabaqForDate(date: Long): List<Sabaq> =
        sabaqDao.getSabaqForDate(date).map(SabaqEntity::toDomain)

    override suspend fun saveSabaq(sabaq: Sabaq): Long =
        sabaqDao.insertSabaq(sabaq.toEntity())

    override suspend fun updateSabaq(sabaq: Sabaq): Boolean =
        sabaqDao.updateSabaq(sabaq.toEntity()) > 0

    override suspend fun deleteSabaq(id: Long): Boolean =
        sabaqDao.deleteSabaqById(id) > 0

    private fun SabaqEntity.toDomain() = Sabaq(
        id = id,
        surahNumber = surahNumber,
        ayahFrom = ayahFrom,
        ayahTo = ayahTo,
        sabaqDate = sabaqDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun Sabaq.toEntity() = SabaqEntity(
        id = id,
        surahNumber = surahNumber,
        ayahFrom = ayahFrom,
        ayahTo = ayahTo,
        sabaqDate = sabaqDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
