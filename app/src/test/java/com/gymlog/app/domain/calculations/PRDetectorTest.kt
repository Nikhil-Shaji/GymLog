package com.gymlog.app.domain.calculations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PRDetectorTest {

    @Test
    fun testExistingPRComputation() {
        val history = listOf(
            SetLogRecord(weightKg = 80.0, reps = 10), // e1RM = 80 * (1 + 10/30) = 106.7, vol = 800
            SetLogRecord(weightKg = 100.0, reps = 3), // e1RM = 100 * (1 + 3/30) = 110.0, vol = 300
            SetLogRecord(weightKg = 90.0, reps = 8)   // e1RM = 90 * (1 + 8/30) = 114.0, vol = 720
        )

        val prs = PRDetector.computeExistingPRs(history)
        assertEquals(100.0, prs.maxWeightKg, 0.001)
        assertEquals(114.0, prs.maxEstimated1RMKg, 0.05)
        assertEquals(800.0, prs.maxVolumeKg, 0.001)
    }

    @Test
    fun testDetectPRWeight() {
        val existing = ExercisePRs(maxWeightKg = 100.0, maxEstimated1RMKg = 120.0, maxVolumeKg = 800.0)
        val newSet = SetLogRecord(weightKg = 105.0, reps = 1) // Weight PR!

        val breakdown = PRDetector.detectPR(existing, newSet)
        assertTrue(breakdown.isWeightPR)
        assertFalse(breakdown.is1RMPR)
        assertFalse(breakdown.isVolumePR)
        assertTrue(breakdown.isAnyPR)
    }

    @Test
    fun testDetectPRVolume() {
        val existing = ExercisePRs(maxWeightKg = 100.0, maxEstimated1RMKg = 120.0, maxVolumeKg = 800.0)
        val newSet = SetLogRecord(weightKg = 75.0, reps = 12) // vol = 900 -> Volume PR!

        val breakdown = PRDetector.detectPR(existing, newSet)
        assertFalse(breakdown.isWeightPR)
        assertFalse(breakdown.is1RMPR)
        assertTrue(breakdown.isVolumePR)
        assertTrue(breakdown.isAnyPR)
    }

    @Test
    fun testNoPR() {
        val existing = ExercisePRs(maxWeightKg = 100.0, maxEstimated1RMKg = 120.0, maxVolumeKg = 800.0)
        val newSet = SetLogRecord(weightKg = 60.0, reps = 5)

        val breakdown = PRDetector.detectPR(existing, newSet)
        assertFalse(breakdown.isAnyPR)
    }
}
