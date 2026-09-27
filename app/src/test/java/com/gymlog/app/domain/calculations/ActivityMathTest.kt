package com.gymlog.app.domain.calculations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class ActivityMathTest {

    private val utcZone = ZoneId.of("UTC")

    @Test
    fun testGetWeekRangeMillis_startsOnMonday() {
        // Wednesday, Sept 23, 2026
        val wednesday = LocalDate.of(2026, 9, 23)
        val (start, end) = ActivityMath.getWeekRangeMillis(wednesday, utcZone)

        val monday = LocalDate.of(2026, 9, 21)
        val nextMonday = LocalDate.of(2026, 9, 28)

        val expectedStart = monday.atStartOfDay(utcZone).toInstant().toEpochMilli()
        val expectedEnd = nextMonday.atStartOfDay(utcZone).toInstant().toEpochMilli()

        assertEquals(expectedStart, start)
        assertEquals(expectedEnd, end)
    }

    @Test
    fun testGetWeekRangeMillis_onSunday() {
        // Sunday, Sept 27, 2026 (last day of the ISO week)
        val sunday = LocalDate.of(2026, 9, 27)
        val (start, end) = ActivityMath.getWeekRangeMillis(sunday, utcZone)

        val monday = LocalDate.of(2026, 9, 21)
        val nextMonday = LocalDate.of(2026, 9, 28)

        assertEquals(monday.atStartOfDay(utcZone).toInstant().toEpochMilli(), start)
        assertEquals(nextMonday.atStartOfDay(utcZone).toInstant().toEpochMilli(), end)
    }

    @Test
    fun testGetWeekRangeMillis_onMonday() {
        // Monday, Sept 21, 2026
        val monday = LocalDate.of(2026, 9, 21)
        val (start, end) = ActivityMath.getWeekRangeMillis(monday, utcZone)

        val nextMonday = LocalDate.of(2026, 9, 28)

        assertEquals(monday.atStartOfDay(utcZone).toInstant().toEpochMilli(), start)
        assertEquals(nextMonday.atStartOfDay(utcZone).toInstant().toEpochMilli(), end)
    }

    @Test
    fun testGetMonthRangeMillis() {
        val sept2026 = YearMonth.of(2026, 9)
        val (start, end) = ActivityMath.getMonthRangeMillis(sept2026, utcZone)

        val expectedStart = LocalDate.of(2026, 9, 1).atStartOfDay(utcZone).toInstant().toEpochMilli()
        val expectedEnd = LocalDate.of(2026, 10, 1).atStartOfDay(utcZone).toInstant().toEpochMilli()

        assertEquals(expectedStart, start)
        assertEquals(expectedEnd, end)
    }

    @Test
    fun testGetMonthGridDays_september2026() {
        // Sept 1, 2026 is a Tuesday (DayOfWeek = 2)
        // Leading nulls should be 1 (Monday is null)
        // Days in Sept: 30
        // Total filled: 1 + 30 = 31
        // Remainder: 31 % 7 = 3 -> trailing nulls = 4 (35 cells total = 5 weeks)
        val sept2026 = YearMonth.of(2026, 9)
        val grid = ActivityMath.getMonthGridDays(sept2026)

        assertEquals(35, grid.size)
        assertEquals(0, grid.size % 7)

        assertNull("Monday before Sept 1 should be null", grid[0])
        assertEquals(LocalDate.of(2026, 9, 1), grid[1])
        assertEquals(LocalDate.of(2026, 9, 30), grid[30])
        assertNull(grid[31])
        assertNull(grid[32])
        assertNull(grid[33])
        assertNull(grid[34])
    }

    @Test
    fun testGetMonthGridDays_februaryLeapYear() {
        // Feb 2024 has 29 days. Feb 1, 2024 is a Thursday (DayOfWeek = 4)
        // Leading nulls: 3 (Mon, Tue, Wed)
        // Total filled: 3 + 29 = 32
        // Remainder: 32 % 7 = 4 -> trailing nulls: 3 (35 cells total)
        val feb2024 = YearMonth.of(2024, 2)
        val grid = ActivityMath.getMonthGridDays(feb2024)

        assertEquals(35, grid.size)
        assertNull(grid[0])
        assertNull(grid[1])
        assertNull(grid[2])
        assertEquals(LocalDate.of(2024, 2, 1), grid[3])
        assertEquals(LocalDate.of(2024, 2, 29), grid[31])
        assertNull(grid[32])
        assertNull(grid[33])
        assertNull(grid[34])
    }

    @Test
    fun testGetMonthGridDays_monthStartingOnMonday() {
        // May 2023 starts on Monday (May 1, 2023)
        // Leading nulls: 0
        // Days in May: 31
        // 31 % 7 = 3 -> trailing nulls: 4 (35 cells total)
        val may2023 = YearMonth.of(2023, 5)
        val grid = ActivityMath.getMonthGridDays(may2023)

        assertEquals(35, grid.size)
        assertEquals(LocalDate.of(2023, 5, 1), grid[0])
    }

    @Test
    fun testCalculateProgressFraction() {
        assertEquals(0f, ActivityMath.calculateProgressFraction(0, 50), 0.001f)
        assertEquals(0.5f, ActivityMath.calculateProgressFraction(25, 50), 0.001f)
        assertEquals(1.0f, ActivityMath.calculateProgressFraction(50, 50), 0.001f)
        assertEquals(1.2f, ActivityMath.calculateProgressFraction(60, 50), 0.001f)
        assertEquals(0f, ActivityMath.calculateProgressFraction(10, 0), 0.001f)
        assertEquals(0f, ActivityMath.calculateProgressFraction(-5, 50), 0.001f)
    }

    @Test
    fun testCalculateSetsRemaining() {
        assertEquals(50, ActivityMath.calculateSetsRemaining(0, 50))
        assertEquals(25, ActivityMath.calculateSetsRemaining(25, 50))
        assertEquals(0, ActivityMath.calculateSetsRemaining(50, 50))
        assertEquals(0, ActivityMath.calculateSetsRemaining(65, 50))
    }
}
