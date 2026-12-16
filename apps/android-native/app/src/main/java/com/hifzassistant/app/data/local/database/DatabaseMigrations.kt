package com.hifzassistant.app.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sabqi_revisions` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `sabaqId` INTEGER NOT NULL,
                    `surahNumber` INTEGER NOT NULL,
                    `ayahFrom` INTEGER NOT NULL,
                    `ayahTo` INTEGER NOT NULL,
                    `sabaqDate` INTEGER NOT NULL,
                    `revisionDate` INTEGER NOT NULL,
                    `revisedAt` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_sabqi_revisions_sabaqId` ON `sabqi_revisions` (`sabaqId`)"
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_sabqi_revisions_revisionDate` ON `sabqi_revisions` (`revisionDate`)"
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_sabqi_revisions_sabaqDate` ON `sabqi_revisions` (`sabaqDate`)"
            )
        }
    }
}
