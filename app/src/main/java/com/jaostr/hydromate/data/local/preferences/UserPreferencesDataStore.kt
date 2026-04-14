package com.jaostr.hydromate.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jaostr.hydromate.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    private val context: Context
) {
    private object Keys {
        val DAILY_GOAL_ML = intPreferencesKey("daily_goal_ml")
        val DEFAULT_INTAKE_ML = intPreferencesKey("default_intake_ml")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_INTERVAL_MIN = intPreferencesKey("reminder_interval_min")
        val QUIET_START_HOUR = intPreferencesKey("quiet_start_hour")
        val QUIET_START_MINUTE = intPreferencesKey("quiet_start_minute")
        val QUIET_END_HOUR = intPreferencesKey("quiet_end_hour")
        val QUIET_END_MINUTE = intPreferencesKey("quiet_end_minute")
        val USE_MILLILITERS = booleanPreferencesKey("use_milliliters")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            dailyGoalMl = prefs[Keys.DAILY_GOAL_ML] ?: 2500,
            defaultIntakeMl = prefs[Keys.DEFAULT_INTAKE_ML] ?: 250,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            reminderIntervalMinutes = prefs[Keys.REMINDER_INTERVAL_MIN] ?: 60,
            quietHoursStart = LocalTime.of(
                prefs[Keys.QUIET_START_HOUR] ?: 22,
                prefs[Keys.QUIET_START_MINUTE] ?: 0
            ),
            quietHoursEnd = LocalTime.of(
                prefs[Keys.QUIET_END_HOUR] ?: 8,
                prefs[Keys.QUIET_END_MINUTE] ?: 0
            ),
            useMilliliters = prefs[Keys.USE_MILLILITERS] ?: true
        )
    }

    suspend fun updateDailyGoal(goalMl: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_ML] = goalMl }
    }

    suspend fun updateDefaultIntake(amountMl: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_INTAKE_ML] = amountMl }
    }

    suspend fun updateRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun updateReminderInterval(minutes: Int) {
        context.dataStore.edit { it[Keys.REMINDER_INTERVAL_MIN] = minutes }
    }

    suspend fun updateQuietHours(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.QUIET_START_HOUR] = startHour
            prefs[Keys.QUIET_START_MINUTE] = startMinute
            prefs[Keys.QUIET_END_HOUR] = endHour
            prefs[Keys.QUIET_END_MINUTE] = endMinute
        }
    }

    suspend fun updateUseMilliliters(useMilliliters: Boolean) {
        context.dataStore.edit { it[Keys.USE_MILLILITERS] = useMilliliters }
    }
}
