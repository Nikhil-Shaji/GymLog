package com.gymlog.app.data.local.seed

import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.RoutineExerciseEntity
import com.gymlog.app.domain.model.Equipment
import com.gymlog.app.domain.model.MuscleGroup

object SeedData {
    val initialExercises: List<ExerciseEntity> = listOf(
        // Chest
        ExerciseEntity(name = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120),
        ExerciseEntity(name = "Incline Barbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120),
        ExerciseEntity(name = "Dumbbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Incline Dumbbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Decline Dumbbell Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Cable Crossover", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Dumbbell Chest Fly", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Machine Chest Fly (Pec Deck)", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Push-Up", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Chest Dip", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 90),

        // Back
        ExerciseEntity(name = "Barbell Deadlift", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 180),
        ExerciseEntity(name = "Romanian Deadlift", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120),
        ExerciseEntity(name = "Barbell Bent-Over Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120),
        ExerciseEntity(name = "Single-Arm Dumbbell Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Lat Pulldown", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Seated Cable Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Pull-Up", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Chin-Up", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "T-Bar Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Face Pull", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Back Hyperextension", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60),

        // Legs
        ExerciseEntity(name = "Barbell Back Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 180),
        ExerciseEntity(name = "Barbell Front Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120),
        ExerciseEntity(name = "Leg Press", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 120),
        ExerciseEntity(name = "Bulgarian Split Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Goblet Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Walking Lunge", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Dumbbell Romanian Deadlift", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Leg Extension", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Seated Leg Curl", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Lying Leg Curl", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Standing Calf Raise", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Seated Calf Raise", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Barbell Hip Thrust", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120),

        // Shoulders
        ExerciseEntity(name = "Overhead Barbell Press (OHP)", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120),
        ExerciseEntity(name = "Seated Dumbbell Shoulder Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Arnold Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Dumbbell Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Cable Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Front Dumbbell Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Reverse Pec Deck Fly", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Barbell Upright Row", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Dumbbell Shrug", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60),

        // Arms
        ExerciseEntity(name = "Barbell Bicep Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Dumbbell Hammer Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Incline Dumbbell Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Preacher Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Cable Bicep Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "EZ-Bar Skull Crusher", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Triceps Rope Pushdown", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Overhead Cable Triceps Extension", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Close-Grip Bench Press", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Triceps Dips", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60),

        // Core
        ExerciseEntity(name = "Plank", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Hanging Leg Raise", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Cable Crunch", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Ab Wheel Rollout", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.OTHER.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Russian Twist", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Bicycle Crunch", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 45),

        // Full Body & Cardio
        ExerciseEntity(name = "Kettlebell Swing", muscleGroup = MuscleGroup.FULL_BODY.name, equipment = Equipment.OTHER.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Burpees", muscleGroup = MuscleGroup.FULL_BODY.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Farmer's Walk", muscleGroup = MuscleGroup.FULL_BODY.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90),
        ExerciseEntity(name = "Rowing Machine", muscleGroup = MuscleGroup.CARDIO.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60),
        ExerciseEntity(name = "Box Jump", muscleGroup = MuscleGroup.CARDIO.name, equipment = Equipment.OTHER.name, defaultRestSeconds = 60)
    )

    val sampleRoutine = RoutineEntity(
        id = 1,
        name = "Full Body Starter",
        description = "A balanced full-body workout routine suitable for progressive overload.",
        createdAt = System.currentTimeMillis()
    )

    fun createSampleRoutineExercises(routineId: Long, exerciseMap: Map<String, Long>): List<RoutineExerciseEntity> {
        val exercises = listOf(
            Triple("Barbell Back Squat", 3, Pair(8, 12)),
            Triple("Barbell Bench Press", 3, Pair(8, 12)),
            Triple("Barbell Bent-Over Row", 3, Pair(8, 12)),
            Triple("Overhead Barbell Press (OHP)", 3, Pair(8, 12)),
            Triple("Barbell Bicep Curl", 3, Pair(10, 15)),
            Triple("Triceps Rope Pushdown", 3, Pair(10, 15))
        )

        return exercises.mapIndexedNotNull { index, (name, sets, repRange) ->
            val exerciseId = exerciseMap[name] ?: return@mapIndexedNotNull null
            RoutineExerciseEntity(
                routineId = routineId,
                exerciseId = exerciseId,
                orderIndex = index,
                targetSets = sets,
                targetRepMin = repRange.first,
                targetRepMax = repRange.second,
                defaultRestSeconds = 90
            )
        }
    }
}
