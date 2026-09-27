package com.gymlog.app.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.repository.ExerciseRepository
import com.gymlog.app.domain.model.Equipment
import com.gymlog.app.domain.model.MuscleGroup
import com.gymlog.app.domain.search.ExerciseSearch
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
    val isLoading: Boolean = true,
    val fallbackMatchCount: Int = 0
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
        val activeList = exercises.filter { ex ->
            if (showArchived) true else !ex.isArchived
        }

        val searchOnlyMatches = if (query.isBlank()) {
            activeList
        } else {
            activeList.filter { ex -> ExerciseSearch.matches(ex.name, query) }
        }

        val filtered = if (muscleGroup == null) {
            searchOnlyMatches
        } else {
            searchOnlyMatches.filter { ex ->
                ex.muscleGroup.equals(muscleGroup.name, ignoreCase = true)
            }
        }

        val fallbackCount = if (muscleGroup != null && query.isNotBlank() && filtered.isEmpty()) {
            searchOnlyMatches.size
        } else {
            0
        }

        ExercisesUiState(
            exercises = filtered,
            searchQuery = query,
            selectedMuscleGroup = muscleGroup,
            showArchived = showArchived,
            isLoading = false,
            fallbackMatchCount = fallbackCount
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
                val (prim, sec) = when (muscleGroup) {
                    MuscleGroup.CHEST -> "chest" to "front_delts,triceps"
                    MuscleGroup.BACK -> "lats,traps" to "biceps,rear_delts"
                    MuscleGroup.LEGS -> "quads,hamstrings,glutes" to "calves"
                    MuscleGroup.SHOULDERS -> "front_delts,side_delts,rear_delts" to "traps,triceps"
                    MuscleGroup.ARMS -> "biceps,triceps" to "forearms"
                    MuscleGroup.CORE -> "abs,obliques" to ""
                    else -> "" to ""
                }
                exerciseRepository.addExercise(
                    ExerciseEntity(
                        name = name.trim(),
                        muscleGroup = muscleGroup.name,
                        equipment = equipment.name,
                        isCustom = true,
                        isArchived = false,
                        defaultRestSeconds = restSeconds,
                        primaryMuscles = prim,
                        secondaryMuscles = sec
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
