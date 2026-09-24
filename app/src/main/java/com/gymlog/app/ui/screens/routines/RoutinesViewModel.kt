package com.gymlog.app.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.dao.RoutineWithExerciseCount
import com.gymlog.app.data.repository.RoutineRepository
import com.gymlog.app.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoutinesViewModel(
    private val routineRepository: RoutineRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    val routines: StateFlow<List<RoutineWithExerciseCount>> = routineRepository.routinesWithCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun duplicateRoutine(routineId: Long) {
        viewModelScope.launch {
            routineRepository.duplicateRoutine(routineId)
        }
    }

    fun deleteRoutine(routineId: Long) {
        viewModelScope.launch {
            routineRepository.deleteRoutine(routineId)
        }
    }

    fun startWorkoutFromRoutine(routineId: Long, routineName: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.startWorkout(routineId, routineName)
            onStarted()
        }
    }

    companion object {
        fun provideFactory(
            routineRepository: RoutineRepository,
            workoutRepository: WorkoutRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RoutinesViewModel(routineRepository, workoutRepository) as T
                }
            }
    }
}
