package com.jaostr.hydromate.data.repository

import com.jaostr.hydromate.data.local.preferences.UserPreferencesDataStore
import com.jaostr.hydromate.domain.model.UserPreferences
import com.jaostr.hydromate.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.preferences

    override suspend fun updateDailyGoal(goalMl: Int) = dataStore.updateDailyGoal(goalMl)

    override suspend fun updateDefaultIntake(amountMl: Int) = dataStore.updateDefaultIntake(amountMl)

    override suspend fun updateRemindersEnabled(enabled: Boolean) =
        dataStore.updateRemindersEnabled(enabled)

    override suspend fun updateReminderInterval(minutes: Int) =
        dataStore.updateReminderInterval(minutes)

    override suspend fun updateQuietHours(
        startHour: Int, startMinute: Int, endHour: Int, endMinute: Int
    ) = dataStore.updateQuietHours(startHour, startMinute, endHour, endMinute)

    override suspend fun updateUseMilliliters(useMilliliters: Boolean) =
        dataStore.updateUseMilliliters(useMilliliters)
}
