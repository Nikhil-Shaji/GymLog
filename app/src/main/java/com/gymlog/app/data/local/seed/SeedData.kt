package com.gymlog.app.data.local.seed

import androidx.sqlite.db.SupportSQLiteDatabase
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.RoutineExerciseEntity
import com.gymlog.app.domain.model.Equipment
import com.gymlog.app.domain.model.MuscleGroup

object SeedData {
    val initialExercises: List<ExerciseEntity> = listOf(
        // Chest
        ExerciseEntity(name = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120, primaryMuscles = "chest", secondaryMuscles = "front_delts,triceps"),
        ExerciseEntity(name = "Incline Barbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120, primaryMuscles = "chest", secondaryMuscles = "front_delts,triceps"),
        ExerciseEntity(name = "Dumbbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "chest", secondaryMuscles = "front_delts,triceps"),
        ExerciseEntity(name = "Incline Dumbbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "chest", secondaryMuscles = "front_delts,triceps"),
        ExerciseEntity(name = "Decline Dumbbell Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "chest", secondaryMuscles = "triceps,front_delts"),
        ExerciseEntity(name = "Cable Crossover", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "chest", secondaryMuscles = "front_delts"),
        ExerciseEntity(name = "Dumbbell Chest Fly", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60, primaryMuscles = "chest", secondaryMuscles = "front_delts"),
        ExerciseEntity(name = "Machine Chest Fly (Pec Deck)", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "chest", secondaryMuscles = "front_delts"),
        ExerciseEntity(name = "Push-Up", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "chest,triceps", secondaryMuscles = "front_delts,abs"),
        ExerciseEntity(name = "Chest Dip", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 90, primaryMuscles = "chest", secondaryMuscles = "triceps,front_delts"),

        // Back
        ExerciseEntity(name = "Barbell Deadlift", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 180, primaryMuscles = "glutes,hamstrings", secondaryMuscles = "lower_back,quads,traps,forearms,lats"),
        ExerciseEntity(name = "Romanian Deadlift", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120, primaryMuscles = "hamstrings,glutes", secondaryMuscles = "lower_back,forearms"),
        ExerciseEntity(name = "Barbell Bent-Over Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120, primaryMuscles = "lats,traps", secondaryMuscles = "rear_delts,biceps,lower_back,forearms"),
        ExerciseEntity(name = "Single-Arm Dumbbell Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "lats", secondaryMuscles = "traps,rear_delts,biceps,forearms"),
        ExerciseEntity(name = "Lat Pulldown", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 90, primaryMuscles = "lats", secondaryMuscles = "biceps,rear_delts,traps"),
        ExerciseEntity(name = "Seated Cable Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 90, primaryMuscles = "lats,traps", secondaryMuscles = "biceps,rear_delts"),
        ExerciseEntity(name = "Pull-Up", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 90, primaryMuscles = "lats", secondaryMuscles = "biceps,traps,rear_delts,forearms"),
        ExerciseEntity(name = "Chin-Up", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 90, primaryMuscles = "lats,biceps", secondaryMuscles = "traps,forearms"),
        ExerciseEntity(name = "T-Bar Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 90, primaryMuscles = "lats,traps", secondaryMuscles = "rear_delts,biceps,lower_back"),
        ExerciseEntity(name = "Face Pull", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "rear_delts,traps", secondaryMuscles = "side_delts"),
        ExerciseEntity(name = "Back Hyperextension", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "lower_back", secondaryMuscles = "glutes,hamstrings"),

        // Legs
        ExerciseEntity(name = "Barbell Back Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 180, primaryMuscles = "quads", secondaryMuscles = "glutes,adductors,hamstrings,lower_back,calves"),
        ExerciseEntity(name = "Barbell Front Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120, primaryMuscles = "quads", secondaryMuscles = "glutes,abs,adductors"),
        ExerciseEntity(name = "Leg Press", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 120, primaryMuscles = "quads", secondaryMuscles = "glutes,adductors"),
        ExerciseEntity(name = "Bulgarian Split Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "quads,glutes", secondaryMuscles = "hamstrings,adductors"),
        ExerciseEntity(name = "Goblet Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "quads", secondaryMuscles = "glutes,adductors,abs"),
        ExerciseEntity(name = "Walking Lunge", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "quads,glutes", secondaryMuscles = "hamstrings,calves"),
        ExerciseEntity(name = "Dumbbell Romanian Deadlift", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "hamstrings,glutes", secondaryMuscles = "lower_back,forearms"),
        ExerciseEntity(name = "Leg Extension", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "quads", secondaryMuscles = ""),
        ExerciseEntity(name = "Seated Leg Curl", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "hamstrings", secondaryMuscles = "calves"),
        ExerciseEntity(name = "Lying Leg Curl", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "hamstrings", secondaryMuscles = "calves"),
        ExerciseEntity(name = "Standing Calf Raise", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "calves", secondaryMuscles = ""),
        ExerciseEntity(name = "Seated Calf Raise", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "calves", secondaryMuscles = ""),
        ExerciseEntity(name = "Barbell Hip Thrust", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120, primaryMuscles = "glutes", secondaryMuscles = "hamstrings,adductors,quads"),

        // Shoulders
        ExerciseEntity(name = "Overhead Barbell Press (OHP)", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 120, primaryMuscles = "front_delts,side_delts", secondaryMuscles = "triceps,traps"),
        ExerciseEntity(name = "Seated Dumbbell Shoulder Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "front_delts,side_delts", secondaryMuscles = "triceps,traps"),
        ExerciseEntity(name = "Arnold Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "front_delts,side_delts", secondaryMuscles = "triceps"),
        ExerciseEntity(name = "Dumbbell Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60, primaryMuscles = "side_delts", secondaryMuscles = "traps"),
        ExerciseEntity(name = "Cable Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "side_delts", secondaryMuscles = "traps"),
        ExerciseEntity(name = "Front Dumbbell Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60, primaryMuscles = "front_delts", secondaryMuscles = "side_delts,traps"),
        ExerciseEntity(name = "Reverse Pec Deck Fly", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "rear_delts", secondaryMuscles = "traps"),
        ExerciseEntity(name = "Barbell Upright Row", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 60, primaryMuscles = "side_delts,traps", secondaryMuscles = "biceps,forearms"),
        ExerciseEntity(name = "Dumbbell Shrug", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60, primaryMuscles = "traps", secondaryMuscles = "forearms"),

        // Arms
        ExerciseEntity(name = "Barbell Bicep Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 60, primaryMuscles = "biceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "Dumbbell Hammer Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60, primaryMuscles = "biceps,forearms", secondaryMuscles = ""),
        ExerciseEntity(name = "Incline Dumbbell Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60, primaryMuscles = "biceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "Preacher Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "biceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "Cable Bicep Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "biceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "EZ-Bar Skull Crusher", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 90, primaryMuscles = "triceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "Triceps Rope Pushdown", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "triceps", secondaryMuscles = ""),
        ExerciseEntity(name = "Overhead Cable Triceps Extension", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "triceps", secondaryMuscles = ""),
        ExerciseEntity(name = "Close-Grip Bench Press", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 90, primaryMuscles = "triceps,chest", secondaryMuscles = "front_delts"),
        ExerciseEntity(name = "Triceps Dips", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "triceps", secondaryMuscles = "chest,front_delts"),

        // Core
        ExerciseEntity(name = "Plank", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "abs", secondaryMuscles = "obliques,lower_back,front_delts"),
        ExerciseEntity(name = "Hanging Leg Raise", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "abs", secondaryMuscles = "obliques,forearms"),
        ExerciseEntity(name = "Cable Crunch", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "abs", secondaryMuscles = "obliques"),
        ExerciseEntity(name = "Ab Wheel Rollout", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.OTHER.name, defaultRestSeconds = 60, primaryMuscles = "abs", secondaryMuscles = "lats,front_delts,lower_back"),
        ExerciseEntity(name = "Russian Twist", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "obliques", secondaryMuscles = "abs"),
        ExerciseEntity(name = "Bicycle Crunch", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 45, primaryMuscles = "abs,obliques", secondaryMuscles = ""),

        // Full Body & Cardio
        ExerciseEntity(name = "Kettlebell Swing", muscleGroup = MuscleGroup.FULL_BODY.name, equipment = Equipment.OTHER.name, defaultRestSeconds = 60, primaryMuscles = "glutes,hamstrings", secondaryMuscles = "lower_back,abs,front_delts,forearms"),
        ExerciseEntity(name = "Burpees", muscleGroup = MuscleGroup.FULL_BODY.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "quads,chest", secondaryMuscles = "triceps,front_delts,calves,abs"),
        ExerciseEntity(name = "Farmer's Walk", muscleGroup = MuscleGroup.FULL_BODY.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "forearms,traps", secondaryMuscles = "abs,obliques,glutes,calves"),
        ExerciseEntity(name = "Rowing Machine", muscleGroup = MuscleGroup.CARDIO.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "lats,quads", secondaryMuscles = "hamstrings,biceps,lower_back,calves"),
        ExerciseEntity(name = "Box Jump", muscleGroup = MuscleGroup.CARDIO.name, equipment = Equipment.OTHER.name, defaultRestSeconds = 60, primaryMuscles = "quads,glutes", secondaryMuscles = "calves,hamstrings"),

        // --- 31 New Exercises (Library Expansion v5) ---
        // Back
        ExerciseEntity(name = "Isolateral Lat Pulldown", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "lats", secondaryMuscles = "biceps,rear_delts,traps,obliques"),
        ExerciseEntity(name = "Chest-Supported Row (Wide Grip)", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "traps,rear_delts", secondaryMuscles = "lats,biceps,forearms"),
        ExerciseEntity(name = "Chest-Supported Row (Close Grip)", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "lats", secondaryMuscles = "traps,biceps,rear_delts,forearms"),
        ExerciseEntity(name = "Straight-Arm Cable Pulldown", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "lats", secondaryMuscles = "triceps,rear_delts,abs"),
        ExerciseEntity(name = "Single-Arm Cable Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "lats", secondaryMuscles = "biceps,rear_delts,traps,obliques"),
        ExerciseEntity(name = "Machine Lat Pullover", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "lats", secondaryMuscles = "chest,triceps,abs"),
        ExerciseEntity(name = "Dumbbell Chest-Supported Row", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 90, primaryMuscles = "lats,traps", secondaryMuscles = "rear_delts,biceps,forearms"),

        // Chest
        ExerciseEntity(name = "Machine Chest Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "chest", secondaryMuscles = "front_delts,triceps"),
        ExerciseEntity(name = "Incline Machine Chest Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "chest,front_delts", secondaryMuscles = "triceps"),
        ExerciseEntity(name = "Isolateral Chest Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "chest", secondaryMuscles = "front_delts,triceps"),
        ExerciseEntity(name = "Low-to-High Cable Fly", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "chest,front_delts", secondaryMuscles = "biceps"),
        ExerciseEntity(name = "High-to-Low Cable Fly", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "chest", secondaryMuscles = "front_delts"),

        // Shoulders
        ExerciseEntity(name = "Machine Shoulder Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "front_delts,side_delts", secondaryMuscles = "triceps,traps"),
        ExerciseEntity(name = "Isolateral Shoulder Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "front_delts,side_delts", secondaryMuscles = "triceps,traps"),
        ExerciseEntity(name = "Machine Lateral Raise", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "side_delts", secondaryMuscles = "traps"),
        ExerciseEntity(name = "Cable Rear Delt Fly", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "rear_delts", secondaryMuscles = "traps,side_delts"),
        ExerciseEntity(name = "Dumbbell Rear Delt Fly", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, defaultRestSeconds = 60, primaryMuscles = "rear_delts", secondaryMuscles = "traps,side_delts"),

        // Arms
        ExerciseEntity(name = "Straight-Bar Tricep Pushdown", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "triceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "V-Bar Tricep Pushdown", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "triceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "Single-Arm Cable Tricep Extension", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "triceps", secondaryMuscles = ""),
        ExerciseEntity(name = "EZ-Bar Preacher Curl", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.BARBELL.name, defaultRestSeconds = 60, primaryMuscles = "biceps", secondaryMuscles = "forearms"),
        ExerciseEntity(name = "Hammer Curl (Cable Rope)", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.CABLE.name, defaultRestSeconds = 60, primaryMuscles = "biceps,forearms", secondaryMuscles = ""),
        ExerciseEntity(name = "Machine Triceps Dip", muscleGroup = MuscleGroup.ARMS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "triceps", secondaryMuscles = "chest,front_delts"),

        // Legs
        ExerciseEntity(name = "Single-Leg Press", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 90, primaryMuscles = "quads,glutes", secondaryMuscles = "adductors,calves"),
        ExerciseEntity(name = "Hack Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 120, primaryMuscles = "quads", secondaryMuscles = "glutes,calves"),
        ExerciseEntity(name = "Smith Machine Squat", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 120, primaryMuscles = "quads", secondaryMuscles = "glutes,adductors,hamstrings"),
        ExerciseEntity(name = "Hip Adductor Machine", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "adductors", secondaryMuscles = ""),
        ExerciseEntity(name = "Hip Abductor Machine", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "glutes", secondaryMuscles = "obliques"),
        ExerciseEntity(name = "Standing Single-Leg Curl", muscleGroup = MuscleGroup.LEGS.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "hamstrings", secondaryMuscles = "calves"),

        // Core
        ExerciseEntity(name = "Machine Abdominal Crunch", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.MACHINE.name, defaultRestSeconds = 60, primaryMuscles = "abs", secondaryMuscles = "obliques"),
        ExerciseEntity(name = "Captain's Chair Knee Raise", muscleGroup = MuscleGroup.CORE.name, equipment = Equipment.BODYWEIGHT.name, defaultRestSeconds = 60, primaryMuscles = "abs", secondaryMuscles = "obliques,quads")
    )

    val newExercisesV5: List<ExerciseEntity> = initialExercises.drop(64)

    val sampleRoutine = RoutineEntity(
        id = 0,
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

    /**
     * Updates all existing pre-seeded exercises with their primary and secondary muscle activations
     * during Room migration 1 -> 2.
     */
    fun updateExerciseActivations(db: SupportSQLiteDatabase) {
        val stmt = db.compileStatement("UPDATE exercises SET primaryMuscles = ?, secondaryMuscles = ? WHERE name = ?")
        db.beginTransaction()
        try {
            for (exercise in initialExercises) {
                stmt.bindString(1, exercise.primaryMuscles)
                stmt.bindString(2, exercise.secondaryMuscles)
                stmt.bindString(3, exercise.name)
                stmt.executeUpdateDelete()
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            stmt.close()
        }
    }
}
