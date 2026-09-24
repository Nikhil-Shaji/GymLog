package com.gymlog.app.domain.calculations

import kotlin.math.round

object EpleyFormula {
    /**
     * Calculates estimated 1 Rep Max using the Epley formula:
     * 1RM = weight * (1 + reps / 30) for reps > 1
     * 1RM = weight for reps == 1
     */
    fun calculate1RM(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        val estimated = weightKg * (1.0 + reps.toDouble() / 30.0)
        return round(estimated * 10.0) / 10.0
    }

    /**
     * Calculates volume for a set = weight * reps.
     */
    fun calculateVolume(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        return round(weightKg * reps.toDouble() * 10.0) / 10.0
    }
}
