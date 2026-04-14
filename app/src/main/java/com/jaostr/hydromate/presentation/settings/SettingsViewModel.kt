package com.jaostr.hydromate.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaostr.hydromate.domain.model.UserPreferences
import com.jaostr.hydromate.domain.usecase.GetUserPreferencesUseCase
import com.jaostr.hydromate.domain.usecase.UpdateUserPreferencesUseCase
import com.jaostr.hydromate.data.local.db.WaterIntakeDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val updateUserPreferencesUseCase: UpdateUserPreferencesUseCase,
    private val waterIntakeDao: WaterIntakeDao
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = getUserPreferencesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    fun updateDailyGoal(goalMl: Int) {
        viewModelScope.launch {
            updateUserPreferencesUseCase.updateDailyGoal(goalMl)
        }
    }

    fun updateDefaultIntake(amountMl: Int) {
        viewModelScope.launch {
            updateUserPreferencesUseCase.updateDefaultIntake(amountMl)
        }
    }

    fun updateRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            updateUserPreferencesUseCase.updateRemindersEnabled(enabled)
        }
    }

    fun updateReminderInterval(minutes: Int) {
        viewModelScope.launch {
            updateUserPreferencesUseCase.updateReminderInterval(minutes)
        }
    }

    fun updateQuietHours(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        viewModelScope.launch {
            updateUserPreferencesUseCase.updateQuietHours(startHour, startMinute, endHour, endMinute)
        }
    }

    fun updateUseMilliliters(useMilliliters: Boolean) {
        viewModelScope.launch {
            updateUserPreferencesUseCase.updateUseMilliliters(useMilliliters)
        }
    }

    fun resetTodayData() {
        viewModelScope.launch {
            waterIntakeDao.deleteAllForDate(LocalDate.now().toString())
        }
    }
}
