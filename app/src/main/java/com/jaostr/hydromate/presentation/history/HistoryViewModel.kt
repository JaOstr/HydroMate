package com.jaostr.hydromate.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaostr.hydromate.domain.model.DailyStats
import com.jaostr.hydromate.domain.model.UserPreferences
import com.jaostr.hydromate.domain.usecase.GetStreakUseCase
import com.jaostr.hydromate.domain.usecase.GetUserPreferencesUseCase
import com.jaostr.hydromate.domain.usecase.GetWeeklyStatsUseCase
import com.jaostr.hydromate.domain.repository.WaterIntakeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class HistoryUiState(
    val weeklyStats: List<DailyStats> = emptyList(),
    val monthlyStats: Map<LocalDate, DailyStats> = emptyMap(),
    val preferences: UserPreferences = UserPreferences(),
    val weeklyAverage: Int = 0,
    val bestStreak: Int = 0,
    val currentStreak: Int = 0,
    val currentMonth: YearMonth = YearMonth.now()
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getWeeklyStatsUseCase: GetWeeklyStatsUseCase,
    private val getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val getStreakUseCase: GetStreakUseCase,
    private val waterIntakeRepository: WaterIntakeRepository
) : ViewModel() {

    private val currentMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<HistoryUiState> = getUserPreferencesUseCase().flatMapLatest { prefs ->
        val goalMl = prefs.dailyGoalMl

        combine(
            getWeeklyStatsUseCase(goalMl),
            getMonthlyStats(currentMonth.value),
            getStreakUseCase(goalMl),
            currentMonth
        ) { weekly, monthly, streak, month ->
            val weeklyWithGoal = weekly.map { it.copy(goalMl = goalMl) }
            val monthlyMap = monthly.associateBy { it.date }
            val avg = if (weeklyWithGoal.isNotEmpty()) {
                weeklyWithGoal.sumOf { it.totalMl } / weeklyWithGoal.size
            } else 0

            HistoryUiState(
                weeklyStats = weeklyWithGoal,
                monthlyStats = monthlyMap,
                preferences = prefs,
                weeklyAverage = avg,
                currentStreak = streak,
                bestStreak = streak, // Simplified: using current streak
                currentMonth = month
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    private fun getMonthlyStats(month: YearMonth) =
        waterIntakeRepository.getDailyStatsForRange(
            month.atDay(1),
            month.atEndOfMonth()
        )
}
