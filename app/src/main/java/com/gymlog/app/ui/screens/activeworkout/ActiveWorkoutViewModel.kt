package com.gymlog.app.ui.screens.activeworkout

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.dao.SessionExerciseWithDetails
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import com.gymlog.app.data.repository.ExerciseRepository
import com.gymlog.app.data.repository.FinishedWorkoutSummary
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.data.repository.WorkoutRepository
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import com.gymlog.app.service.RestTimerService
import com.gymlog.app.service.RestTimerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseWithSets(
    val exerciseDetails: SessionExerciseWithDetails,
    val sets: List<SetLogEntity>,
    val prevSessionSets: List<SetLogEntity>
)

data class LastCompletedSetUndo(
    val setId: Long,
    val setNumber: Int,
    val exerciseName: String,
    val weightKg: Double,
    val reps: Int,
    val rpe: Double?,
    val timestamp: Long = System.currentTimeMillis()
)

data class ActiveWorkoutUiState(
    val session: WorkoutSessionEntity? = null,
    val exercisesWithSets: List<ExerciseWithSets> = emptyList(),
    val availableExercises: List<ExerciseEntity> = emptyList(),
    val weightUnit: WeightUnit = WeightUnit.KG,
    val barWeightKg: Double = 20.0,
    val availablePlatesKg: List<Double> = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25),
    val workoutDurationMillis: Long = 0L,
    val restTimerState: RestTimerState = RestTimerState(),
    val finishSummary: FinishedWorkoutSummary? = null,
    val undoState: LastCompletedSetUndo? = null,
    val isLoading: Boolean = true
)

class ActiveWorkoutViewModel(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveWorkoutUiState())
    val uiState: StateFlow<ActiveWorkoutUiState> = _uiState.asStateFlow()

    private var durationTickerJob: Job? = null
    private var undoDismissJob: Job? = null

    init {
        observeActiveWorkout()
        startDurationTicker()
    }

    private fun observeActiveWorkout() {
        viewModelScope.launch {
            val allEx = exerciseRepository.allActiveExercises.first()

            combine(
                workoutRepository.activeSession,
                RestTimerService.timerState,
                settingsRepository.settings
            ) { session, timerState, settings ->
                Triple(session, timerState, settings)
            }.collect { (session, timerState, settings) ->
                val unit = WeightUnit.fromString(settings.weightUnit)
                if (session == null) {
                    _uiState.value = _uiState.value.copy(
                        session = null,
                        isLoading = false,
                        restTimerState = timerState,
                        weightUnit = unit,
                        barWeightKg = settings.barWeightKg,
                        availablePlatesKg = settings.getAvailablePlatesList()
                    )
                    return@collect
                }

                val sessionExercises = workoutRepository.getSessionExercisesSync(session.id)
                val allSets = workoutRepository.getAllSetsForSessionSync(session.id)

                val items = sessionExercises.map { ex ->
                    val sets = allSets.filter { it.sessionExerciseId == ex.sessionExerciseId }
                    val prevSets = workoutRepository.getLastCompletedSetsForExercise(ex.exerciseId)
                    ExerciseWithSets(
                        exerciseDetails = ex,
                        sets = sets,
                        prevSessionSets = prevSets
                    )
                }

                _uiState.value = _uiState.value.copy(
                    session = session,
                    exercisesWithSets = items,
                    availableExercises = allEx,
                    weightUnit = unit,
                    barWeightKg = settings.barWeightKg,
                    availablePlatesKg = settings.getAvailablePlatesList(),
                    restTimerState = timerState,
                    isLoading = false
                )
            }
        }
    }

    private fun startDurationTicker() {
        durationTickerJob?.cancel()
        durationTickerJob = viewModelScope.launch {
            while (true) {
                val session = _uiState.value.session
                if (session != null) {
                    val duration = System.currentTimeMillis() - session.startTimeMillis
                    _uiState.value = _uiState.value.copy(workoutDurationMillis = duration)
                }
                delay(1000)
            }
        }
    }

    fun onSetFieldChange(
        setId: Long,
        setNumber: Int,
        exerciseName: String,
        displayWeightText: String,
        repsText: String,
        rpeText: String?,
        isDone: Boolean,
        context: Context,
        defaultRestSeconds: Int
    ) {
        val unit = _uiState.value.weightUnit
        val displayWeight = UnitConverter.parseInputWeight(displayWeightText) ?: 0.0
        val weightKg = UnitConverter.displayToKg(displayWeight, unit)
        val reps = UnitConverter.parseInputReps(repsText) ?: 0
        val rpe = rpeText?.let { UnitConverter.parseInputWeight(it) }

        viewModelScope.launch {
            workoutRepository.updateSet(setId, weightKg, reps, rpe, isDone)
            if (isDone) {
                // Ticking a set done starts the rest timer automatically!
                RestTimerService.start(context, defaultRestSeconds)

                // Show Undo affordance (~3.5s Snackbar-style)
                _uiState.value = _uiState.value.copy(
                    undoState = LastCompletedSetUndo(
                        setId = setId,
                        setNumber = setNumber,
                        exerciseName = exerciseName,
                        weightKg = weightKg,
                        reps = reps,
                        rpe = rpe
                    )
                )
                undoDismissJob?.cancel()
                undoDismissJob = launch {
                    delay(3500)
                    if (_uiState.value.undoState?.setId == setId) {
                        _uiState.value = _uiState.value.copy(undoState = null)
                    }
                }
            } else {
                if (_uiState.value.undoState?.setId == setId) {
                    _uiState.value = _uiState.value.copy(undoState = null)
                    undoDismissJob?.cancel()
                }
            }
        }
    }

    fun undoLastCompletedSet(context: Context) {
        val undo = _uiState.value.undoState ?: return
        viewModelScope.launch {
            // Revert isDone to false, while keeping weightKg and reps completely intact!
            workoutRepository.updateSet(
                setId = undo.setId,
                weightKg = undo.weightKg,
                reps = undo.reps,
                rpe = undo.rpe,
                isDone = false
            )
            // Cancel / skip the rest timer started when the set was marked done
            RestTimerService.skip(context)
            _uiState.value = _uiState.value.copy(undoState = null)
            undoDismissJob?.cancel()
        }
    }

    fun dismissUndo() {
        _uiState.value = _uiState.value.copy(undoState = null)
        undoDismissJob?.cancel()
    }

    fun addSet(sessionExerciseId: Long, currentSets: List<SetLogEntity>, defaultRestSeconds: Int) {
        viewModelScope.launch {
            workoutRepository.addSetToExercise(sessionExerciseId, currentSets.size, 0.0, 0)
        }
    }

    fun removeSet(setId: Long) {
        viewModelScope.launch {
            workoutRepository.deleteSet(setId)
        }
    }

    fun updateSetType(setId: Long, setType: String) {
        viewModelScope.launch {
            workoutRepository.updateSetType(setId, setType)
        }
    }

    fun addExercise(exerciseId: Long) {
        val session = _uiState.value.session ?: return
        val currentCount = _uiState.value.exercisesWithSets.size
        viewModelScope.launch {
            workoutRepository.addExerciseToSession(session.id, exerciseId, currentCount)
        }
    }

    fun removeExercise(sessionExerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.removeExerciseFromSession(sessionExerciseId)
        }
    }

    fun updateNote(note: String) {
        val session = _uiState.value.session ?: return
        viewModelScope.launch {
            workoutRepository.updateSessionNote(session.id, note)
        }
    }

    // Timer actions
    fun addRestTime(context: Context, deltaSeconds: Int) {
        RestTimerService.addTime(context, deltaSeconds)
    }

    fun skipRestTimer(context: Context) {
        RestTimerService.skip(context)
    }

    fun finishWorkout() {
        val session = _uiState.value.session ?: return
        undoDismissJob?.cancel()
        _uiState.value = _uiState.value.copy(undoState = null)
        viewModelScope.launch {
            val summary = workoutRepository.finishWorkout(session.id)
            _uiState.value = _uiState.value.copy(finishSummary = summary)
        }
    }

    fun discardWorkout(onDiscarded: () -> Unit) {
        val session = _uiState.value.session ?: return
        undoDismissJob?.cancel()
        _uiState.value = _uiState.value.copy(undoState = null)
        viewModelScope.launch {
            workoutRepository.discardWorkout(session.id)
            onDiscarded()
        }
    }

    fun dismissFinishSummary(onCompleted: () -> Unit) {
        _uiState.value = _uiState.value.copy(finishSummary = null)
        onCompleted()
    }

    override fun onCleared() {
        durationTickerJob?.cancel()
        undoDismissJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun provideFactory(
            workoutRepository: WorkoutRepository,
            exerciseRepository: ExerciseRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ActiveWorkoutViewModel(workoutRepository, exerciseRepository, settingsRepository) as T
                }
            }
    }
}
