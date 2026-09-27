package com.gymlog.app.domain.calculations

import com.gymlog.app.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PlateCalculatorTest {

    @Test
    fun testExactTargetWeight_defaultPlatesWith20kgBar() {
        // Target = 82.5 kg, Bar = 20.0 kg
        // Weight to load = 62.5 kg -> 31.25 kg per side
        // Default plates: [25, 20, 15, 10, 5, 2.5, 1.25]
        // 31.25 greedily: 1x25 + 1x5 + 1x1.25 = 31.25 kg per side
        val result = PlateCalculator.calculate(
            targetWeightKg = 82.5,
            barWeightKg = 20.0,
            availablePlatesKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
        )

        assertTrue("Calculation should be exact", result.isExact)
        assertEquals(82.5, result.achievedWeightKg, 0.001)
        assertEquals(31.25, result.perSideTargetKg, 0.001)
        assertEquals(3, result.platesPerSide.size)

        val totalPlatesPerSide = result.platesPerSide.sumOf { it.plateWeightKg * it.count }
        assertEquals(31.25, totalPlatesPerSide, 0.001)
        // 20kg bar + 2 * 31.25 = 82.5kg total
        assertEquals(82.5, 20.0 + totalPlatesPerSide * 2.0, 0.001)
    }

    @Test
    fun testExactTargetWeight_withMax20kgPlates() {
        // Target = 82.5 kg, Bar = 20.0 kg
        // Plates without 25kg: [20, 15, 10, 5, 2.5, 1.25]
        // Per side target = (82.5 - 20) / 2 = 31.25 kg
        // Greedily: 1x 20kg + 1x 10kg + 1x 1.25kg = 31.25 kg per side!
        // Doubled: 31.25 * 2 = 62.5 kg plates + 20 kg bar = 82.5 kg total!
        val result = PlateCalculator.calculate(
            targetWeightKg = 82.5,
            barWeightKg = 20.0,
            availablePlatesKg = listOf(20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
        )

        assertTrue("Calculation should be exact", result.isExact)
        assertEquals(82.5, result.achievedWeightKg, 0.001)
        assertEquals(31.25, result.perSideTargetKg, 0.001)

        val plateMap = result.platesPerSide.associate { it.plateWeightKg to it.count }
        assertEquals(1, plateMap[20.0])
        assertEquals(1, plateMap[10.0])
        assertEquals(1, plateMap[1.25])

        val totalPlates = result.platesPerSide.sumOf { it.plateWeightKg * it.count }
        assertEquals(31.25, totalPlates, 0.001)
        assertEquals(82.5, 20.0 + totalPlates * 2.0, 0.001)
    }

    @Test
    fun testUnrepresentableWeight_without125Plates_showsClosestApproximationNoCrash() {
        // Target = 82.5 kg, Bar = 20.0 kg
        // Available plates without 1.25: [20.0, 15.0, 10.0, 5.0, 2.5]
        // 62.5 kg to load / 2 = 31.25 kg per side.
        // Cannot make 1.25 with only 2.5 min plate.
        val result = PlateCalculator.calculate(
            targetWeightKg = 82.5,
            barWeightKg = 20.0,
            availablePlatesKg = listOf(20.0, 15.0, 10.0, 5.0, 2.5)
        )

        assertFalse("Must be marked as not exact / approximation", result.isExact)
        assertTrue("Achieved weight must be close to target", abs(result.achievedWeightKg - 82.5) <= 2.5)
        assertTrue("Plates per side must not be empty", result.platesPerSide.isNotEmpty())
    }

    @Test
    fun testPoundsDisplay_computesCorrectlyAgainstStoredKg() {
        // User is using LB mode.
        // Suppose user enters 185 lb on barbell.
        val targetWeightKg = UnitConverter.displayToKg(185.0, WeightUnit.LB) // 83.91 kg
        val barWeightKg = 20.0 // Standard 20kg bar (~44.1 lb)

        val result = PlateCalculator.calculate(
            targetWeightKg = targetWeightKg,
            barWeightKg = barWeightKg,
            availablePlatesKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
        )

        // Result is calculated in kg
        val achievedLb = UnitConverter.kgToDisplay(result.achievedWeightKg, WeightUnit.LB)
        val targetLb = UnitConverter.kgToDisplay(targetWeightKg, WeightUnit.LB)
        assertEquals(185.0, targetLb, 0.1)
        // Achieved in lb should be very close to 185 lb
        assertTrue(abs(achievedLb - 185.0) <= 3.0)
    }

    @Test
    fun testEmptyBarOrBelowBarWeight() {
        val result = PlateCalculator.calculate(
            targetWeightKg = 20.0,
            barWeightKg = 20.0
        )
        assertTrue(result.isExact)
        assertEquals(20.0, result.achievedWeightKg, 0.001)
        assertTrue(result.platesPerSide.isEmpty())
    }
}
