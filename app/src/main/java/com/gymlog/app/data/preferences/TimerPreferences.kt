package com.gymlog.app.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object TimerPreferences {
    private const val PREFS_NAME = "gymlog_timer_prefs"
    private const val KEY_SOUND_ENABLED = "rest_timer_sound_enabled"
    private const val KEY_VIBRATION_ENABLED = "rest_timer_vibration_enabled"

    private val _soundEnabledFlow = MutableStateFlow(true)
    val soundEnabledFlow: StateFlow<Boolean> = _soundEnabledFlow.asStateFlow()

    private val _vibrationEnabledFlow = MutableStateFlow(true)
    val vibrationEnabledFlow: StateFlow<Boolean> = _vibrationEnabledFlow.asStateFlow()

    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _soundEnabledFlow.value = prefs.getBoolean(KEY_SOUND_ENABLED, true)
            _vibrationEnabledFlow.value = prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
            isInitialized = true
        }
    }

    fun isSoundEnabled(context: Context): Boolean {
        init(context)
        return _soundEnabledFlow.value
    }

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
        _soundEnabledFlow.value = enabled
    }

    fun isVibrationEnabled(context: Context): Boolean {
        init(context)
        return _vibrationEnabledFlow.value
    }

    fun setVibrationEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply()
        _vibrationEnabledFlow.value = enabled
    }
}
