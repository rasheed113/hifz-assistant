package com.hifzassistant.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sabaq",
    indices = [
        Index(value = ["sabaqDate"]),
        Index(value = ["surahNumber", "ayahFrom", "ayahTo"])
    ]
)
data class SabaqEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val surahNumber: Int,
    val ayahFrom: Int,
    val ayahTo: Int,
    // Stored as a UTC-independent calendar day number (LocalDate.toEpochDay()).
    val sabaqDate: Long,
    // Audit timestamps stored as Unix epoch milliseconds.
    val createdAt: Long,
    val updatedAt: Long
)
