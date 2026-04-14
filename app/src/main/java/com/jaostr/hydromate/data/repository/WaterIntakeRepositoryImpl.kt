package com.jaostr.hydromate.data.repository

import com.jaostr.hydromate.data.local.db.WaterIntakeDao
import com.jaostr.hydromate.data.local.db.entity.WaterIntakeEntity
import com.jaostr.hydromate.domain.model.DailyStats
import com.jaostr.hydromate.domain.model.WaterIntake
import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaterIntakeRepositoryImpl @Inject constructor(
    private val dao: WaterIntakeDao
) : WaterIntakeRepository {

    override fun getIntakesForDate(date: LocalDate): Flow<List<WaterIntake>> {
        return dao.getIntakesForDate(date.toString()).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTotalForDate(date: LocalDate): Flow<Int> {
        return dao.getTotalForDate(date.toString())
    }

    override fun getDailyStatsForRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<DailyStats>> {
        return dao.getDailyTotals(startDate.toString(), endDate.toString()).map { rows ->
            // Fill in missing days with zero totals
            val rowMap = rows.associateBy { it.date }
            val days = mutableListOf<DailyStats>()
            var current = startDate
            while (!current.isAfter(endDate)) {
                val row = rowMap[current.toString()]
                days.add(
                    DailyStats(
                        date = current,
                        totalMl = row?.totalMl ?: 0,
                        goalMl = 0, // Goal is set by the caller/ViewModel
                        entryCount = row?.entryCount ?: 0
                    )
                )
                current = current.plusDays(1)
            }
            days
        }
    }

    override suspend fun addIntake(intake: WaterIntake): Long {
        return dao.insert(WaterIntakeEntity.fromDomain(intake))
    }

    override suspend fun deleteIntake(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun getIntakeById(id: Long): WaterIntake? {
        return dao.getById(id)?.toDomain()
    }

    override fun getCurrentStreak(today: LocalDate, dailyGoalMl: Int): Flow<Int> {
        return dao.getAllDailyTotals(today.toString()).map { rows ->
            val totalsMap = rows.associate { LocalDate.parse(it.date) to it.totalMl }
            var streak = 0
            var checkDate = today
            // If today's goal isn't met yet, start checking from yesterday
            val todayTotal = totalsMap[today] ?: 0
            if (todayTotal < dailyGoalMl) {
                checkDate = today.minusDays(1)
            }
            while (true) {
                val total = totalsMap[checkDate] ?: 0
                if (total >= dailyGoalMl) {
                    streak++
                    checkDate = checkDate.minusDays(1)
                } else {
                    break
                }
            }
            streak
        }
    }
}
