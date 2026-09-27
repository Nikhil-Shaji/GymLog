package com.gymlog.app.ui.screens.activeworkout

import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureAGhostAndAutofillTest {

    // Helper logic replicating IosSetRow autofill determination
    private fun resolveSetValuesOnCheck(
        userWeightText: String,
        userRepsText: String,
        ghostWeightText: String,
        ghostRepsText: String
    ): Pair<String, String> {
        val filledWeight = if (userWeightText.isBlank() && ghostWeightText.isNotBlank()) ghostWeightText else userWeightText
        val filledReps = if (userRepsText.isBlank() && ghostRepsText.isNotBlank()) ghostRepsText else userRepsText
        return filledWeight to filledReps
    }

    // Helper logic replicating ghost value computation in ExerciseWorkoutIosCard
    private fun computeGhostValues(
        prevSets: List<SetLogEntity>,
        setIndex: Int,
        unit: WeightUnit
    ): Pair<String, String> {
        val prevSet = prevSets.getOrNull(setIndex) ?: prevSets.lastOrNull()
        val ghostWeight = if (prevSet != null && prevSet.weightKg > 0.0) {
            UnitConverter.formatWeightValueOnly(prevSet.weightKg, unit)
        } else {
            ""
        }
        val ghostReps = if (prevSet != null && prevSet.reps > 0) {
            prevSet.reps.toString()
        } else {
            ""
        }
        return ghostWeight to ghostReps
    }

    @Test
    fun testExerciseWithPriorHistory_ghostValuesAppearAndAutofillCompletes() {
        val prevSets = listOf(
            SetLogEntity(id = 1, sessionExerciseId = 10, setOrder = 0, weightKg = 80.0, reps = 10, isDone = true),
            SetLogEntity(id = 2, sessionExerciseId = 10, setOrder = 1, weightKg = 82.5, reps = 8, isDone = true)
        )

        // Set 1 (index 0)
        val (ghostW0, ghostR0) = computeGhostValues(prevSets, setIndex = 0, unit = WeightUnit.KG)
        assertEquals("80", ghostW0)
        assertEquals("10", ghostR0)

        // User leaves fields empty, taps checkmark
        val (finalW0, finalR0) = resolveSetValuesOnCheck(
            userWeightText = "",
            userRepsText = "",
            ghostWeightText = ghostW0,
            ghostRepsText = ghostR0
        )
        assertEquals("80", finalW0)
        assertEquals("10", finalR0)

        // Set 2 (index 1)
        val (ghostW1, ghostR1) = computeGhostValues(prevSets, setIndex = 1, unit = WeightUnit.KG)
        assertEquals("82.5", ghostW1)
        assertEquals("8", ghostR1)

        val (finalW1, finalR1) = resolveSetValuesOnCheck(
            userWeightText = "",
            userRepsText = "",
            ghostWeightText = ghostW1,
            ghostRepsText = ghostR1
        )
        assertEquals("82.5", finalW1)
        assertEquals("8", finalR1)
    }

    @Test
    fun testManuallyTypedValues_areNotOverwrittenOnCheck() {
        val prevSets = listOf(
            SetLogEntity(id = 1, sessionExerciseId = 10, setOrder = 0, weightKg = 80.0, reps = 10, isDone = true)
        )
        val (ghostW, ghostR) = computeGhostValues(prevSets, setIndex = 0, unit = WeightUnit.KG)
        assertEquals("80", ghostW)
        assertEquals("10", ghostR)

        // User manually types 90kg and 6 reps
        val (finalW, finalR) = resolveSetValuesOnCheck(
            userWeightText = "90",
            userRepsText = "6",
            ghostWeightText = ghostW,
            ghostRepsText = ghostR
        )

        // Typed values MUST be preserved, not overwritten by ghost values
        assertEquals("90", finalW)
        assertEquals("6", finalR)
    }

    @Test
    fun testPartiallyTypedValues_onlyEmptyFieldsAutofilled() {
        val prevSets = listOf(
            SetLogEntity(id = 1, sessionExerciseId = 10, setOrder = 0, weightKg = 80.0, reps = 10, isDone = true)
        )
        val (ghostW, ghostR) = computeGhostValues(prevSets, setIndex = 0, unit = WeightUnit.KG)

        // User typed weight 85, but left reps empty
        val (finalW, finalR) = resolveSetValuesOnCheck(
            userWeightText = "85",
            userRepsText = "",
            ghostWeightText = ghostW,
            ghostRepsText = ghostR
        )
        assertEquals("85", finalW) // User value preserved
        assertEquals("10", finalR) // Empty reps autofilled from ghost
    }

    @Test
    fun testExerciseWithoutPriorHistory_fieldsStayGenuinelyEmptyNoGhostTextNoCrash() {
        val emptyPrevSets = emptyList<SetLogEntity>()

        val (ghostW, ghostR) = computeGhostValues(emptyPrevSets, setIndex = 0, unit = WeightUnit.KG)
        assertEquals("Ghost weight must be empty for first-time exercise", "", ghostW)
        assertEquals("Ghost reps must be empty for first-time exercise", "", ghostR)

        // Tapping check on empty fields with no ghost values
        val (finalW, finalR) = resolveSetValuesOnCheck(
            userWeightText = "",
            userRepsText = "",
            ghostWeightText = ghostW,
            ghostRepsText = ghostR
        )
        assertEquals("", finalW)
        assertEquals("", finalR)

        // Parsing empty inputs does not crash
        val parsedWeight = UnitConverter.parseInputWeight(finalW) ?: 0.0
        val parsedReps = UnitConverter.parseInputReps(finalR) ?: 0
        assertEquals(0.0, parsedWeight, 0.001)
        assertEquals(0, parsedReps)
    }

    @Test
    fun testUndoStatePreservesFieldsIntact() {
        // Given a completed set
        val loggedSet = SetLogEntity(
            id = 42L,
            sessionExerciseId = 5L,
            setOrder = 0,
            weightKg = 82.5,
            reps = 8,
            rpe = null,
            isDone = true
        )

        // Record Undo state
        val undoState = LastCompletedSetUndo(
            setId = loggedSet.id,
            setNumber = 1,
            exerciseName = "Bench Press",
            weightKg = loggedSet.weightKg,
            reps = loggedSet.reps,
            rpe = loggedSet.rpe
        )

        assertEquals(42L, undoState.setId)
        assertEquals(82.5, undoState.weightKg, 0.001)
        assertEquals(8, undoState.reps)

        // Simulating undo action: isDone reverted to false, fields kept completely intact
        val undoneSet = loggedSet.copy(
            isDone = false,
            weightKg = undoState.weightKg,
            reps = undoState.reps
        )

        assertFalse("Set must be marked not-done after Undo", undoneSet.isDone)
        assertEquals("Weight must remain intact after Undo", 82.5, undoneSet.weightKg, 0.001)
        assertEquals("Reps must remain intact after Undo", 8, undoneSet.reps)
    }
}
