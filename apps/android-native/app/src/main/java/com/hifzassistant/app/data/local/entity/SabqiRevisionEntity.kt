package com.hifzassistant.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sabqi_revisions",
    indices = [
        Index(value = ["sabaqId"]),
        Index(value = ["revisionDate"]),
        Index(value = ["sabaqDate"])
    ]
)
data class SabqiRevisionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sabaqId: Long,
    val surahNumber: Int,
    val ayahFrom: Int,
    val ayahTo: Int,
    // Original Sabaq date stored as LocalDate.toEpochDay().
    val sabaqDate: Long,
    // Revision calendar day stored as LocalDate.toEpochDay().
    val revisionDate: Long,
    // Exact revision timestamp stored as Unix epoch milliseconds.
    val revisedAt: Long,
    // Record creation timestamp stored as Unix epoch milliseconds.
    val createdAt: Long
)
