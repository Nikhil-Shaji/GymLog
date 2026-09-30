package com.gymlog.app.data.local

import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Migration7To8Test {

    @Test
    fun testMigration7To8Contract() {
        assertEquals(7, AppDatabase.MIGRATION_7_8.startVersion)
        assertEquals(8, AppDatabase.MIGRATION_7_8.endVersion)
    }

    @Test
    fun testWorkoutSessionEntity_defaultRestTimerFieldsAreNull() {
        val session = WorkoutSessionEntity(
            id = 1L,
            name = "Chest & Triceps",
            startTimeMillis = 1_700_000_000_000L
        )

        assertNull(session.restTimerTargetEpochMillis)
        assertNull(session.restTimerDurationSeconds)
        assertEquals("IN_PROGRESS", session.status)
    }

    @Test
    fun testWorkoutSessionEntity_withRestTimerState() {
        val targetEpoch = 1_700_000_090_000L
        val session = WorkoutSessionEntity(
            id = 2L,
            name = "Leg Day",
            startTimeMillis = 1_700_000_000_000L,
            restTimerTargetEpochMillis = targetEpoch,
            restTimerDurationSeconds = 90
        )

        assertEquals(targetEpoch, session.restTimerTargetEpochMillis)
        assertEquals(90, session.restTimerDurationSeconds)
    }
}
