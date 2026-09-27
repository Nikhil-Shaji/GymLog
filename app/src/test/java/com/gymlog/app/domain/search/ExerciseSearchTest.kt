package com.gymlog.app.domain.search

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseSearchTest {

    @Test
    fun `blank and empty queries match everything`() {
        assertTrue(ExerciseSearch.matches("Bench Press", ""))
        assertTrue(ExerciseSearch.matches("Bench Press", "   "))
    }

    @Test
    fun `out of order token matching works`() {
        assertTrue(ExerciseSearch.matches("Cable Lateral Raise", "lat raise"))
        assertTrue(ExerciseSearch.matches("Cable Lateral Raise", "cable raise"))
        assertTrue(ExerciseSearch.matches("Cable Lateral Raise", "raise cable"))
        assertTrue(ExerciseSearch.matches("Cable Lateral Raise", "raise lat cable"))
        assertTrue(ExerciseSearch.matches("Dumbbell Lateral Raise", "lat raise"))
        assertTrue(ExerciseSearch.matches("Machine Lateral Raise", "lat raise"))
    }

    @Test
    fun `morphological normalization handles singular and plural variations`() {
        // tricep <-> triceps
        assertTrue(ExerciseSearch.matches("Triceps Rope Pushdown", "tricep pushdown"))
        assertTrue(ExerciseSearch.matches("Triceps Rope Pushdown", "triceps pushdown"))
        assertTrue(ExerciseSearch.matches("Straight-Bar Tricep Pushdown", "tricep pushdown"))
        assertTrue(ExerciseSearch.matches("Straight-Bar Tricep Pushdown", "triceps pushdown"))
        assertTrue(ExerciseSearch.matches("V-Bar Tricep Pushdown", "tricep pushdown"))
        assertTrue(ExerciseSearch.matches("V-Bar Tricep Pushdown", "triceps pushdown"))

        // bicep <-> biceps
        assertTrue(ExerciseSearch.matches("Cable Bicep Curl", "bicep curl"))
        assertTrue(ExerciseSearch.matches("Cable Bicep Curl", "biceps curl"))

        // delt <-> delts
        assertTrue(ExerciseSearch.matches("Cable Rear Delt Fly", "delts"))
        assertTrue(ExerciseSearch.matches("Cable Rear Delt Fly", "delt fly"))

        // calf <-> calves
        assertTrue(ExerciseSearch.matches("Standing Calf Raise", "calves raise"))
        assertTrue(ExerciseSearch.matches("Standing Calf Raise", "calf raise"))
    }

    @Test
    fun `short tokens are protected against mid-word substring false positives`() {
        // "ab" should match word prefixes like "Ab" or "Abdominal"
        assertTrue(ExerciseSearch.matches("Ab Wheel Rollout", "ab"))
        assertTrue(ExerciseSearch.matches("Machine Abdominal Crunch", "ab"))

        // "ab" must NOT match "Cable" or "Barbell"
        assertFalse(ExerciseSearch.matches("Cable Crossover", "ab"))
        assertFalse(ExerciseSearch.matches("Barbell Bench Press", "ab"))
    }

    @Test
    fun `punctuation and hyphens are handled gracefully`() {
        assertTrue(ExerciseSearch.matches("Push-Up", "push up"))
        assertTrue(ExerciseSearch.matches("Push-Up", "push-up"))
        assertTrue(ExerciseSearch.matches("Push-Up", "pushup"))
        assertTrue(ExerciseSearch.matches("Chest-Supported Seated Row, Wide-Grip", "chest supported row"))
    }

    @Test
    fun `nonsense queries do not match`() {
        assertFalse(ExerciseSearch.matches("Barbell Bench Press", "xyzxyz"))
        assertFalse(ExerciseSearch.matches("Cable Lateral Raise", "asdfgh"))
    }
}
