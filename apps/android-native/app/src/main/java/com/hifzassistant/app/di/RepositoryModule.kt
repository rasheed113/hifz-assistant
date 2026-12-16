package com.hifzassistant.app.di

import com.hifzassistant.app.data.repository.SabaqRepositoryImpl
import com.hifzassistant.app.domain.repository.SabaqRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSabaqRepository(
        implementation: SabaqRepositoryImpl
    ): SabaqRepository
}
