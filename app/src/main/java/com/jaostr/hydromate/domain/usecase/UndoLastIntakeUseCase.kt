package com.jaostr.hydromate.domain.usecase

import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
import javax.inject.Inject

/**
 * Deletes a previously added intake entry by ID (undo support).
 */
class UndoLastIntakeUseCase @Inject constructor(
    private val repository: WaterIntakeRepository
) {
    suspend operator fun invoke(intakeId: Long) {
        repository.deleteIntake(intakeId)
    }
}
