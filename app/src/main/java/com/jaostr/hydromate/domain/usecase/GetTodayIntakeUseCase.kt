package com.jaostr.hydromate.domain.usecase

import com.jaostr.hydromate.domain.model.WaterIntake
import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

/**
 * Retrieves all water intake entries for today as a reactive Flow.
 */
class GetTodayIntakeUseCase @Inject constructor(
    private val repository: WaterIntakeRepository
) {
    operator fun invoke(): Flow<List<WaterIntake>> {
        return repository.getIntakesForDate(LocalDate.now())
    }
}
