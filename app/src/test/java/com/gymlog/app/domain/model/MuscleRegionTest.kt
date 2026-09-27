package com.gymlog.app.domain.model

import com.gymlog.app.data.local.entities.ExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleRegionTest {

    @Test
    fun testAll17RegionsExistAndHaveUniqueIds() {
        val allRegions = MuscleRegion.entries
        assertEquals("There must be exactly 17 muscle regions", 17, allRegions.size)

        val uniqueIds = allRegions.map { it.id }.toSet()
        assertEquals("All 17 regions must have unique IDs", 17, uniqueIds.size)

        val expectedIds = listOf(
            "chest", "front_delts", "side_delts", "rear_delts",
            "biceps", "triceps", "forearms", "abs", "obliques",
            "lats", "traps", "lower_back", "glutes", "quads",
            "hamstrings", "calves", "adductors"
        )
        for (expected in expectedIds) {
            assertNotNull("Region with id '$expected' must exist", MuscleRegion.fromId(expected))
        }
    }

    @Test
    fun testParseCommaSeparated() {
        val csv = "chest, front_delts, side_delts"
        val parsed = MuscleRegion.parseCommaSeparated(csv)
        assertEquals(3, parsed.size)
        assertEquals(MuscleRegion.CHEST, parsed[0])
        assertEquals(MuscleRegion.FRONT_DELTS, parsed[1])
        assertEquals(MuscleRegion.SIDE_DELTS, parsed[2])
    }

    @Test
    fun testParseEmptyAndNull() {
        assertTrue(MuscleRegion.parseCommaSeparated(null).isEmpty())
        assertTrue(MuscleRegion.parseCommaSeparated("").isEmpty())
        assertTrue(MuscleRegion.parseCommaSeparated("   ").isEmpty())
    }

    @Test
    fun testRoundTrip() {
        val original = listOf(MuscleRegion.LATS, MuscleRegion.TRAPS, MuscleRegion.REAR_DELTS)
        val csv = MuscleRegion.toCommaSeparated(original)
        assertEquals("lats,traps,rear_delts", csv)

        val restored = MuscleRegion.parseCommaSeparated(csv)
        assertEquals(original, restored)
    }

    @Test
    fun testExerciseEntityExtensions() {
        val exercise = ExerciseEntity(
            name = "Incline Dumbbell Bench Press",
            muscleGroup = "CHEST",
            equipment = "DUMBBELL",
            primaryMuscles = "chest,front_delts",
            secondaryMuscles = "triceps"
        )

        val primary = exercise.primaryMuscleRegions()
        assertEquals(2, primary.size)
        assertEquals(listOf(MuscleRegion.CHEST, MuscleRegion.FRONT_DELTS), primary)

        val secondary = exercise.secondaryMuscleRegions()
        assertEquals(1, secondary.size)
        assertEquals(listOf(MuscleRegion.TRICEPS), secondary)
    }

    @Test
    fun testMuscleMapStyleDefaultAndParsing() {
        assertEquals(MuscleMapStyle.STYLE_2D, MuscleMapStyle.fromString("2D"))
        assertEquals(MuscleMapStyle.STYLE_2D, MuscleMapStyle.fromString("STYLE_2D"))
        assertEquals(MuscleMapStyle.STYLE_2D, MuscleMapStyle.fromString(null))
        assertEquals(MuscleMapStyle.STYLE_2D, MuscleMapStyle.fromString("unknown"))

        assertEquals(MuscleMapStyle.STYLE_3D, MuscleMapStyle.fromString("3D"))
        assertEquals(MuscleMapStyle.STYLE_3D, MuscleMapStyle.fromString("STYLE_3D"))
        assertEquals(MuscleMapStyle.STYLE_3D, MuscleMapStyle.fromString("3d"))
    }

    @Test
    fun testRoutineMuscleAggregationMerge() {
        val benchPress = ExerciseEntity(
            id = 1,
            name = "Barbell Bench Press",
            muscleGroup = "CHEST",
            equipment = "BARBELL",
            primaryMuscles = "chest",
            secondaryMuscles = "front_delts,triceps"
        )
        val overheadPress = ExerciseEntity(
            id = 2,
            name = "Overhead Press",
            muscleGroup = "SHOULDERS",
            equipment = "BARBELL",
            primaryMuscles = "front_delts,side_delts",
            secondaryMuscles = "triceps,traps"
        )

        val exercises = listOf(benchPress, overheadPress)
        val aggregatedPrimary = exercises.flatMap { it.primaryMuscleRegions() }.toSet()
        // Secondary excludes anything that is already primary
        val aggregatedSecondary = exercises.flatMap { it.secondaryMuscleRegions() }
            .filter { it !in aggregatedPrimary }
            .toSet()

        // front_delts is primary in overheadPress, so it must be in primary and NOT in secondary
        assertTrue(aggregatedPrimary.contains(MuscleRegion.CHEST))
        assertTrue(aggregatedPrimary.contains(MuscleRegion.FRONT_DELTS))
        assertTrue(aggregatedPrimary.contains(MuscleRegion.SIDE_DELTS))
        assertEquals(3, aggregatedPrimary.size)

        assertTrue(aggregatedSecondary.contains(MuscleRegion.TRICEPS))
        assertTrue(aggregatedSecondary.contains(MuscleRegion.TRAPS))
        assertTrue(!aggregatedSecondary.contains(MuscleRegion.FRONT_DELTS))
        assertEquals(2, aggregatedSecondary.size)
    }
}
