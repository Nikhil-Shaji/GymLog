package com.gymlog.app.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object UserPreferences {
    private const val PREFS_NAME = "gymlog_user_prefs"
    private const val KEY_WEEKLY_SET_TARGET = "weekly_set_target"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_SHOW_DAILY_QUOTE = "show_daily_quote"
    const val DEFAULT_WEEKLY_SET_TARGET = 50

    private val _weeklySetTargetFlow = MutableStateFlow(DEFAULT_WEEKLY_SET_TARGET)
    val weeklySetTargetFlow: StateFlow<Int> = _weeklySetTargetFlow.asStateFlow()

    private val _userNameFlow = MutableStateFlow<String?>(null)
    val userNameFlow: StateFlow<String?> = _userNameFlow.asStateFlow()

    private val _showDailyQuoteFlow = MutableStateFlow(true)
    val showDailyQuoteFlow: StateFlow<Boolean> = _showDailyQuoteFlow.asStateFlow()

    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _weeklySetTargetFlow.value = prefs.getInt(KEY_WEEKLY_SET_TARGET, DEFAULT_WEEKLY_SET_TARGET)
            _userNameFlow.value = prefs.getString(KEY_USER_NAME, null)?.ifBlank { null }
            _showDailyQuoteFlow.value = prefs.getBoolean(KEY_SHOW_DAILY_QUOTE, true)
            isInitialized = true
        }
    }

    fun getWeeklySetTarget(context: Context): Int {
        init(context)
        return _weeklySetTargetFlow.value
    }

    fun setWeeklySetTarget(context: Context, target: Int) {
        val safeTarget = if (target > 0) target else DEFAULT_WEEKLY_SET_TARGET
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_WEEKLY_SET_TARGET, safeTarget).apply()
        _weeklySetTargetFlow.value = safeTarget
    }

    fun getUserName(context: Context): String? {
        init(context)
        return _userNameFlow.value
    }

    fun setUserName(context: Context, name: String?) {
        val cleanName = name?.trim()?.ifBlank { null }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_USER_NAME, cleanName).apply()
        _userNameFlow.value = cleanName
    }

    fun getShowDailyQuote(context: Context): Boolean {
        init(context)
        return _showDailyQuoteFlow.value
    }

    fun setShowDailyQuote(context: Context, show: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SHOW_DAILY_QUOTE, show).apply()
        _showDailyQuoteFlow.value = show
    }
}
