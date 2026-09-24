package com.gymlog.app.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.repository.ExerciseRepository
import com.gymlog.app.domain.model.Equipment
import com.gymlog.app.domain.model.MuscleGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExercisesUiState(
    val exercises: List<ExerciseEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedMuscleGroup: MuscleGroup? = null,
    val showArchived: Boolean = false,
    val isLoading: Boolean = true
)

class ExercisesViewModel(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    private val _showArchived = MutableStateFlow(false)

    val uiState: StateFlow<ExercisesUiState> = combine(
        exerciseRepository.allExercises,
        _searchQuery,
        _selectedMuscleGroup,
        _showArchived
    ) { exercises, query, muscleGroup, showArchived ->
        val filtered = exercises.filter { ex ->
            val matchesArchive = if (showArchived) true else !ex.isArchived
            val matchesMuscle = muscleGroup == null || ex.muscleGroup.equals(muscleGroup.name, ignoreCase = true)
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true)
            matchesArchive && matchesMuscle && matchesQuery
        }
        ExercisesUiState(
            exercises = filtered,
            searchQuery = query,
            selectedMuscleGroup = muscleGroup,
            showArchived = showArchived,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExercisesUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onMuscleGroupSelect(muscleGroup: MuscleGroup?) {
        _selectedMuscleGroup.value = muscleGroup
    }

    fun toggleShowArchived() {
        _showArchived.value = !_showArchived.value
    }

    fun addCustomExercise(name: String, muscleGroup: MuscleGroup, equipment: Equipment, restSeconds: Int) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                exerciseRepository.addExercise(
                    ExerciseEntity(
                        name = name.trim(),
                        muscleGroup = muscleGroup.name,
                        equipment = equipment.name,
                        isCustom = true,
                        isArchived = false,
                        defaultRestSeconds = restSeconds
                    )
                )
            }
        }
    }

    fun updateExercise(exercise: ExerciseEntity) {
        viewModelScope.launch {
            exerciseRepository.updateExercise(exercise)
        }
    }

    fun toggleArchive(exercise: ExerciseEntity) {
        viewModelScope.launch {
            exerciseRepository.setArchived(exercise.id, !exercise.isArchived)
        }
    }

    fun deleteCustomExercise(exerciseId: Long) {
        viewModelScope.launch {
            exerciseRepository.deleteCustomExercise(exerciseId)
        }
    }

    companion object {
        fun provideFactory(exerciseRepository: ExerciseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ExercisesViewModel(exerciseRepository) as T
                }
            }
    }
}
