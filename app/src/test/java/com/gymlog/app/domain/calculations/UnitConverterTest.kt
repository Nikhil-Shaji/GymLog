package com.gymlog.app.domain.calculations

import com.gymlog.app.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UnitConverterTest {

    @Test
    fun testKgToLbAndBack() {
        val originalKg = 100.0
        val lb = UnitConverter.kgToDisplay(originalKg, WeightUnit.LB)
        assertEquals(220.5, lb, 0.1)

        val restoredKg = UnitConverter.displayToKg(lb, WeightUnit.LB)
        assertEquals(100.0, restoredKg, 0.1)
    }

    @Test
    fun testReversibleSwitchingNoDrift() {
        // Test that switching units back and forth does not drift
        val originalKg = 82.5
        val displayLb = UnitConverter.kgToDisplay(originalKg, WeightUnit.LB)
        val convertedKg = UnitConverter.displayToKg(displayLb, WeightUnit.LB)
        assertEquals(originalKg, convertedKg, 0.1)
    }

    @Test
    fun testParseInputWeightWithDotAndComma() {
        assertEquals(100.0, UnitConverter.parseInputWeight("100")!!, 0.001)
        assertEquals(100.5, UnitConverter.parseInputWeight("100.5")!!, 0.001)
        assertEquals(100.5, UnitConverter.parseInputWeight("100,5")!!, 0.001)
        assertEquals(62.25, UnitConverter.parseInputWeight(" 62,25 ")!!, 0.001)

        assertNull(UnitConverter.parseInputWeight(""))
        assertNull(UnitConverter.parseInputWeight("abc"))
        assertNull(UnitConverter.parseInputWeight("-50"))
    }

    @Test
    fun testParseInputReps() {
        assertEquals(12, UnitConverter.parseInputReps("12"))
        assertEquals(8, UnitConverter.parseInputReps(" 8 "))
        assertNull(UnitConverter.parseInputReps("-1"))
        assertNull(UnitConverter.parseInputReps("abc"))
    }

    @Test
    fun testFormatWeight() {
        assertEquals("100 kg", UnitConverter.formatWeight(100.0, WeightUnit.KG))
        assertEquals("62.5 kg", UnitConverter.formatWeight(62.5, WeightUnit.KG))
        assertEquals("220.5 lb", UnitConverter.formatWeight(100.0, WeightUnit.LB))
    }
}
