package com.jaostr.hydromate.di

import com.jaostr.hydromate.data.repository.UserPreferencesRepositoryImpl
import com.jaostr.hydromate.data.repository.WaterIntakeRepositoryImpl
import com.jaostr.hydromate.domain.repository.UserPreferencesRepository
import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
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
    abstract fun bindWaterIntakeRepository(
        impl: WaterIntakeRepositoryImpl
    ): WaterIntakeRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
