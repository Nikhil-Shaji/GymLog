package com.gymlog.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.dao.CompletedSessionSummary
import com.gymlog.app.data.preferences.UserPreferences
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.data.repository.WorkoutRepository
import com.gymlog.app.domain.calculations.ActivityMath
import com.gymlog.app.domain.model.WeightUnit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class HistoryUiState(
    val sessions: List<CompletedSessionSummary> = emptyList(),
    val weightUnit: WeightUnit = WeightUnit.KG,
    val weeklyCompletedSets: Int = 0,
    val weeklySetTarget: Int = UserPreferences.DEFAULT_WEEKLY_SET_TARGET,
    val currentMonth: YearMonth = YearMonth.now(),
    val monthWorkouts: Map<LocalDate, Long> = emptyMap(),
    val isLoading: Boolean = true
)

private data class BaseHistoryState(
    val sessions: List<CompletedSessionSummary>,
    val weightUnit: WeightUnit
)

private data class ActivityHistoryState(
    val completedSets: Int,
    val target: Int,
    val ym: YearMonth,
    val workouts: Map<LocalDate, Long>
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val workoutRepository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    private val today = LocalDate.now()
    private val weekRange = ActivityMath.getWeekRangeMillis(today)
    private val weeklyCompletedSetsFlow = workoutRepository.getCompletedSetsCountInRange(weekRange.first, weekRange.second)

    private val monthWorkoutsFlow = _currentMonth.flatMapLatest { ym ->
        val (start, end) = ActivityMath.getMonthRangeMillis(ym)
        workoutRepository.getCompletedSessionsInRange(start, end).map { sessions ->
            sessions.associate { session ->
                Instant.ofEpochMilli(session.startTimeMillis).atZone(ZoneId.systemDefault()).toLocalDate() to session.id
            }
        }
    }

    private val baseFlow = combine(
        workoutRepository.completedSessions,
        settingsRepository.settings
    ) { sessions, settings ->
        BaseHistoryState(
            sessions = sessions,
            weightUnit = WeightUnit.fromString(settings.weightUnit)
        )
    }

    private val activityFlow = combine(
        weeklyCompletedSetsFlow,
        UserPreferences.weeklySetTargetFlow,
        _currentMonth,
        monthWorkoutsFlow
    ) { sets, target, ym, workouts ->
        ActivityHistoryState(sets, target, ym, workouts)
    }

    val uiState: StateFlow<HistoryUiState> = combine(baseFlow, activityFlow) { base, act ->
        HistoryUiState(
            sessions = base.sessions,
            weightUnit = base.weightUnit,
            weeklyCompletedSets = act.completedSets,
            weeklySetTarget = act.target,
            currentMonth = act.ym,
            monthWorkouts = act.workouts,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            workoutRepository.deleteCompletedWorkout(sessionId)
        }
    }

    companion object {
        fun provideFactory(
            workoutRepository: WorkoutRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HistoryViewModel(workoutRepository, settingsRepository) as T
                }
            }
    }
}
