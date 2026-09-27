package com.gymlog.app.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercises",
    indices = [Index(value = ["name"], unique = true)]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val muscleGroup: String, // e.g. CHEST, BACK, etc.
    val equipment: String,   // e.g. BARBELL, DUMBBELL, etc.
    val isCustom: Boolean = false,
    val isArchived: Boolean = false,
    val defaultRestSeconds: Int = 90,
    val primaryMuscles: String = "",
    val secondaryMuscles: String = ""
) {
    fun primaryMuscleRegions(): List<com.gymlog.app.domain.model.MuscleRegion> =
        com.gymlog.app.domain.model.MuscleRegion.parseCommaSeparated(primaryMuscles)

    fun secondaryMuscleRegions(): List<com.gymlog.app.domain.model.MuscleRegion> =
        com.gymlog.app.domain.model.MuscleRegion.parseCommaSeparated(secondaryMuscles)
}
