package com.gymlog.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.dao.SessionExerciseWithDetails
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.data.repository.WorkoutRepository
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ExerciseDetailWithSets(
    val exercise: SessionExerciseWithDetails,
    val sets: List<SetLogEntity>
)

data class WorkoutDetailUiState(
    val session: WorkoutSessionEntity? = null,
    val exercisesWithSets: List<ExerciseDetailWithSets> = emptyList(),
    val weightUnit: WeightUnit = WeightUnit.KG,
    val isLoading: Boolean = true
)

class WorkoutDetailViewModel(
    private val sessionId: Long,
    private val workoutRepository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutDetailUiState())
    val uiState: StateFlow<WorkoutDetailUiState> = _uiState.asStateFlow()

    init {
        loadSessionDetails()
    }

    private fun loadSessionDetails() {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            val unit = WeightUnit.fromString(settings.weightUnit)

            val session = workoutRepository.getSessionById(sessionId)
            val exercises = workoutRepository.getSessionExercisesSync(sessionId)
            val allSets = workoutRepository.getAllSetsForSessionSync(sessionId)

            val details = exercises.map { ex ->
                val sets = allSets.filter { it.sessionExerciseId == ex.sessionExerciseId }
                ExerciseDetailWithSets(ex, sets)
            }

            _uiState.value = WorkoutDetailUiState(
                session = session,
                exercisesWithSets = details,
                weightUnit = unit,
                isLoading = false
            )
        }
    }

    fun updateSessionNote(note: String) {
        viewModelScope.launch {
            workoutRepository.updateSessionNote(sessionId, note)
            val session = workoutRepository.getSessionById(sessionId)
            _uiState.value = _uiState.value.copy(session = session)
        }
    }

    fun updateSet(setId: Long, displayWeightText: String, repsText: String, setType: String = "WORKING") {
        val unit = _uiState.value.weightUnit
        val displayWeight = UnitConverter.parseInputWeight(displayWeightText) ?: 0.0
        val weightKg = UnitConverter.displayToKg(displayWeight, unit)
        val reps = UnitConverter.parseInputReps(repsText) ?: 0

        viewModelScope.launch {
            workoutRepository.updateSet(setId, weightKg, reps, null, true)
            workoutRepository.updateSetType(setId, setType)
            loadSessionDetails()
        }
    }

    fun deleteSession(onDeleted: () -> Unit) {
        viewModelScope.launch {
            workoutRepository.deleteCompletedWorkout(sessionId)
            onDeleted()
        }
    }

    companion object {
        fun provideFactory(
            sessionId: Long,
            workoutRepository: WorkoutRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WorkoutDetailViewModel(sessionId, workoutRepository, settingsRepository) as T
                }
            }
    }
}
