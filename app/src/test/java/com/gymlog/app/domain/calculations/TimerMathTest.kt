package com.gymlog.app.domain.calculations

import org.junit.Assert.assertEquals
import org.junit.Test

class TimerMathTest {

    @Test
    fun testCalculateRemainingSeconds() {
        val target = 100000L
        val current = 94500L
        // 5500 ms remaining -> ceil to 6 seconds
        val remaining = TimerMath.calculateRemainingSeconds(target, current)
        assertEquals(6, remaining)
    }

    @Test
    fun testRemainingSecondsExpired() {
        val target = 100000L
        val current = 100001L
        assertEquals(0, TimerMath.calculateRemainingSeconds(target, current))
    }

    @Test
    fun testFormatMMSS() {
        assertEquals("01:30", TimerMath.formatMMSS(90))
        assertEquals("00:45", TimerMath.formatMMSS(45))
        assertEquals("00:00", TimerMath.formatMMSS(0))
        assertEquals("00:00", TimerMath.formatMMSS(-5))
        assertEquals("10:05", TimerMath.formatMMSS(605))
    }

    @Test
    fun testFormatDuration() {
        // 45 minutes = 2700 seconds = 2700000 ms
        assertEquals("45:00", TimerMath.formatDuration(2700000L))
        // 1 hour 15 min 30 sec = (3600 + 900 + 30) = 4530 sec = 4530000 ms
        assertEquals("1:15:30", TimerMath.formatDuration(4530000L))
    }

    @Test
    fun testCalculateOvertimeSeconds() {
        val target = 100000L
        // 15 seconds past target
        assertEquals(15, TimerMath.calculateOvertimeSeconds(target, 115000L))
        // 15.9 seconds past target -> 15 seconds
        assertEquals(15, TimerMath.calculateOvertimeSeconds(target, 115999L))
        // exactly at target -> 0 seconds
        assertEquals(0, TimerMath.calculateOvertimeSeconds(target, 100000L))
        // before target -> 0 seconds
        assertEquals(0, TimerMath.calculateOvertimeSeconds(target, 95000L))
    }

    @Test
    fun testFormatOvertimeMMSS() {
        assertEquals("+0:00", TimerMath.formatOvertimeMMSS(0))
        assertEquals("+0:15", TimerMath.formatOvertimeMMSS(15))
        assertEquals("+0:30", TimerMath.formatOvertimeMMSS(30))
        assertEquals("+1:05", TimerMath.formatOvertimeMMSS(65))
        assertEquals("+2:00", TimerMath.formatOvertimeMMSS(120))
        assertEquals("+10:05", TimerMath.formatOvertimeMMSS(605))
    }
}
