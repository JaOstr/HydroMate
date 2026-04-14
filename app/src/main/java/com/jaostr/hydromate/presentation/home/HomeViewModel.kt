package com.jaostr.hydromate.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaostr.hydromate.domain.model.UserPreferences
import com.jaostr.hydromate.domain.model.WaterIntake
import com.jaostr.hydromate.domain.usecase.AddWaterIntakeUseCase
import com.jaostr.hydromate.domain.usecase.GetStreakUseCase
import com.jaostr.hydromate.domain.usecase.GetTodayIntakeUseCase
import com.jaostr.hydromate.domain.usecase.GetUserPreferencesUseCase
import com.jaostr.hydromate.domain.usecase.UndoLastIntakeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val todayIntakes: List<WaterIntake> = emptyList(),
    val totalMl: Int = 0,
    val preferences: UserPreferences = UserPreferences(),
    val streak: Int = 0,
    val motivationalMessage: String = "Let's start hydrating!"
)

sealed class HomeEvent {
    data class ShowUndo(val intakeId: Long, val amountMl: Int) : HomeEvent()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val addWaterIntakeUseCase: AddWaterIntakeUseCase,
    private val getTodayIntakeUseCase: GetTodayIntakeUseCase,
    private val undoLastIntakeUseCase: UndoLastIntakeUseCase,
    private val getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val getStreakUseCase: GetStreakUseCase
) : ViewModel() {

    private val _events = MutableSharedFlow<HomeEvent>()
    val events = _events.asSharedFlow()

    private val preferencesFlow = getUserPreferencesUseCase()
    private val todayIntakesFlow = getTodayIntakeUseCase()

    val uiState: StateFlow<HomeUiState> = combine(
        todayIntakesFlow,
        preferencesFlow
    ) { intakes, prefs ->
        Triple(intakes, prefs, prefs.dailyGoalMl)
    }.flatMapLatest { (intakes, prefs, goalMl) ->
        getStreakUseCase(goalMl).combine(
            MutableStateFlow(intakes to prefs)
        ) { streak, (intakeList, preferences) ->
            val total = intakeList.sumOf { it.amountMl }
            HomeUiState(
                todayIntakes = intakeList,
                totalMl = total,
                preferences = preferences,
                streak = streak,
                motivationalMessage = getMotivationalMessage(total, preferences.dailyGoalMl)
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            val id = addWaterIntakeUseCase(amountMl)
            _events.emit(HomeEvent.ShowUndo(id, amountMl))
        }
    }

    fun addDefaultWater() {
        val defaultAmount = uiState.value.preferences.defaultIntakeMl
        addWater(defaultAmount)
    }

    fun undoIntake(intakeId: Long) {
        viewModelScope.launch {
            undoLastIntakeUseCase(intakeId)
        }
    }

    private fun getMotivationalMessage(currentMl: Int, goalMl: Int): String {
        if (goalMl <= 0) return "Set a daily goal in settings!"
        val percentage = (currentMl.toFloat() / goalMl * 100).toInt()
        return when {
            percentage >= 100 -> "Goal reached! Well done!"
            percentage >= 75 -> "Almost there! Just a bit more!"
            percentage >= 50 -> "Halfway there! You're doing great!"
            percentage >= 25 -> "Good start! Keep going!"
            currentMl > 0 -> "Nice first sip! Keep it up!"
            else -> "Let's start hydrating!"
        }
    }
}
