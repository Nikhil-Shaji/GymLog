package com.gymlog.app.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.RoutineExerciseEntity
import com.gymlog.app.data.repository.ExerciseRepository
import com.gymlog.app.data.repository.RoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class EditableRoutineExercise(
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: String,
    val targetSets: Int = 3,
    val targetRepMin: Int = 8,
    val targetRepMax: Int = 12,
    val defaultRestSeconds: Int = 90
)

data class RoutineEditUiState(
    val routineId: Long = 0L,
    val name: String = "",
    val description: String = "",
    val exercises: List<EditableRoutineExercise> = emptyList(),
    val availableExercises: List<ExerciseEntity> = emptyList(),
    val isSaved: Boolean = false,
    val isLoading: Boolean = true
)

class RoutineEditViewModel(
    private val routineId: Long,
    private val routineRepository: RoutineRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutineEditUiState(routineId = routineId))
    val uiState: StateFlow<RoutineEditUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val allEx = exerciseRepository.allActiveExercises.first()
            if (routineId != 0L) {
                val routine = routineRepository.getRoutineById(routineId)
                val routineExercises = routineRepository.getRoutineExercisesSync(routineId)
                _uiState.value = RoutineEditUiState(
                    routineId = routineId,
                    name = routine?.name ?: "",
                    description = routine?.description ?: "",
                    exercises = routineExercises.map {
                        EditableRoutineExercise(
                            exerciseId = it.exerciseId,
                            exerciseName = it.exerciseName,
                            muscleGroup = it.muscleGroup,
                            targetSets = it.targetSets,
                            targetRepMin = it.targetRepMin,
                            targetRepMax = it.targetRepMax,
                            defaultRestSeconds = it.defaultRestSeconds
                        )
                    },
                    availableExercises = allEx,
                    isLoading = false
                )
            } else {
                _uiState.value = RoutineEditUiState(
                    routineId = 0L,
                    name = "",
                    description = "",
                    exercises = emptyList(),
                    availableExercises = allEx,
                    isLoading = false
                )
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun onDescriptionChange(desc: String) {
        _uiState.value = _uiState.value.copy(description = desc)
    }

    fun addExercise(exercise: ExerciseEntity) {
        val current = _uiState.value.exercises.toMutableList()
        current.add(
            EditableRoutineExercise(
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                muscleGroup = exercise.muscleGroup,
                targetSets = 3,
                targetRepMin = 8,
                targetRepMax = 12,
                defaultRestSeconds = exercise.defaultRestSeconds
            )
        )
        _uiState.value = _uiState.value.copy(exercises = current)
    }

    fun removeExercise(index: Int) {
        val current = _uiState.value.exercises.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _uiState.value = _uiState.value.copy(exercises = current)
        }
    }

    fun moveExerciseUp(index: Int) {
        if (index > 0) {
            val current = _uiState.value.exercises.toMutableList()
            val item = current.removeAt(index)
            current.add(index - 1, item)
            _uiState.value = _uiState.value.copy(exercises = current)
        }
    }

    fun moveExerciseDown(index: Int) {
        val current = _uiState.value.exercises.toMutableList()
        if (index < current.lastIndex) {
            val item = current.removeAt(index)
            current.add(index + 1, item)
            _uiState.value = _uiState.value.copy(exercises = current)
        }
    }

    fun updateExerciseDetails(index: Int, sets: Int, repMin: Int, repMax: Int, restSecs: Int) {
        val current = _uiState.value.exercises.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(
                targetSets = sets,
                targetRepMin = repMin,
                targetRepMax = repMax,
                defaultRestSeconds = restSecs
            )
            _uiState.value = _uiState.value.copy(exercises = current)
        }
    }

    fun saveRoutine(onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.name.isBlank()) return

        viewModelScope.launch {
            val routine = RoutineEntity(
                id = state.routineId,
                name = state.name.trim(),
                description = state.description.trim(),
                createdAt = System.currentTimeMillis()
            )
            val routineExercises = state.exercises.mapIndexed { index, ex ->
                RoutineExerciseEntity(
                    routineId = state.routineId,
                    exerciseId = ex.exerciseId,
                    orderIndex = index,
                    targetSets = ex.targetSets,
                    targetRepMin = ex.targetRepMin,
                    targetRepMax = ex.targetRepMax,
                    defaultRestSeconds = ex.defaultRestSeconds
                )
            }
            routineRepository.saveRoutine(routine, routineExercises)
            _uiState.value = _uiState.value.copy(isSaved = true)
            onSaved()
        }
    }

    companion object {
        fun provideFactory(
            routineId: Long,
            routineRepository: RoutineRepository,
            exerciseRepository: ExerciseRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RoutineEditViewModel(routineId, routineRepository, exerciseRepository) as T
                }
            }
    }
}
