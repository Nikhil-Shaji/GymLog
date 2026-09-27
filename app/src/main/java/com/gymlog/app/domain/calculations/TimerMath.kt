package com.gymlog.app.domain.calculations

import java.util.Locale
import kotlin.math.max

object TimerMath {
    /**
     * Calculates remaining seconds given an absolute target elapsedRealtime millis.
     */
    fun calculateRemainingSeconds(targetElapsedMillis: Long, currentElapsedMillis: Long): Int {
        val diff = targetElapsedMillis - currentElapsedMillis
        return if (diff <= 0) 0 else ((diff + 999) / 1000).toInt()
    }

    /**
     * Formats seconds into MM:SS.
     */
    fun formatMMSS(totalSeconds: Int): String {
        val bounded = max(0, totalSeconds)
        val minutes = bounded / 60
        val seconds = bounded % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    /**
     * Calculates overtime seconds elapsed after reaching target elapsedRealtime millis.
     */
    fun calculateOvertimeSeconds(targetElapsedMillis: Long, currentElapsedMillis: Long): Int {
        val diff = currentElapsedMillis - targetElapsedMillis
        return if (diff <= 0L) 0 else (diff / 1000L).toInt()
    }

    /**
     * Formats overtime seconds into "+M:SS" (e.g. "+0:15", "+0:30", "+1:05").
     */
    fun formatOvertimeMMSS(overtimeSeconds: Int): String {
        val bounded = max(0, overtimeSeconds)
        val minutes = bounded / 60
        val seconds = bounded % 60
        return String.format(Locale.US, "+%d:%02d", minutes, seconds)
    }

    /**
     * Formats elapsed workout duration milliseconds into HH:MM:SS or MM:SS.
     */
    fun formatDuration(durationMillis: Long): String {
        val totalSecs = max(0L, durationMillis / 1000)
        val hours = totalSecs / 3600
        val minutes = (totalSecs % 3600) / 60
        val seconds = totalSecs % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}
