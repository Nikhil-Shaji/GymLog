package com.gymlog.app.ui.screens.bodymetrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.entities.BodyMetricEntity
import com.gymlog.app.data.repository.BodyMetricRepository
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import com.gymlog.app.ui.components.ChartPoint
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BodyMetricsUiState(
    val metrics: List<BodyMetricEntity> = emptyList(),
    val chartPoints: List<ChartPoint> = emptyList(),
    val latestWeightKg: Double? = null,
    val latestHeightCm: Double? = null,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val isLoading: Boolean = true
)

class BodyMetricsViewModel(
    private val bodyMetricRepository: BodyMetricRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<BodyMetricsUiState> = combine(
        bodyMetricRepository.allMetrics,
        settingsRepository.settings
    ) { metrics, settings ->
        val unit = WeightUnit.fromString(settings.weightUnit)

        // Points for weight trend chart (sorted chronologically ASC)
        val weightMetrics = metrics
            .filter { it.weightKg != null && it.weightKg > 0.0 }
            .sortedBy { it.dateEpochMillis }

        val points = weightMetrics.map { m ->
            ChartPoint(
                timestamp = m.dateEpochMillis,
                value = UnitConverter.kgToDisplay(m.weightKg!!, unit)
            )
        }

        // Most recent entries (metrics is sorted DESC by date)
        val latestWeight = metrics.firstOrNull { it.weightKg != null && it.weightKg > 0.0 }?.weightKg
        val latestHeight = metrics.firstOrNull { it.heightCm != null && it.heightCm > 0.0 }?.heightCm

        BodyMetricsUiState(
            metrics = metrics,
            chartPoints = points,
            latestWeightKg = latestWeight,
            latestHeightCm = latestHeight,
            weightUnit = unit,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BodyMetricsUiState()
    )

    fun addMetric(dateEpochMillis: Long, weightDisplay: Double?, heightCm: Double?, note: String?) {
        viewModelScope.launch {
            val unit = uiState.value.weightUnit
            val weightKg = weightDisplay?.let { UnitConverter.displayToKg(it, unit) }
            val cleanNote = note?.trim()?.ifBlank { null }
            val metric = BodyMetricEntity(
                dateEpochMillis = dateEpochMillis,
                weightKg = weightKg,
                heightCm = heightCm,
                note = cleanNote
            )
            bodyMetricRepository.addMetric(metric)
        }
    }

    fun updateMetric(metric: BodyMetricEntity, newDate: Long, newWeightDisplay: Double?, newHeightCm: Double?, newNote: String?) {
        viewModelScope.launch {
            val unit = uiState.value.weightUnit
            val weightKg = newWeightDisplay?.let { UnitConverter.displayToKg(it, unit) }
            val cleanNote = newNote?.trim()?.ifBlank { null }
            val updated = metric.copy(
                dateEpochMillis = newDate,
                weightKg = weightKg,
                heightCm = newHeightCm,
                note = cleanNote
            )
            bodyMetricRepository.updateMetric(updated)
        }
    }

    fun deleteMetric(metricId: Long) {
        viewModelScope.launch {
            bodyMetricRepository.deleteMetric(metricId)
        }
    }

    companion object {
        fun provideFactory(
            bodyMetricRepository: BodyMetricRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BodyMetricsViewModel(bodyMetricRepository, settingsRepository) as T
                }
            }
    }
}
