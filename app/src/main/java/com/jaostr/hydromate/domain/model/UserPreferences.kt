package com.jaostr.hydromate.domain.model

import java.time.LocalTime

/**
 * User preferences for daily goal, default intake, reminders, and display units.
 */
data class UserPreferences(
    val dailyGoalMl: Int = 2500,
    val defaultIntakeMl: Int = 250,
    val remindersEnabled: Boolean = true,
    val reminderIntervalMinutes: Int = 60,
    val quietHoursStart: LocalTime = LocalTime.of(22, 0),
    val quietHoursEnd: LocalTime = LocalTime.of(8, 0),
    val useMilliliters: Boolean = true
)
