package com.jaostr.hydromate.domain.usecase

import com.jaostr.hydromate.domain.model.WaterIntake
import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
import javax.inject.Inject

/**
 * Logs a new water intake entry and returns the inserted ID for undo support.
 */
class AddWaterIntakeUseCase @Inject constructor(
    private val repository: WaterIntakeRepository
) {
    suspend operator fun invoke(amountMl: Int): Long {
        val intake = WaterIntake(amountMl = amountMl)
        return repository.addIntake(intake)
    }
}
