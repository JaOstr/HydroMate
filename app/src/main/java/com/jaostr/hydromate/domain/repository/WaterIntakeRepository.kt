package com.jaostr.hydromate.domain.repository

import com.jaostr.hydromate.domain.model.DailyStats
import com.jaostr.hydromate.domain.model.WaterIntake
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Contract for water intake data operations.
 */
interface WaterIntakeRepository {

    fun getIntakesForDate(date: LocalDate): Flow<List<WaterIntake>>

    fun getTotalForDate(date: LocalDate): Flow<Int>

    fun getDailyStatsForRange(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyStats>>

    suspend fun addIntake(intake: WaterIntake): Long

    suspend fun deleteIntake(id: Long)

    suspend fun getIntakeById(id: Long): WaterIntake?

    fun getCurrentStreak(today: LocalDate, dailyGoalMl: Int): Flow<Int>
}
