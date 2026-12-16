package com.hifzassistant.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hifzassistant.app.data.local.dao.SabaqDao
import com.hifzassistant.app.data.local.entity.SabaqEntity

@Database(
    entities = [SabaqEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HifzDatabase : RoomDatabase() {
    abstract fun sabaqDao(): SabaqDao
}
