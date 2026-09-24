package com.gymlog.app.domain.model

enum class MuscleGroup(val displayName: String) {
    CHEST("Chest"),
    BACK("Back"),
    LEGS("Legs"),
    SHOULDERS("Shoulders"),
    ARMS("Arms"),
    CORE("Core"),
    CARDIO("Cardio"),
    FULL_BODY("Full Body");

    companion object {
        fun fromString(value: String): MuscleGroup {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: FULL_BODY
        }
    }
}

enum class Equipment(val displayName: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    MACHINE("Machine"),
    CABLE("Cable"),
    BODYWEIGHT("Bodyweight"),
    OTHER("Other");

    companion object {
        fun fromString(value: String): Equipment {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OTHER
        }
    }
}

enum class WeightUnit(val symbol: String) {
    KG("kg"),
    LB("lb");

    companion object {
        fun fromString(value: String): WeightUnit {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: KG
        }
    }
}

enum class WorkoutStatus {
    IN_PROGRESS,
    COMPLETED,
    DISCARDED;

    companion object {
        fun fromString(value: String): WorkoutStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: IN_PROGRESS
        }
    }
}

enum class ThemeMode(val displayName: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromString(value: String): ThemeMode {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
        }
    }
}
