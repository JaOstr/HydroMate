package com.jaostr.hydromate.domain.usecase

import com.jaostr.hydromate.domain.model.DailyStats
import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

/**
 * Retrieves daily intake stats for the past 7 days (including today).
 */
class GetWeeklyStatsUseCase @Inject constructor(
    private val repository: WaterIntakeRepository
) {
    operator fun invoke(dailyGoalMl: Int): Flow<List<DailyStats>> {
        val today = LocalDate.now()
        val weekAgo = today.minusDays(6)
        return repository.getDailyStatsForRange(weekAgo, today)
    }
}
