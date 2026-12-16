package com.hifzassistant.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hifzassistant.app.data.local.entity.SabaqEntity
import com.hifzassistant.app.data.local.model.SabaqWithRevisionStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SabaqDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSabaq(sabaq: SabaqEntity): Long

    @Query(
        """
        SELECT
            sabaq.*,
            CASE
                WHEN EXISTS (
                    SELECT 1
                    FROM sabqi_revisions
                    WHERE sabqi_revisions.sabaqId = sabaq.id
                ) THEN 'Revised'
                ELSE 'Pending'
            END AS revisionStatus
        FROM sabaq
        WHERE sabaq.sabaqDate BETWEEN
            (
                CAST(
                    julianday(date('now', 'localtime')) - julianday('1970-01-01')
                    AS INTEGER
                ) - 6
            )
            AND CAST(
                julianday(date('now', 'localtime')) - julianday('1970-01-01')
                AS INTEGER
            )
        ORDER BY sabaq.sabaqDate DESC, sabaq.createdAt DESC
        """
    )
    fun getSabaqForLast7DaysWithRevisionStatus(): Flow<List<SabaqWithRevisionStatus>>

    @Query("SELECT * FROM sabaq ORDER BY sabaqDate DESC, createdAt DESC")
    fun getAllSabaq(): Flow<List<SabaqEntity>>

    @Query(
        """
        SELECT
            sabaq.*,
            CASE
                WHEN EXISTS (
                    SELECT 1
                    FROM sabqi_revisions
                    WHERE sabqi_revisions.sabaqId = sabaq.id
                ) THEN 'Revised'
                ELSE 'Pending'
            END AS revisionStatus
        FROM sabaq
        ORDER BY sabaq.sabaqDate DESC, sabaq.createdAt DESC
        """
    )
    fun getAllSabaqWithRevisionStatus(): Flow<List<SabaqWithRevisionStatus>>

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
