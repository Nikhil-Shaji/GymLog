package com.gymlog.app.domain.calculations

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

object ActivityMath {

    /**
     * Returns the epoch millisecond range [start, end) for the ISO-8601 week (Monday 00:00:00 to next Monday 00:00:00)
     * containing the given [date].
     */
    fun getWeekRangeMillis(
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val nextMonday = monday.plusWeeks(1)
        val startMillis = monday.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endMillis = nextMonday.atStartOfDay(zoneId).toInstant().toEpochMilli()
        return Pair(startMillis, endMillis)
    }

    /**
     * Returns the epoch millisecond range [start, end) for the given [yearMonth] (1st day 00:00:00 to 1st of next month 00:00:00).
     */
    fun getMonthRangeMillis(
        yearMonth: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val start = yearMonth.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = yearMonth.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return Pair(start, end)
    }

    /**
     * Generates a 7-column calendar grid for the month where weeks start on Monday (ISO-8601).
     * Cells before the 1st day of the month and after the last day of the month are null.
     * The returned list size will always be a multiple of 7 (typically 28, 35, or 42).
     */
    fun getMonthGridDays(yearMonth: YearMonth): List<LocalDate?> {
        val firstDay = yearMonth.atDay(1)
        // ISO-8601: Monday is 1, Sunday is 7
        val leadingNulls = firstDay.dayOfWeek.value - 1
        val daysInMonth = yearMonth.lengthOfMonth()

        val totalFilled = leadingNulls + daysInMonth
        val remainder = totalFilled % 7
        val trailingNulls = if (remainder == 0) 0 else 7 - remainder

        val result = ArrayList<LocalDate?>(totalFilled + trailingNulls)
        repeat(leadingNulls) { result.add(null) }
        for (day in 1..daysInMonth) {
            result.add(yearMonth.atDay(day))
        }
        repeat(trailingNulls) { result.add(null) }
        return result
    }

    /**
     * Returns the progress fraction (e.g. 0.5f for 50%, 1.2f for 120%).
     */
    fun calculateProgressFraction(completed: Int, target: Int): Float {
        if (target <= 0) return 0f
        return (completed.toFloat() / target.toFloat()).coerceAtLeast(0f)
    }

    /**
     * Returns the number of sets remaining to reach the target (minimum 0).
     */
    fun calculateSetsRemaining(completed: Int, target: Int): Int {
        return (target - completed).coerceAtLeast(0)
    }
}
