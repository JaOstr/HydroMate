package com.jaostr.hydromate.di

import android.content.Context
import androidx.room.Room
import com.jaostr.hydromate.data.local.db.HydroMateDatabase
import com.jaostr.hydromate.data.local.db.WaterIntakeDao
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
    fun provideDatabase(@ApplicationContext context: Context): HydroMateDatabase {
        return Room.databaseBuilder(
            context,
            HydroMateDatabase::class.java,
            "hydromate_database"
        ).build()
    }

    @Provides
    fun provideWaterIntakeDao(database: HydroMateDatabase): WaterIntakeDao {
        return database.waterIntakeDao()
    }
}
