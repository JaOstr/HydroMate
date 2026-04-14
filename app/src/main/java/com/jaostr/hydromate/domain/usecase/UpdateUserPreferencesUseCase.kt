package com.jaostr.hydromate.domain.usecase

import com.jaostr.hydromate.domain.repository.UserPreferencesRepository
import javax.inject.Inject

/**
 * Provides fine-grained preference update operations.
 * Each method delegates to the repository for DataStore persistence.
 */
class UpdateUserPreferencesUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend fun updateDailyGoal(goalMl: Int) = repository.updateDailyGoal(goalMl)

    suspend fun updateDefaultIntake(amountMl: Int) = repository.updateDefaultIntake(amountMl)

    suspend fun updateRemindersEnabled(enabled: Boolean) = repository.updateRemindersEnabled(enabled)

    suspend fun updateReminderInterval(minutes: Int) = repository.updateReminderInterval(minutes)

    suspend fun updateQuietHours(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) =
        repository.updateQuietHours(startHour, startMinute, endHour, endMinute)

    suspend fun updateUseMilliliters(useMilliliters: Boolean) =
        repository.updateUseMilliliters(useMilliliters)
}
