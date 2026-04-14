package com.jaostr.hydromate.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jaostr.hydromate.data.local.db.entity.WaterIntakeEntity

@Database(
    entities = [WaterIntakeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HydroMateDatabase : RoomDatabase() {
    abstract fun waterIntakeDao(): WaterIntakeDao
}
