package com.gymlog.app.ui.screens.settings

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.backup.ImportStats
import com.gymlog.app.data.backup.JsonBackupManager
import com.gymlog.app.data.local.AppDatabase
import com.gymlog.app.data.local.entities.SettingsEntity
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.domain.model.ThemeMode
import com.gymlog.app.domain.model.WeightUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BackupEvent(
    val message: String,
    val isSuccess: Boolean
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val database: AppDatabase
) : ViewModel() {

    val settings: StateFlow<SettingsEntity> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsEntity()
        )

    private val _backupEvent = MutableStateFlow<BackupEvent?>(null)
    val backupEvent: StateFlow<BackupEvent?> = _backupEvent.asStateFlow()

    val restTimerSoundEnabled: StateFlow<Boolean> = com.gymlog.app.data.preferences.TimerPreferences.soundEnabledFlow
    val restTimerVibrationEnabled: StateFlow<Boolean> = com.gymlog.app.data.preferences.TimerPreferences.vibrationEnabledFlow
    val weeklySetTarget: StateFlow<Int> = com.gymlog.app.data.preferences.UserPreferences.weeklySetTargetFlow
    val userName: StateFlow<String?> = com.gymlog.app.data.preferences.UserPreferences.userNameFlow
    val showDailyQuote: StateFlow<Boolean> = com.gymlog.app.data.preferences.UserPreferences.showDailyQuoteFlow
    val muscleMapStyle: StateFlow<com.gymlog.app.domain.model.MuscleMapStyle> = com.gymlog.app.data.preferences.UserPreferences.muscleMapStyleFlow

    fun setUserName(context: android.content.Context, name: String?) {
        com.gymlog.app.data.preferences.UserPreferences.setUserName(context, name)
    }

    fun setShowDailyQuote(context: android.content.Context, show: Boolean) {
        com.gymlog.app.data.preferences.UserPreferences.setShowDailyQuote(context, show)
    }

    fun setMuscleMapStyle(context: android.content.Context, style: com.gymlog.app.domain.model.MuscleMapStyle) {
        com.gymlog.app.data.preferences.UserPreferences.setMuscleMapStyle(context, style)
    }

    fun setRestTimerSoundEnabled(context: android.content.Context, enabled: Boolean) {
        com.gymlog.app.data.preferences.TimerPreferences.setSoundEnabled(context, enabled)
    }

    fun setRestTimerVibrationEnabled(context: android.content.Context, enabled: Boolean) {
        com.gymlog.app.data.preferences.TimerPreferences.setVibrationEnabled(context, enabled)
    }

    fun setWeeklySetTarget(context: android.content.Context, target: Int) {
        com.gymlog.app.data.preferences.UserPreferences.setWeeklySetTarget(context, target)
    }

    fun setWeightUnit(unit: WeightUnit) {
        viewModelScope.launch {
            settingsRepository.setWeightUnit(unit)
        }
    }

    fun setDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch {
            settingsRepository.setDefaultRestSeconds(seconds)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setKeepScreenOn(keepOn: Boolean) {
        viewModelScope.launch {
            settingsRepository.setKeepScreenOn(keepOn)
        }
    }

    fun setBarWeight(weightKg: Double) {
        viewModelScope.launch {
            settingsRepository.setBarWeight(weightKg)
        }
    }

    fun togglePlate(plateKg: Double, isEnabled: Boolean) {
        viewModelScope.launch {
            val currentPlates = settings.value.getAvailablePlatesList().toMutableList()
            if (isEnabled) {
                if (!currentPlates.contains(plateKg)) {
                    currentPlates.add(plateKg)
                    currentPlates.sortDescending()
                }
            } else {
                currentPlates.remove(plateKg)
            }
            settingsRepository.setAvailablePlates(currentPlates)
        }
    }

    fun exportToJson(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonString = JsonBackupManager.exportToJson(database)
                contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(jsonString.toByteArray(Charsets.UTF_8))
                }
                _backupEvent.value = BackupEvent(
                    message = "Workout data successfully exported!",
                    isSuccess = true
                )
            } catch (e: Exception) {
                _backupEvent.value = BackupEvent(
                    message = "Export failed: ${e.localizedMessage ?: "Unknown error"}",
                    isSuccess = false
                )
            }
        }
    }

    fun importFromJson(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonString = contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: ""

                val result = JsonBackupManager.importFromJson(database, jsonString)
                result.fold(
                    onSuccess = { stats ->
                        _backupEvent.value = BackupEvent(
                            message = "Restored ${stats.exercisesCount} exercises, ${stats.routinesCount} routines, ${stats.sessionsCount} workouts.",
                            isSuccess = true
                        )
                    },
                    onFailure = { error ->
                        _backupEvent.value = BackupEvent(
                            message = "Import failed: ${error.localizedMessage ?: "Invalid file"}",
                            isSuccess = false
                        )
                    }
                )
            } catch (e: Exception) {
                _backupEvent.value = BackupEvent(
                    message = "Failed to read file: ${e.localizedMessage ?: "Unknown error"}",
                    isSuccess = false
                )
            }
        }
    }

    fun clearBackupEvent() {
        _backupEvent.value = null
    }

    companion object {
        fun provideFactory(
            settingsRepository: SettingsRepository,
            database: AppDatabase
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(settingsRepository, database) as T
                }
            }
    }
}
