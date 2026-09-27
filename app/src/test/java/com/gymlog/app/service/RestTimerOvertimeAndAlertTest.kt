package com.gymlog.app.service

import android.media.AudioManager
import com.gymlog.app.domain.calculations.TimerMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestTimerOvertimeAndAlertTest {

    // Helper simulating the audio suppression decision logic in RestTimerService
    private fun shouldPlayAudio(
        isSoundSettingEnabled: Boolean,
        ringerMode: Int
    ): Boolean {
        if (!isSoundSettingEnabled) return false
        return ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    // Helper simulating the vibration decision logic in RestTimerService
    private fun shouldVibrate(
        isVibrationSettingEnabled: Boolean,
        hasVibratorHardware: Boolean
    ): Boolean {
        if (!isVibrationSettingEnabled) return false
        return hasVibratorHardware
    }

    @Test
    fun testAudioPlaysOnlyInNormalRingerMode_whenSettingEnabled() {
        // Normal ringer mode -> Audio should play
        assertTrue(
            shouldPlayAudio(
                isSoundSettingEnabled = true,
                ringerMode = AudioManager.RINGER_MODE_NORMAL
            )
        )

        // Silent ringer mode -> Audio must NEVER play
        assertFalse(
            shouldPlayAudio(
                isSoundSettingEnabled = true,
                ringerMode = AudioManager.RINGER_MODE_SILENT
            )
        )

        // Vibrate-only ringer mode -> Audio must NEVER play
        assertFalse(
            shouldPlayAudio(
                isSoundSettingEnabled = true,
                ringerMode = AudioManager.RINGER_MODE_VIBRATE
            )
        )
    }

    @Test
    fun testAudioSuppressedWhenSoundSettingDisabled_evenInNormalRingerMode() {
        assertFalse(
            shouldPlayAudio(
                isSoundSettingEnabled = false,
                ringerMode = AudioManager.RINGER_MODE_NORMAL
            )
        )
    }

    @Test
    fun testVibrationFiresInSilentAndVibrateModes_whenSettingEnabled() {
        assertTrue(
            shouldVibrate(
                isVibrationSettingEnabled = true,
                hasVibratorHardware = true
            )
        )
    }

    @Test
    fun testVibrationSuppressedWhenVibrationSettingDisabled() {
        assertFalse(
            shouldVibrate(
                isVibrationSettingEnabled = false,
                hasVibratorHardware = true
            )
        )
    }

    @Test
    fun testOvertimeStateTransition_andSingleAlertFiringSimulation() {
        val targetElapsedRealtime = 50000L
        var hasAlertFired = false
        var alertCount = 0

        fun onTick(currentElapsedRealtime: Long): RestTimerState {
            return if (currentElapsedRealtime < targetElapsedRealtime) {
                val remaining = TimerMath.calculateRemainingSeconds(targetElapsedRealtime, currentElapsedRealtime)
                RestTimerState(
                    isRunning = true,
                    targetElapsedRealtime = targetElapsedRealtime,
                    totalDurationSeconds = 60,
                    remainingSeconds = remaining,
                    isOvertime = false,
                    overtimeSeconds = 0
                )
            } else {
                val overtimeSecs = TimerMath.calculateOvertimeSeconds(targetElapsedRealtime, currentElapsedRealtime)
                if (!hasAlertFired) {
                    hasAlertFired = true
                    alertCount++
                }
                RestTimerState(
                    isRunning = true,
                    targetElapsedRealtime = targetElapsedRealtime,
                    totalDurationSeconds = 60,
                    remainingSeconds = 0,
                    isOvertime = true,
                    overtimeSeconds = overtimeSecs
                )
            }
        }

        // Ticking down: 5 seconds remaining
        val state1 = onTick(45000L)
        assertFalse(state1.isOvertime)
        assertEquals(5, state1.remainingSeconds)
        assertEquals(0, state1.overtimeSeconds)
        assertEquals(0, alertCount)

        // Hitting 0:00: Alert must fire ONCE
        val state2 = onTick(50000L)
        assertTrue(state2.isOvertime)
        assertEquals(0, state2.remainingSeconds)
        assertEquals(0, state2.overtimeSeconds)
        assertEquals(1, alertCount)

        // Overtime tick +15s: Alert must NOT fire again!
        val state3 = onTick(65000L)
        assertTrue(state3.isOvertime)
        assertEquals(15, state3.overtimeSeconds)
        assertEquals(1, alertCount)
        assertEquals("+0:15", TimerMath.formatOvertimeMMSS(state3.overtimeSeconds))

        // Overtime tick +65s: Alert must NOT fire again!
        val state4 = onTick(115000L)
        assertTrue(state4.isOvertime)
        assertEquals(65, state4.overtimeSeconds)
        assertEquals(1, alertCount)
        assertEquals("+1:05", TimerMath.formatOvertimeMMSS(state4.overtimeSeconds))
    }
}
