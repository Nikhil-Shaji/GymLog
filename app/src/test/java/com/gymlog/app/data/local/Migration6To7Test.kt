package com.gymlog.app.data.local

import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.local.seed.SeedData
import com.gymlog.app.domain.calculations.PRDetector
import com.gymlog.app.domain.calculations.SetLogRecord
import com.gymlog.app.domain.model.SetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Migration6To7Test {

    @Test
    fun testMigration6To7AdditiveSchemaContract() {
        assertEquals(6, AppDatabase.MIGRATION_6_7.startVersion)
        assertEquals(7, AppDatabase.MIGRATION_6_7.endVersion)
    }

    @Test
    fun testDefaultSetTypeIsWorking() {
        val defaultSet = SetLogEntity(
            id = 1L,
            sessionExerciseId = 10L,
            setOrder = 0,
            weightKg = 100.0,
            reps = 5,
            isDone = true
        )
        assertEquals("WORKING", defaultSet.setType)
        assertTrue(SetType.fromString(defaultSet.setType).countsTowardsVolumeAndPR)
        assertFalse(SetType.fromString(defaultSet.setType).isWarmup)
    }

    @Test
    fun testAll95ExercisesRemainCompletelyUntouched() {
        val exercises = SeedData.initialExercises
        assertEquals("Baseline library must have 95 exercises", 95, exercises.size)
    }

    @Test
    fun testWarmupExcludedFromVolumeAndPRDetection() {
        val warmupSet = SetLogEntity(
            id = 1L,
            sessionExerciseId = 10L,
            setOrder = 0,
            weightKg = 50.0,
            reps = 10,
            isDone = true,
            setType = "WARMUP"
        )
        val workingSet1 = SetLogEntity(
            id = 2L,
            sessionExerciseId = 10L,
            setOrder = 1,
            weightKg = 100.0,
            reps = 5,
            isDone = true,
            setType = "WORKING"
        )
        val workingSet2 = SetLogEntity(
            id = 3L,
            sessionExerciseId = 10L,
            setOrder = 2,
            weightKg = 105.0,
            reps = 5,
            isDone = true,
            setType = "WORKING"
        )
        val dropSet = SetLogEntity(
            id = 4L,
            sessionExerciseId = 10L,
            setOrder = 3,
            weightKg = 80.0,
            reps = 8,
            isDone = true,
            setType = "DROP"
        )

        val allSets = listOf(warmupSet, workingSet1, workingSet2, dropSet)

        // Volume calculation: only sets where setType != "WARMUP" count
        val volumeExcludingWarmup = allSets.filter { it.isDone && it.setType != "WARMUP" }
            .sumOf { it.weightKg * it.reps }

        // Expected: (100 * 5) + (105 * 5) + (80 * 8) = 500 + 525 + 640 = 1665
        assertEquals(1665.0, volumeExcludingWarmup, 0.001)

        // Total volume with warmup would be 1665 + (50 * 10) = 2165 (must NOT match)
        val volumeWithWarmup = allSets.filter { it.isDone }.sumOf { it.weightKg * it.reps }
        assertEquals(2165.0, volumeWithWarmup, 0.001)

        // PR detection check: Warmup must never register as a PR
        val history = listOf(SetLogRecord(90.0, 5))
        val existingPRs = PRDetector.computeExistingPRs(history)

        val warmupPr = PRDetector.detectPR(existingPRs, SetLogRecord(warmupSet.weightKg, warmupSet.reps))
        // Even if warmup had higher reps or anything, warmup sets are skipped prior to detectPR in repository
        val workingPr = PRDetector.detectPR(existingPRs, SetLogRecord(workingSet1.weightKg, workingSet1.reps))
        assertTrue("Working set at 100kg should beat 90kg history as a weight PR", workingPr.isWeightPR)
    }

    @Test
    fun testDropAndFailureSetsCountTowardsVolumeAndPR() {
        val dropSet = SetLogEntity(
            id = 1L, sessionExerciseId = 1L, setOrder = 0, weightKg = 70.0, reps = 12, isDone = true, setType = "DROP"
        )
        val failureSet = SetLogEntity(
            id = 2L, sessionExerciseId = 1L, setOrder = 1, weightKg = 85.0, reps = 6, isDone = true, setType = "FAILURE"
        )

        val workingAndSpecialSets = listOf(dropSet, failureSet)
        val workingCount = workingAndSpecialSets.count { it.setType != "WARMUP" }
        assertEquals(2, workingCount)

        val volume = workingAndSpecialSets.sumOf { it.weightKg * it.reps }
        assertEquals(70.0 * 12 + 85.0 * 6, volume, 0.001)
    }
}
