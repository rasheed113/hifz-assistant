package com.hifzassistant.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hifzassistant.app.data.local.entity.SabaqEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SabaqDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSabaq(sabaq: SabaqEntity): Long

    @Query("SELECT * FROM sabaq ORDER BY sabaqDate DESC, createdAt DESC")
    fun getAllSabaq(): Flow<List<SabaqEntity>>

    @Query("SELECT * FROM sabaq WHERE id = :id LIMIT 1")
    suspend fun getSabaqById(id: Long): SabaqEntity?

    @Query("SELECT * FROM sabaq WHERE sabaqDate = :date ORDER BY createdAt DESC")
    suspend fun getSabaqForDate(date: Long): List<SabaqEntity>

    @Update
    suspend fun updateSabaq(sabaq: SabaqEntity): Int

    @Delete
    suspend fun deleteSabaq(sabaq: SabaqEntity): Int

    @Query("DELETE FROM sabaq WHERE id = :id")
    suspend fun deleteSabaqById(id: Long): Int
}
