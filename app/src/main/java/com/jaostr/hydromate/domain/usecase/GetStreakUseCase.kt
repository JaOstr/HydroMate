package com.jaostr.hydromate.domain.usecase

import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

/**
 * Calculates the current consecutive-day streak of meeting the daily goal.
 */
class GetStreakUseCase @Inject constructor(
    private val repository: WaterIntakeRepository
) {
    operator fun invoke(dailyGoalMl: Int): Flow<Int> {
        return repository.getCurrentStreak(LocalDate.now(), dailyGoalMl)
    }
}
