package com.gymlog.app.domain.calculations

import org.junit.Assert.assertEquals
import org.junit.Test

class EpleyFormulaTest {

    @Test
    fun test1RMForSingleRepReturnsExactWeight() {
        val result = EpleyFormula.calculate1RM(100.0, 1)
        assertEquals(100.0, result, 0.001)
    }

    @Test
    fun test1RMForMultipleReps() {
        // 100 kg x 10 reps = 100 * (1 + 10/30) = 133.33 -> round to 133.3
        val result = EpleyFormula.calculate1RM(100.0, 10)
        assertEquals(133.3, result, 0.05)
    }

    @Test
    fun test1RMZeroOrNegative() {
        assertEquals(0.0, EpleyFormula.calculate1RM(0.0, 10), 0.001)
        assertEquals(0.0, EpleyFormula.calculate1RM(-50.0, 5), 0.001)
        assertEquals(0.0, EpleyFormula.calculate1RM(100.0, 0), 0.001)
        assertEquals(0.0, EpleyFormula.calculate1RM(100.0, -2), 0.001)
    }

    @Test
    fun testVolumeCalculation() {
        val vol = EpleyFormula.calculateVolume(80.0, 8)
        assertEquals(640.0, vol, 0.001)
        assertEquals(0.0, EpleyFormula.calculateVolume(0.0, 5), 0.001)
        assertEquals(0.0, EpleyFormula.calculateVolume(80.0, 0), 0.001)
    }
}
