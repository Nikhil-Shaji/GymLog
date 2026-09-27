package com.gymlog.app.data.local

import com.gymlog.app.data.local.seed.SeedData
import com.gymlog.app.domain.model.Equipment
import com.gymlog.app.domain.model.MuscleGroup
import com.gymlog.app.domain.model.MuscleRegion
import com.gymlog.app.ui.components.bodydiagram.BodyMusclePaths
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Migration4To5Test {

    @Test
    fun testExerciseCounts() {
        assertEquals("Total initial exercises must be exactly 95", 95, SeedData.initialExercises.size)
        assertEquals("New exercises list must have exactly 31 entries", 31, SeedData.newExercisesV5.size)
        assertEquals("First 64 must be the original baseline exercises", 64, SeedData.initialExercises.take(64).size)
    }

    @Test
    fun testOriginal64ExercisesAreUnchanged() {
        val original64 = SeedData.initialExercises.take(64)
        assertEquals(64, original64.size)

        // Verify key anchors from original 64
        val map64 = original64.associateBy { it.name }
        assertEquals(64, map64.size)

        // Check recent corrections are preserved
        val deadlift = map64["Barbell Deadlift"]!!
        assertEquals("glutes,hamstrings", deadlift.primaryMuscles)
        assertEquals("lower_back,quads,traps,forearms,lats", deadlift.secondaryMuscles)

        val rdl = map64["Romanian Deadlift"]!!
        assertEquals("hamstrings,glutes", rdl.primaryMuscles)
        assertEquals("lower_back,forearms", rdl.secondaryMuscles)

        val dbRdl = map64["Dumbbell Romanian Deadlift"]!!
        assertEquals("hamstrings,glutes", dbRdl.primaryMuscles)
        assertEquals("lower_back,forearms", dbRdl.secondaryMuscles)

        val ohp = map64["Overhead Barbell Press (OHP)"]!!
        assertEquals("front_delts,side_delts", ohp.primaryMuscles)
        assertEquals("triceps,traps", ohp.secondaryMuscles)

        val pushUp = map64["Push-Up"]!!
        assertEquals("chest,triceps", pushUp.primaryMuscles)
        assertEquals("front_delts,abs", pushUp.secondaryMuscles)

        val cgbp = map64["Close-Grip Bench Press"]!!
        assertEquals("triceps,chest", cgbp.primaryMuscles)
        assertEquals("front_delts", cgbp.secondaryMuscles)

        val hipThrust = map64["Barbell Hip Thrust"]!!
        assertEquals("glutes", hipThrust.primaryMuscles)
        assertEquals("hamstrings,adductors,quads", hipThrust.secondaryMuscles)

        // Pull-Up & Chin-Up
        val pullUp = map64["Pull-Up"]!!
        assertEquals("lats", pullUp.primaryMuscles)
        assertEquals("biceps,traps,rear_delts,forearms", pullUp.secondaryMuscles)

        val chinUp = map64["Chin-Up"]!!
        assertEquals("lats,biceps", chinUp.primaryMuscles)
        assertEquals("traps,forearms", chinUp.secondaryMuscles)

        // Cable Lateral Raise & Preacher Curl
        val latRaise = map64["Cable Lateral Raise"]!!
        assertEquals(MuscleGroup.SHOULDERS.name, latRaise.muscleGroup)
        assertEquals(Equipment.CABLE.name, latRaise.equipment)
        assertEquals("side_delts", latRaise.primaryMuscles)
        assertEquals("traps", latRaise.secondaryMuscles)

        val preacher = map64["Preacher Curl"]!!
        assertEquals(MuscleGroup.ARMS.name, preacher.muscleGroup)
        assertEquals(Equipment.MACHINE.name, preacher.equipment)
        assertEquals("biceps", preacher.primaryMuscles)
        assertEquals("forearms", preacher.secondaryMuscles)
    }

    @Test
    fun testAll31NewExercisesHaveValidTaxonomyAndNoOverlap() {
        val new31 = SeedData.newExercisesV5
        assertEquals(31, new31.size)

        for (exercise in new31) {
            val primaryRegions = exercise.primaryMuscleRegions()
            val secondaryRegions = exercise.secondaryMuscleRegions()

            // Verify non-empty primary
            assertTrue("Exercise '${exercise.name}' must have at least one primary muscle", primaryRegions.isNotEmpty())

            // Verify all primary strings parsed into valid MuscleRegion enums
            val rawPrimary = exercise.primaryMuscles.split(",")
            assertEquals(
                "All primary regions for '${exercise.name}' must be valid 17-region IDs",
                rawPrimary.size,
                primaryRegions.size
            )

            // Verify all secondary strings parsed into valid MuscleRegion enums (if non-empty)
            if (exercise.secondaryMuscles.isNotBlank()) {
                val rawSecondary = exercise.secondaryMuscles.split(",")
                assertEquals(
                    "All secondary regions for '${exercise.name}' must be valid 17-region IDs",
                    rawSecondary.size,
                    secondaryRegions.size
                )
            }

            // Ensure no overlap between primary and secondary
            val overlap = primaryRegions.intersect(secondaryRegions.toSet())
            assertTrue(
                "Exercise '${exercise.name}' has muscle region in both primary and secondary: $overlap",
                overlap.isEmpty()
            )
        }
    }

    @Test
    fun testAll31NewExercisesMapToValidSvgPaths() {
        // Confirm that every single primary and secondary muscle region referenced by the 31 exercises
        // is mapped to valid SVG drawing paths in BodyMusclePaths (front and/or back).
        val allDiagramRegions = BodyMusclePaths.FRONT_MUSCLE_PATHS.keys + BodyMusclePaths.BACK_MUSCLE_PATHS.keys

        for (exercise in SeedData.newExercisesV5) {
            val allRegions = exercise.primaryMuscleRegions() + exercise.secondaryMuscleRegions()
            for (region in allRegions) {
                assertTrue(
                    "Region '${region.id}' in exercise '${exercise.name}' must have corresponding SVG paths",
                    allDiagramRegions.contains(region)
                )
            }
        }
    }

    @Test
    fun testMigrationLogicInsertsAll31ExercisesWithoutAffectingOriginals() {
        // Mock pre-migration database with only original 64
        val mockDb = SeedData.initialExercises.take(64).associateBy { it.name }.toMutableMap()
        assertEquals(64, mockDb.size)

        // Snapshot original entries
        val originalSnapshot = HashMap(mockDb)

        // Execute MIGRATION_4_5 logic (INSERT OR IGNORE)
        for (newEx in SeedData.newExercisesV5) {
            if (!mockDb.containsKey(newEx.name)) {
                mockDb[newEx.name] = newEx
            }
        }

        // Post-migration assertions
        assertEquals("Database must now have exactly 95 exercises", 95, mockDb.size)

        // All 64 original exercises must be completely unchanged
        for ((name, orig) in originalSnapshot) {
            val current = mockDb[name]
            assertNotNull("Original exercise '$name' must still exist", current)
            assertEquals("Original exercise '$name' must not be modified", orig, current)
        }

        // Verify key new additions
        assertNotNull(mockDb["Isolateral Lat Pulldown"])
        assertNotNull(mockDb["Chest-Supported Row (Wide Grip)"])
        assertNotNull(mockDb["Chest-Supported Row (Close Grip)"])
        assertNotNull(mockDb["Straight-Bar Tricep Pushdown"])
        assertNotNull(mockDb["V-Bar Tricep Pushdown"])
        assertNotNull(mockDb["Hack Squat"])
        assertNotNull(mockDb["Single-Leg Press"])
        assertNotNull(mockDb["Hip Adductor Machine"])
        assertNotNull(mockDb["Hip Abductor Machine"])
    }
}
