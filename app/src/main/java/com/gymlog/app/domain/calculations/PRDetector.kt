package com.gymlog.app.domain.calculations

data class SetLogRecord(
    val weightKg: Double,
    val reps: Int
)

data class ExercisePRs(
    val maxWeightKg: Double = 0.0,
    val maxEstimated1RMKg: Double = 0.0,
    val maxVolumeKg: Double = 0.0
)

data class PRBreakdown(
    val isWeightPR: Boolean = false,
    val is1RMPR: Boolean = false,
    val isVolumePR: Boolean = false
) {
    val isAnyPR: Boolean get() = isWeightPR || is1RMPR || isVolumePR
}

object PRDetector {
    /**
     * Computes all-time best PRs from historical completed sets.
     */
    fun computeExistingPRs(historicalSets: List<SetLogRecord>): ExercisePRs {
        var maxWeight = 0.0
        var max1RM = 0.0
        var maxVolume = 0.0

        for (set in historicalSets) {
            if (set.weightKg > maxWeight) maxWeight = set.weightKg
            val e1rm = EpleyFormula.calculate1RM(set.weightKg, set.reps)
            if (e1rm > max1RM) max1RM = e1rm
            val vol = EpleyFormula.calculateVolume(set.weightKg, set.reps)
            if (vol > maxVolume) maxVolume = vol
        }

        return ExercisePRs(
            maxWeightKg = maxWeight,
            maxEstimated1RMKg = max1RM,
            maxVolumeKg = maxVolume
        )
    }

    /**
     * Checks if a new set breaks any existing PRs for the exercise.
     */
    fun detectPR(existingPRs: ExercisePRs, newSet: SetLogRecord): PRBreakdown {
        if (newSet.weightKg <= 0.0 || newSet.reps <= 0) return PRBreakdown()

        val isWeight = newSet.weightKg > existingPRs.maxWeightKg
        val new1RM = EpleyFormula.calculate1RM(newSet.weightKg, newSet.reps)
        val is1RM = new1RM > existingPRs.maxEstimated1RMKg
        val newVol = EpleyFormula.calculateVolume(newSet.weightKg, newSet.reps)
        val isVol = newVol > existingPRs.maxVolumeKg

        return PRBreakdown(
            isWeightPR = isWeight,
            is1RMPR = is1RM,
            isVolumePR = isVol
        )
    }
}
