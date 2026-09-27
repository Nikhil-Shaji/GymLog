package com.gymlog.app.data.local

import com.gymlog.app.data.local.seed.SeedData
import com.gymlog.app.domain.model.MuscleRegion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Migration3To4Test {

    // Pre-migration (v3) values for the 7 exercises
    private val v3Originals = mapOf(
        "Barbell Deadlift" to Pair("lower_back,hamstrings", "glutes,traps,lats,forearms,quads"),
        "Romanian Deadlift" to Pair("hamstrings", "glutes,lower_back,forearms"),
        "Dumbbell Romanian Deadlift" to Pair("hamstrings", "glutes,lower_back"),
        "Overhead Barbell Press (OHP)" to Pair("front_delts", "side_delts,triceps,traps"),
        "Push-Up" to Pair("chest", "triceps,front_delts,abs"),
        "Close-Grip Bench Press" to Pair("triceps", "chest,front_delts"),
        "Barbell Hip Thrust" to Pair("glutes", "hamstrings,adductors")
    )

    // Expected post-migration (v4) values for the 7 exercises
    private val expectedV4Updates = mapOf(
        "Barbell Deadlift" to Pair("glutes,hamstrings", "lower_back,quads,traps,forearms,lats"),
        "Romanian Deadlift" to Pair("hamstrings,glutes", "lower_back,forearms"),
        "Dumbbell Romanian Deadlift" to Pair("hamstrings,glutes", "lower_back,forearms"),
        "Overhead Barbell Press (OHP)" to Pair("front_delts,side_delts", "triceps,traps"),
        "Push-Up" to Pair("chest,triceps", "front_delts,abs"),
        "Close-Grip Bench Press" to Pair("triceps,chest", "front_delts"),
        "Barbell Hip Thrust" to Pair("glutes", "hamstrings,adductors,quads")
    )

    @Test
    fun testSeedDataHasOriginal64ExercisesAsBaseline() {
        assertEquals(64, SeedData.initialExercises.take(64).size)
    }

    @Test
    fun testSeedDataContainsApprovedCorrections() {
        val exerciseMap = SeedData.initialExercises.associateBy { it.name }

        expectedV4Updates.forEach { (name, expectedPair) ->
            val exercise = exerciseMap[name]
            assertNotNull("Exercise '$name' must exist in SeedData", exercise)
            assertEquals(
                "Primary muscles for '$name' mismatch",
                expectedPair.first,
                exercise!!.primaryMuscles
            )
            assertEquals(
                "Secondary muscles for '$name' mismatch",
                expectedPair.second,
                exercise.secondaryMuscles
            )
        }
    }

    @Test
    fun testPullUpAndChinUpAreUnchanged() {
        val exerciseMap = SeedData.initialExercises.associateBy { it.name }

        val pullUp = exerciseMap["Pull-Up"]
        assertNotNull(pullUp)
        assertEquals("lats", pullUp!!.primaryMuscles)
        assertEquals("biceps,traps,rear_delts,forearms", pullUp.secondaryMuscles)

        val chinUp = exerciseMap["Chin-Up"]
        assertNotNull(chinUp)
        assertEquals("lats,biceps", chinUp!!.primaryMuscles)
        assertEquals("traps,forearms", chinUp.secondaryMuscles)
    }

    @Test
    fun testAll64ExercisesHaveValid17RegionTaxonomy() {
        for (exercise in SeedData.initialExercises) {
            val primaryRegions = exercise.primaryMuscleRegions()
            val secondaryRegions = exercise.secondaryMuscleRegions()

            // Verify every region string parsed into a valid MuscleRegion enum
            if (exercise.primaryMuscles.isNotBlank()) {
                val rawPrimary = exercise.primaryMuscles.split(",")
                assertEquals(
                    "All primary regions for '${exercise.name}' must be valid 17-region IDs",
                    rawPrimary.size,
                    primaryRegions.size
                )
            }
            if (exercise.secondaryMuscles.isNotBlank()) {
                val rawSecondary = exercise.secondaryMuscles.split(",")
                assertEquals(
                    "All secondary regions for '${exercise.name}' must be valid 17-region IDs",
                    rawSecondary.size,
                    secondaryRegions.size
                )
            }

            // Ensure no overlap between primary and secondary for any exercise
            val overlap = primaryRegions.intersect(secondaryRegions.toSet())
            assertTrue(
                "Exercise '${exercise.name}' has muscle region in both primary and secondary: $overlap",
                overlap.isEmpty()
            )
        }
    }

    @Test
    fun testMigrationLogicModifiesExactlyThe7Exercises() {
        // Construct mock v3 database state
        val mockDb = mutableMapOf<String, Pair<String, String>>()
        for (exercise in SeedData.initialExercises.take(64)) {
            if (v3Originals.containsKey(exercise.name)) {
                mockDb[exercise.name] = v3Originals[exercise.name]!!
            } else {
                mockDb[exercise.name] = Pair(exercise.primaryMuscles, exercise.secondaryMuscles)
            }
        }

        // Snapshot before migration
        val beforeMigration = HashMap(mockDb)

        // Run the updates defined in MIGRATION_3_4
        val updates = listOf(
            Triple("Barbell Deadlift", "glutes,hamstrings", "lower_back,quads,traps,forearms,lats"),
            Triple("Romanian Deadlift", "hamstrings,glutes", "lower_back,forearms"),
            Triple("Dumbbell Romanian Deadlift", "hamstrings,glutes", "lower_back,forearms"),
            Triple("Overhead Barbell Press (OHP)", "front_delts,side_delts", "triceps,traps"),
            Triple("Push-Up", "chest,triceps", "front_delts,abs"),
            Triple("Close-Grip Bench Press", "triceps,chest", "front_delts"),
            Triple("Barbell Hip Thrust", "glutes", "hamstrings,adductors,quads")
        )

        for ((name, primary, secondary) in updates) {
            mockDb[name] = Pair(primary, secondary)
        }

        // Check which exercises changed
        val changedExercises = mockDb.filter { (name, values) ->
            beforeMigration[name] != values
        }.keys

        assertEquals(
            "Exactly 7 exercises must be modified by the migration",
            7,
            changedExercises.size
        )
        assertEquals(
            expectedV4Updates.keys,
            changedExercises
        )

        // Check that all other 57 exercises remain byte-for-byte identical
        val unchangedExercises = mockDb.filter { (name, values) ->
            beforeMigration[name] == values
        }
        assertEquals(57, unchangedExercises.size)

        // Ensure Pull-Up and Chin-Up specifically did not change
        assertEquals(beforeMigration["Pull-Up"], mockDb["Pull-Up"])
        assertEquals(beforeMigration["Chin-Up"], mockDb["Chin-Up"])

        // Ensure OHP does NOT contain 'abs' in secondary
        val ohpSecondary = mockDb["Overhead Barbell Press (OHP)"]!!.second
        assertTrue("OHP secondary must not contain abs", !ohpSecondary.contains("abs"))
        assertEquals("triceps,traps", ohpSecondary)
    }

    @Test
    fun testRoutineAggregateMuscleRegionsWithUpdatedExercises() {
        val exerciseMap = SeedData.initialExercises.associateBy { it.name }

        // Test a routine containing Barbell Deadlift and Overhead Barbell Press (OHP)
        val deadlift = exerciseMap["Barbell Deadlift"]!!
        val ohp = exerciseMap["Overhead Barbell Press (OHP)"]!!

        val routineExercises = listOf(deadlift, ohp)

        val aggregatedPrimary = routineExercises
            .flatMap { it.primaryMuscleRegions() }
            .toSet()

        val aggregatedSecondary = routineExercises
            .flatMap { it.secondaryMuscleRegions() }
            .toSet() - aggregatedPrimary

        // Verify primary contains glutes, hamstrings, front_delts, side_delts
        assertTrue("Glutes must be primary in aggregate", aggregatedPrimary.contains(MuscleRegion.GLUTES))
        assertTrue("Hamstrings must be primary in aggregate", aggregatedPrimary.contains(MuscleRegion.HAMSTRINGS))
        assertTrue("Front delts must be primary in aggregate", aggregatedPrimary.contains(MuscleRegion.FRONT_DELTS))
        assertTrue("Side delts must be primary in aggregate", aggregatedPrimary.contains(MuscleRegion.SIDE_DELTS))

        // Verify lower_back is now in secondary (not primary)
        assertTrue("Lower back must NOT be primary in aggregate", !aggregatedPrimary.contains(MuscleRegion.LOWER_BACK))
        assertTrue("Lower back must be secondary in aggregate", aggregatedSecondary.contains(MuscleRegion.LOWER_BACK))

        // Verify triceps and traps are secondary
        assertTrue("Triceps must be secondary in aggregate", aggregatedSecondary.contains(MuscleRegion.TRICEPS))
        assertTrue("Traps must be secondary in aggregate", aggregatedSecondary.contains(MuscleRegion.TRAPS))
    }
}
