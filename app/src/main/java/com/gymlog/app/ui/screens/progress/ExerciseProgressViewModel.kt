package com.gymlog.app.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.dao.ExerciseHistoricalSet
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.repository.ExerciseRepository
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.data.repository.WorkoutRepository
import com.gymlog.app.domain.calculations.EpleyFormula
import com.gymlog.app.domain.calculations.ExercisePRs
import com.gymlog.app.domain.calculations.PRDetector
import com.gymlog.app.domain.calculations.SetLogRecord
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import com.gymlog.app.ui.components.ChartPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoField

enum class ChartMetric {
    ESTIMATED_1RM,
    MAX_WEIGHT,
    WEEKLY_VOLUME
}

data class ExerciseProgressUiState(
    val exercise: ExerciseEntity? = null,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val selectedMetric: ChartMetric = ChartMetric.ESTIMATED_1RM,
    val chartPoints: List<ChartPoint> = emptyList(),
    val prs: ExercisePRs = ExercisePRs(),
    val historicalSets: List<ExerciseHistoricalSet> = emptyList(),
    val isLoading: Boolean = true
)

class ExerciseProgressViewModel(
    private val exerciseId: Long,
    private val exerciseRepository: ExerciseRepository,
    private val workoutRepository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseProgressUiState())
    val uiState: StateFlow<ExerciseProgressUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val exercise = exerciseRepository.getExerciseByIdSync(exerciseId)
            val settings = settingsRepository.settings.first()
            val unit = WeightUnit.fromString(settings.weightUnit)

            workoutRepository.getAllCompletedSetsForExercise(exerciseId).collect { sets ->
                val prs = PRDetector.computeExistingPRs(
                    sets.map { SetLogRecord(it.weightKg, it.reps) }
                )
                val currentMetric = _uiState.value.selectedMetric
                val points = computePoints(sets, currentMetric, unit)

                _uiState.value = ExerciseProgressUiState(
                    exercise = exercise,
                    weightUnit = unit,
                    selectedMetric = currentMetric,
                    chartPoints = points,
                    prs = prs,
                    historicalSets = sets.reversed(),
                    isLoading = false
                )
            }
        }
    }

    fun selectMetric(metric: ChartMetric) {
        val currentSets = _uiState.value.historicalSets.reversed()
        val unit = _uiState.value.weightUnit
        val points = computePoints(currentSets, metric, unit)
        _uiState.value = _uiState.value.copy(
            selectedMetric = metric,
            chartPoints = points
        )
    }

    private fun computePoints(
        sets: List<ExerciseHistoricalSet>,
        metric: ChartMetric,
        unit: WeightUnit
    ): List<ChartPoint> {
        if (sets.isEmpty()) return emptyList()

        return when (metric) {
            ChartMetric.ESTIMATED_1RM -> {
                // Group by sessionId (workout session), take max 1RM
                sets.groupBy { it.sessionId }.map { (_, sessionSets) ->
                    val sessionTime = sessionSets.first().sessionStartTime
                    val best1RMKg = sessionSets.maxOfOrNull { EpleyFormula.calculate1RM(it.weightKg, it.reps) } ?: 0.0
                    val display1RM = UnitConverter.kgToDisplay(best1RMKg, unit)
                    ChartPoint(sessionTime, display1RM)
                }.sortedBy { it.timestamp }
            }
            ChartMetric.MAX_WEIGHT -> {
                // Group by sessionId, take max weight
                sets.groupBy { it.sessionId }.map { (_, sessionSets) ->
                    val sessionTime = sessionSets.first().sessionStartTime
                    val bestWeightKg = sessionSets.maxOfOrNull { it.weightKg } ?: 0.0
                    val displayWeight = UnitConverter.kgToDisplay(bestWeightKg, unit)
                    ChartPoint(sessionTime, displayWeight)
                }.sortedBy { it.timestamp }
            }
            ChartMetric.WEEKLY_VOLUME -> {
                // Group by start of week (epoch week)
                sets.groupBy { set ->
                    val zdt = Instant.ofEpochMilli(set.sessionStartTime).atZone(ZoneId.systemDefault())
                    zdt.get(ChronoField.ALIGNED_WEEK_OF_YEAR) to zdt.year
                }.map { (_, weekSets) ->
                    val firstTime = weekSets.minOf { it.sessionStartTime }
                    val totalVolumeKg = weekSets.sumOf { EpleyFormula.calculateVolume(it.weightKg, it.reps) }
                    val displayVol = UnitConverter.kgToDisplay(totalVolumeKg, unit)
                    ChartPoint(firstTime, displayVol)
                }.sortedBy { it.timestamp }
            }
        }
    }

    companion object {
        fun provideFactory(
            exerciseId: Long,
            exerciseRepository: ExerciseRepository,
            workoutRepository: WorkoutRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ExerciseProgressViewModel(exerciseId, exerciseRepository, workoutRepository, settingsRepository) as T
                }
            }
    }
}
