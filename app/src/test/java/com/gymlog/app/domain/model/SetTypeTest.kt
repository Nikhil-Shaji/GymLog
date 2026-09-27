package com.gymlog.app.domain.model

import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.domain.calculations.UnitConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetTypeTest {

    @Test
    fun testSetTypeProperties() {
        assertEquals("Working Set", SetType.WORKING.label)
        assertEquals("", SetType.WORKING.shortBadge)
        assertFalse(SetType.WORKING.isWarmup)
        assertTrue(SetType.WORKING.countsTowardsVolumeAndPR)

        assertEquals("Warm-up Set", SetType.WARMUP.label)
        assertEquals("W", SetType.WARMUP.shortBadge)
        assertTrue(SetType.WARMUP.isWarmup)
        assertFalse(SetType.WARMUP.countsTowardsVolumeAndPR)

        assertEquals("Drop Set", SetType.DROP.label)
        assertEquals("D", SetType.DROP.shortBadge)
        assertFalse(SetType.DROP.isWarmup)
        assertTrue(SetType.DROP.countsTowardsVolumeAndPR)

        assertEquals("To Failure", SetType.FAILURE.label)
        assertEquals("F", SetType.FAILURE.shortBadge)
        assertFalse(SetType.FAILURE.isWarmup)
        assertTrue(SetType.FAILURE.countsTowardsVolumeAndPR)
    }

    @Test
    fun testSetTypeFromStringAndValidation() {
        assertEquals(SetType.WORKING, SetType.fromString("WORKING"))
        assertEquals(SetType.WORKING, SetType.fromString("working"))
        assertEquals(SetType.WARMUP, SetType.fromString("WARMUP"))
        assertEquals(SetType.DROP, SetType.fromString("DROP"))
        assertEquals(SetType.FAILURE, SetType.fromString("FAILURE"))
        // Fallback for null or unknown
        assertEquals(SetType.WORKING, SetType.fromString(null))
        assertEquals(SetType.WORKING, SetType.fromString("UNKNOWN_TYPE"))

        assertTrue(SetType.isValid("WORKING"))
        assertTrue(SetType.isValid("WARMUP"))
        assertTrue(SetType.isValid("DROP"))
        assertTrue(SetType.isValid("FAILURE"))
        assertTrue(SetType.isValid("working"))
        assertFalse(SetType.isValid(null))
        assertFalse(SetType.isValid("INVALID"))
    }

    @Test
    fun testGhostHintPartitioning_warmupsDoNotPolluteWorkingSets() {
        // Previous session had 1 warmup set (40kg x 10) and 2 working sets (80kg x 8, 85kg x 6)
        val prevSessionSets = listOf(
            SetLogEntity(id = 1, sessionExerciseId = 1, setOrder = 0, weightKg = 40.0, reps = 10, isDone = true, setType = "WARMUP"),
            SetLogEntity(id = 2, sessionExerciseId = 1, setOrder = 1, weightKg = 80.0, reps = 8, isDone = true, setType = "WORKING"),
            SetLogEntity(id = 3, sessionExerciseId = 1, setOrder = 2, weightKg = 85.0, reps = 6, isDone = true, setType = "WORKING")
        )

        val prevWarmups = prevSessionSets.filter { it.setType == "WARMUP" }
        val prevWorkings = prevSessionSets.filter { it.setType != "WARMUP" }

        // Current session has 1 warmup set, 2 working sets
        val currentSets = listOf(
            SetLogEntity(id = 11, sessionExerciseId = 2, setOrder = 0, weightKg = 0.0, reps = 0, isDone = false, setType = "WARMUP"),
            SetLogEntity(id = 12, sessionExerciseId = 2, setOrder = 1, weightKg = 0.0, reps = 0, isDone = false, setType = "WORKING"),
            SetLogEntity(id = 13, sessionExerciseId = 2, setOrder = 2, weightKg = 0.0, reps = 0, isDone = false, setType = "WORKING")
        )

        var currentWarmupIndex = 0
        var currentWorkingIndex = 0

        val resolvedHints = currentSets.map { setLog ->
            val isWarmup = setLog.setType == "WARMUP"
            val prevSet = if (isWarmup) {
                val idx = currentWarmupIndex++
                prevWarmups.getOrNull(idx) ?: prevWarmups.lastOrNull()
            } else {
                val idx = currentWorkingIndex++
                prevWorkings.getOrNull(idx) ?: prevWorkings.lastOrNull()
            }
            prevSet?.let { "${it.weightKg.toInt()}x${it.reps}" } ?: "-"
        }

        // Set 0 (warmup) should match previous warmup: 40x10
        assertEquals("40x10", resolvedHints[0])
        // Set 1 (working 1) should match previous working set 1: 80x8 (NOT 40x10!)
        assertEquals("80x8", resolvedHints[1])
        // Set 2 (working 2) should match previous working set 2: 85x6
        assertEquals("85x6", resolvedHints[2])
    }

    @Test
    fun testGhostHintPartitioning_noPreviousWarmupsLeavesWarmupGhostEmpty() {
        // Previous session had ONLY working sets (no warmups logged)
        val prevSessionSets = listOf(
            SetLogEntity(id = 1, sessionExerciseId = 1, setOrder = 0, weightKg = 100.0, reps = 5, isDone = true, setType = "WORKING")
        )

        val prevWarmups = prevSessionSets.filter { it.setType == "WARMUP" }
        val prevWorkings = prevSessionSets.filter { it.setType != "WARMUP" }

        // Current session starts with a warmup set
        val currentWarmupSet = SetLogEntity(id = 10, sessionExerciseId = 2, setOrder = 0, weightKg = 0.0, reps = 0, isDone = false, setType = "WARMUP")
        val currentWorkingSet = SetLogEntity(id = 11, sessionExerciseId = 2, setOrder = 1, weightKg = 0.0, reps = 0, isDone = false, setType = "WORKING")

        val prevWarmupMatch = prevWarmups.getOrNull(0) ?: prevWarmups.lastOrNull()
        val prevWorkingMatch = prevWorkings.getOrNull(0) ?: prevWorkings.lastOrNull()

        // Warmup match MUST be null, preventing 100kg from leaking into warmup hint!
        assertNull("Previous working set must NOT leak into warmup set hint", prevWarmupMatch)
        // Working set matches 100kg working set
        assertNotNull(prevWorkingMatch)
        assertEquals(100.0, prevWorkingMatch!!.weightKg, 0.001)
    }
}
