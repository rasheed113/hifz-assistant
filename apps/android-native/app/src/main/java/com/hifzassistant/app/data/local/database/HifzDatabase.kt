package com.hifzassistant.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hifzassistant.app.data.local.dao.SabaqDao
import com.hifzassistant.app.data.local.dao.SabqiDao
import com.hifzassistant.app.data.local.entity.SabaqEntity
import com.hifzassistant.app.data.local.entity.SabqiRevisionEntity

@Database(
    entities = [SabaqEntity::class, SabqiRevisionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class HifzDatabase : RoomDatabase() {
    abstract fun sabaqDao(): SabaqDao
    abstract fun sabqiDao(): SabqiDao
}
