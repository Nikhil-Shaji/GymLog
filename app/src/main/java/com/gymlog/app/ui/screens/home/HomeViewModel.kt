package com.gymlog.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.dao.ScheduleWithRoutine
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import com.gymlog.app.data.preferences.UserPreferences
import com.gymlog.app.data.repository.RoutineRepository
import com.gymlog.app.data.repository.ScheduleRepository
import com.gymlog.app.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val activeSession: WorkoutSessionEntity? = null,
    val todayDayOfWeek: Int = 1, // 1 = Mon .. 7 = Sun
    val todaySchedule: ScheduleWithRoutine? = null,
    val weekSchedule: List<ScheduleWithRoutine> = emptyList(),
    val availableRoutines: List<RoutineEntity> = emptyList(),
    val userName: String? = null,
    val showDailyQuote: Boolean = true,
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val workoutRepository: WorkoutRepository,
    private val scheduleRepository: ScheduleRepository,
    private val routineRepository: RoutineRepository
) : ViewModel() {

    private val todayDayOfWeek: Int = LocalDate.now().dayOfWeek.value // 1 (Mon) to 7 (Sun)

    val uiState: StateFlow<HomeUiState> = combine(
        workoutRepository.activeSession,
        scheduleRepository.fullSchedule,
        routineRepository.allRoutines,
        UserPreferences.userNameFlow,
        UserPreferences.showDailyQuoteFlow
    ) { activeSession, schedule, routines, userName, showQuote ->
        val todayEntry = schedule.firstOrNull { it.dayOfWeek == todayDayOfWeek }
            ?: ScheduleWithRoutine(todayDayOfWeek, null, null)

        HomeUiState(
            activeSession = activeSession,
            todayDayOfWeek = todayDayOfWeek,
            todaySchedule = todayEntry,
            weekSchedule = schedule,
            availableRoutines = routines,
            userName = userName,
            showDailyQuote = showQuote,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(todayDayOfWeek = todayDayOfWeek)
    )

    fun startWorkout(routineId: Long?, workoutName: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.startWorkout(routineId, workoutName)
            onStarted()
        }
    }

    fun assignRoutineToDay(dayOfWeek: Int, routineId: Long?) {
        viewModelScope.launch {
            scheduleRepository.setDayRoutine(dayOfWeek, routineId)
        }
    }

    companion object {
        fun provideFactory(
            workoutRepository: WorkoutRepository,
            scheduleRepository: ScheduleRepository,
            routineRepository: RoutineRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(
                        workoutRepository,
                        scheduleRepository,
                        routineRepository
                    ) as T
                }
            }
    }
}
