package com.gymlog.app.domain.calculations

import kotlin.math.abs

data class PlateCount(
    val plateWeightKg: Double,
    val count: Int
)

data class PlateCalculationResult(
    val targetWeightKg: Double,
    val barWeightKg: Double,
    val weightToLoadKg: Double,
    val perSideTargetKg: Double,
    val platesPerSide: List<PlateCount>,
    val achievedWeightKg: Double,
    val isExact: Boolean,
    val differenceKg: Double
)

object PlateCalculator {
    const val DEFAULT_BAR_WEIGHT_KG = 20.0
    val DEFAULT_AVAILABLE_PLATES_KG = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

    // Common presets for bar weight
    val BAR_PRESETS_KG = listOf(
        20.0,  // Standard Olympic Bar (44 / 45 lb)
        15.0,  // Women's / Training Olympic Bar (33 / 35 lb)
        10.0,  // Technique / Junior Bar (22 lb)
        7.5    // EZ Curl Bar (~15-17 lb)
    )

    /**
     * Computes the plate breakdown per side of the bar.
     * Computes (targetWeight - barWeight) / 2, greedily using the largest available plates first.
     * If the exact weight cannot be made, returns the closest achievable combination and marks isExact = false.
     */
    fun calculate(
        targetWeightKg: Double,
        barWeightKg: Double = DEFAULT_BAR_WEIGHT_KG,
        availablePlatesKg: List<Double> = DEFAULT_AVAILABLE_PLATES_KG
    ): PlateCalculationResult {
        val sortedPlates = availablePlatesKg.filter { it > 0.0 }.distinct().sortedDescending()
        val weightToLoadKg = maxOf(0.0, targetWeightKg - barWeightKg)
        val perSideTargetKg = weightToLoadKg / 2.0

        if (sortedPlates.isEmpty() || perSideTargetKg <= 1e-4) {
            val achieved = barWeightKg
            val isExact = abs(achieved - targetWeightKg) < 1e-4
            return PlateCalculationResult(
                targetWeightKg = targetWeightKg,
                barWeightKg = barWeightKg,
                weightToLoadKg = weightToLoadKg,
                perSideTargetKg = 0.0,
                platesPerSide = emptyList(),
                achievedWeightKg = achieved,
                isExact = isExact,
                differenceKg = achieved - targetWeightKg
            )
        }

        // Greedy algorithm helper: loads largest plates first
        fun runGreedy(targetPerSide: Double): Pair<List<PlateCount>, Double> {
            var rem = targetPerSide
            val list = mutableListOf<PlateCount>()
            for (plate in sortedPlates) {
                if (rem + 1e-4 >= plate) {
                    val count = ((rem + 1e-4) / plate).toInt()
                    if (count > 0) {
                        list.add(PlateCount(plate, count))
                        rem -= count * plate
                    }
                }
            }
            val loadedPerSide = list.sumOf { it.plateWeightKg * it.count }
            return list to loadedPerSide
        }

        val (greedyList, greedyPerSide) = runGreedy(perSideTargetKg)
        val greedyAchieved = barWeightKg + greedyPerSide * 2.0
        val isExact = abs(greedyAchieved - targetWeightKg) < 1e-4

        if (isExact) {
            return PlateCalculationResult(
                targetWeightKg = targetWeightKg,
                barWeightKg = barWeightKg,
                weightToLoadKg = weightToLoadKg,
                perSideTargetKg = perSideTargetKg,
                platesPerSide = greedyList,
                achievedWeightKg = greedyAchieved,
                isExact = true,
                differenceKg = 0.0
            )
        }

        // If not exact, also evaluate rounding up by the smallest available plate to see which is closer
        val smallestPlate = sortedPlates.last()
        val upperTarget = perSideTargetKg + smallestPlate
        val (upperList, upperPerSide) = runGreedy(upperTarget)
        val upperAchieved = barWeightKg + upperPerSide * 2.0

        val greedyDiff = abs(greedyAchieved - targetWeightKg)
        val upperDiff = abs(upperAchieved - targetWeightKg)

        val bestList: List<PlateCount>
        val bestAchieved: Double
        if (upperDiff < greedyDiff) {
            bestList = upperList
            bestAchieved = upperAchieved
        } else {
            bestList = greedyList
            bestAchieved = greedyAchieved
        }

        return PlateCalculationResult(
            targetWeightKg = targetWeightKg,
            barWeightKg = barWeightKg,
            weightToLoadKg = weightToLoadKg,
            perSideTargetKg = bestList.sumOf { it.plateWeightKg * it.count },
            platesPerSide = bestList,
            achievedWeightKg = bestAchieved,
            isExact = false,
            differenceKg = bestAchieved - targetWeightKg
        )
    }
}
