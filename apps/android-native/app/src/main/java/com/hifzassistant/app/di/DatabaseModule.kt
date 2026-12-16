package com.hifzassistant.app.di

import android.content.Context
import androidx.room.Room
import com.hifzassistant.app.data.local.dao.SabaqDao
import com.hifzassistant.app.data.local.dao.SabqiDao
import com.hifzassistant.app.data.local.database.DatabaseMigrations
import com.hifzassistant.app.data.local.database.HifzDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideHifzDatabase(
        @ApplicationContext context: Context
    ): HifzDatabase =
        Room.databaseBuilder(
            context,
            HifzDatabase::class.java,
            "hifz_assistant.db"
        )
            .addMigrations(DatabaseMigrations.MIGRATION_1_2)
            .build()

    @Provides
    fun provideSabaqDao(database: HifzDatabase): SabaqDao =
        database.sabaqDao()

    @Provides
    fun provideSabqiDao(database: HifzDatabase): SabqiDao =
        database.sabqiDao()
}
