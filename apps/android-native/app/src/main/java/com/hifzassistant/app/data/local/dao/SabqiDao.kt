package com.hifzassistant.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hifzassistant.app.data.local.entity.SabqiRevisionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SabqiDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRevision(revision: SabqiRevisionEntity): Long

    @Query(
        """
        SELECT * FROM sabqi_revisions
        WHERE sabaqId = :sabaqId
        ORDER BY revisionDate DESC, revisedAt DESC, id DESC
        """
    )
    suspend fun getRevisionsForSabaq(sabaqId: Long): List<SabqiRevisionEntity>

    @Query(
        """
        SELECT * FROM sabqi_revisions
        WHERE revisionDate = :date
        ORDER BY revisedAt DESC, id DESC
        """
    )
    suspend fun getRevisionsByDate(date: Long): List<SabqiRevisionEntity>

    @Query(
        """
        SELECT * FROM sabqi_revisions
        ORDER BY revisionDate DESC, revisedAt DESC, id DESC
        """
    )
    fun getAllRevisions(): Flow<List<SabqiRevisionEntity>>
}
