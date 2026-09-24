package com.gymlog.app.domain.calculations

import com.gymlog.app.domain.model.WeightUnit
import java.util.Locale
import kotlin.math.round

object UnitConverter {
    // Exact standard international conversion factor: 1 lb = 0.45359237 kg
    const val KG_TO_LB_FACTOR = 2.2046226218487757
    const val LB_TO_KG_FACTOR = 0.45359237

    /**
     * Converts weight in kg (stored in DB) to user-selected display unit.
     */
    fun kgToDisplay(weightKg: Double, unit: WeightUnit): Double {
        if (weightKg <= 0.0) return 0.0
        return when (unit) {
            WeightUnit.KG -> weightKg
            WeightUnit.LB -> round(weightKg * KG_TO_LB_FACTOR * 10.0) / 10.0
        }
    }

    /**
     * Converts entered display weight to canonical kg for database persistence.
     */
    fun displayToKg(displayWeight: Double, unit: WeightUnit): Double {
        if (displayWeight <= 0.0) return 0.0
        return when (unit) {
            WeightUnit.KG -> displayWeight
            WeightUnit.LB -> round(displayWeight * LB_TO_KG_FACTOR * 100.0) / 100.0
        }
    }

    /**
     * Safely parses user text input accommodating both ',' and '.' decimals
     * across different device locales.
     */
    fun parseInputWeight(input: String): Double? {
        val sanitized = input.trim().replace(',', '.')
        return sanitized.toDoubleOrNull()?.takeIf { it >= 0.0 && !it.isNaN() && !it.isInfinite() }
    }

    /**
     * Safely parses reps integer from text input.
     */
    fun parseInputReps(input: String): Int? {
        return input.trim().toIntOrNull()?.takeIf { it >= 0 }
    }

    /**
     * Formats weight for UI display with unit suffix.
     */
    fun formatWeight(weightKg: Double, unit: WeightUnit): String {
        val displayVal = kgToDisplay(weightKg, unit)
        val formatted = if (displayVal % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f", displayVal)
        } else {
            String.format(Locale.US, "%.1f", displayVal)
        }
        return "$formatted ${unit.symbol}"
    }

    /**
     * Formats display number without suffix for text fields.
     */
    fun formatWeightValueOnly(weightKg: Double, unit: WeightUnit): String {
        val displayVal = kgToDisplay(weightKg, unit)
        return if (displayVal <= 0.0) {
            ""
        } else if (displayVal % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f", displayVal)
        } else {
            String.format(Locale.US, "%.1f", displayVal)
        }
    }
}
