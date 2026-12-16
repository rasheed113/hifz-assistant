package com.hifzassistant.app.data.local.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    @Test
    fun migrateV1ToV2_preservesExistingSabaqRecordsAndCreatesSabqiSchema() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "migration-safety-test.db"
        context.deleteDatabase(databaseName)

        val databaseFile = context.getDatabasePath(databaseName)
        databaseFile.parentFile?.mkdirs()

        val legacyDatabase = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        try {
            legacyDatabase.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sabaq` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `surahNumber` INTEGER NOT NULL,
                    `ayahFrom` INTEGER NOT NULL,
                    `ayahTo` INTEGER NOT NULL,
                    `sabaqDate` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            legacyDatabase.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_sabaq_sabaqDate` ON `sabaq` (`sabaqDate`)"
            )
            legacyDatabase.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_sabaq_surahNumber_ayahFrom_ayahTo` ON `sabaq` (`surahNumber`, `ayahFrom`, `ayahTo`)"
            )
            legacyDatabase.execSQL(
                "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)"
            )
            legacyDatabase.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES (42, 'legacy-v1-test-fixture')"
            )

            legacyDatabase.execSQL(
                """
                INSERT INTO sabaq
                    (id, surahNumber, ayahFrom, ayahTo, sabaqDate, createdAt, updatedAt)
                VALUES
                    (1, 2, 1, 27, 20708, 1797400000000, 1797400000000),
                    (2, 9, 1, 32, 20709, 1797486400000, 1797486400000)
                """.trimIndent()
            )
            legacyDatabase.version = 1
        } finally {
            legacyDatabase.close()
        }

        val migratedDatabase = Room.databaseBuilder(
            context,
            HifzDatabase::class.java,
            databaseName
        )
            .addMigrations(DatabaseMigrations.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        try {
            val database = migratedDatabase.openHelper.writableDatabase

            assertEquals(2, database.query("PRAGMA user_version").use { cursor ->
                assertTrue(cursor.moveToFirst())
                cursor.getInt(0)
            })

            val records = mutableListOf<List<Long>>()
            database.query(
                """
                SELECT id, surahNumber, ayahFrom, ayahTo, sabaqDate, createdAt, updatedAt
                FROM sabaq
                ORDER BY id
                """.trimIndent()
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    records += (0 until cursor.columnCount).map(cursor::getLong)
                }
            }

            assertEquals(
                listOf(
                    listOf(1L, 2L, 1L, 27L, 20708L, 1797400000000L, 1797400000000L),
                    listOf(2L, 9L, 1L, 32L, 20709L, 1797486400000L, 1797486400000L)
                ),
                records
            )

            val tables = mutableSetOf<String>()
            database.query(
                "SELECT name FROM sqlite_master WHERE type = 'table'"
            ).use { cursor ->
                while (cursor.moveToNext()) tables += cursor.getString(0)
            }
            assertTrue("sabqi_revisions table was not created", "sabqi_revisions" in tables)

            val revisionColumns = mutableSetOf<String>()
            database.query("PRAGMA table_info(sabqi_revisions)").use { cursor ->
                while (cursor.moveToNext()) revisionColumns += cursor.getString(1)
            }
            assertEquals(
                setOf(
                    "id", "sabaqId", "surahNumber", "ayahFrom", "ayahTo",
                    "sabaqDate", "revisionDate", "revisedAt", "createdAt"
                ),
                revisionColumns
            )

            val revisionIndexes = mutableSetOf<String>()
            database.query(
                "SELECT name FROM sqlite_master WHERE type = 'index' AND tbl_name = 'sabqi_revisions'"
            ).use { cursor ->
                while (cursor.moveToNext()) revisionIndexes += cursor.getString(0)
            }
            assertEquals(
                setOf(
                    "index_sabqi_revisions_sabaqId",
                    "index_sabqi_revisions_revisionDate",
                    "index_sabqi_revisions_sabaqDate"
                ),
                revisionIndexes
            )
        } finally {
            migratedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }
}
