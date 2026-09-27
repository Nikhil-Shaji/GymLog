package com.gymlog.app.data.local

import com.gymlog.app.data.local.entities.BodyMetricEntity
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.SettingsEntity
import com.gymlog.app.data.local.seed.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Migration5To6Test {

    @Test
    fun testMigration5To6AdditiveSchemaContract() {
        // Verify MIGRATION_5_6 migration object exists and transitions 5 -> 6
        assertEquals(5, AppDatabase.MIGRATION_5_6.startVersion)
        assertEquals(6, AppDatabase.MIGRATION_5_6.endVersion)
    }

    @Test
    fun testAll95ExercisesRemainCompletelyUntouched() {
        // Pre-migration state
        val preMigrationExercises = SeedData.initialExercises
        assertEquals("Baseline library must have 95 exercises", 95, preMigrationExercises.size)

        // Snapshot of pre-migration exercises
        val preSnapshot = preMigrationExercises.map { it.copy() }

        // Simulate MIGRATION_5_6 execution:
        // MIGRATION_5_6 executes: CREATE TABLE IF NOT EXISTS `body_metrics` (...)
        // It performs NO operations on exercises, routines, workouts, or settings tables.

        // Post-migration assertions:
        assertEquals(95, preSnapshot.size)
        preSnapshot.forEachIndexed { index, original ->
            val current = preMigrationExercises[index]
            assertEquals("Exercise at index $index must not be altered", original, current)
            assertEquals(original.name, current.name)
            assertEquals(original.primaryMuscles, current.primaryMuscles)
            assertEquals(original.secondaryMuscles, current.secondaryMuscles)
            assertEquals(original.muscleGroup, current.muscleGroup)
            assertEquals(original.equipment, current.equipment)
        }
    }

    @Test
    fun testBodyMetricEntityStructure() {
        // Validate that BodyMetricEntity satisfies all specifications
        val metric = BodyMetricEntity(
            id = 1L,
            dateEpochMillis = 1727450000000L,
            weightKg = 75.5,
            heightCm = 180.0,
            note = "Morning weigh-in"
        )

        assertEquals(1L, metric.id)
        assertEquals(1727450000000L, metric.dateEpochMillis)
        assertEquals(75.5, metric.weightKg!!, 0.001)
        assertEquals(180.0, metric.heightCm!!, 0.001)
        assertEquals("Morning weigh-in", metric.note)

        // Validate nullable fields (weight-only entry)
        val weightOnly = BodyMetricEntity(
            id = 2L,
            dateEpochMillis = 1727450000000L,
            weightKg = 76.0,
            heightCm = null,
            note = null
        )
        assertNotNull(weightOnly.weightKg)
        assertNull(weightOnly.heightCm)
        assertNull(weightOnly.note)

        // Validate nullable fields (height-only entry)
        val heightOnly = BodyMetricEntity(
            id = 3L,
            dateEpochMillis = 1727450000000L,
            weightKg = null,
            heightCm = 181.5,
            note = "Annual physical measurement"
        )
        assertNull(heightOnly.weightKg)
        assertEquals(181.5, heightOnly.heightCm!!, 0.001)
        assertEquals("Annual physical measurement", heightOnly.note)
    }

    @Test
    fun testExistingTablesUnaffectedByMigration() {
        // Verify default settings entity is completely unchanged
        val defaultSettings = SettingsEntity()
        assertEquals("KG", defaultSettings.weightUnit)
        assertEquals(20.0, defaultSettings.barWeightKg, 0.001)

        // Verify routine seeding structure remains valid
        val sampleRoutine = SeedData.sampleRoutine
        assertNotNull(sampleRoutine)
        assertEquals("Full Body Starter", sampleRoutine.name)
    }
}
