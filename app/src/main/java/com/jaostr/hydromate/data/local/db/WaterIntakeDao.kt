package com.jaostr.hydromate.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jaostr.hydromate.data.local.db.entity.WaterIntakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {

    @Query("SELECT * FROM water_intake WHERE date = :date ORDER BY timestamp DESC")
    fun getIntakesForDate(date: String): Flow<List<WaterIntakeEntity>>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_intake WHERE date = :date")
    fun getTotalForDate(date: String): Flow<Int>

    @Query("""
        SELECT date, SUM(amountMl) as totalMl, COUNT(*) as entryCount
        FROM water_intake
        WHERE date BETWEEN :startDate AND :endDate
        GROUP BY date
        ORDER BY date ASC
    """)
    fun getDailyTotals(startDate: String, endDate: String): Flow<List<DailyTotalRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WaterIntakeEntity): Long

    @Query("DELETE FROM water_intake WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM water_intake WHERE id = :id")
    suspend fun getById(id: Long): WaterIntakeEntity?

    @Query("""
        SELECT date, SUM(amountMl) as totalMl, COUNT(*) as entryCount
        FROM water_intake
        WHERE date <= :today
        GROUP BY date
        ORDER BY date DESC
    """)
    fun getAllDailyTotals(today: String): Flow<List<DailyTotalRow>>

    @Query("DELETE FROM water_intake WHERE date = :date")
    suspend fun deleteAllForDate(date: String)
}

data class DailyTotalRow(
    val date: String,
    val totalMl: Int,
    val entryCount: Int
)
