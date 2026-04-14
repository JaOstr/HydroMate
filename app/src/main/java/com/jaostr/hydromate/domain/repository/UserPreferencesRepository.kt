package com.jaostr.hydromate.domain.repository

import com.jaostr.hydromate.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Contract for user preferences persistence.
 */
interface UserPreferencesRepository {

    val preferences: Flow<UserPreferences>

    suspend fun updateDailyGoal(goalMl: Int)

    suspend fun updateDefaultIntake(amountMl: Int)

    suspend fun updateRemindersEnabled(enabled: Boolean)

    suspend fun updateReminderInterval(minutes: Int)

    suspend fun updateQuietHours(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int)

    suspend fun updateUseMilliliters(useMilliliters: Boolean)
}
