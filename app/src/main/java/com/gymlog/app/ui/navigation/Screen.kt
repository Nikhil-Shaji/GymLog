package com.gymlog.app.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Routines : Screen("routines")
    data object RoutineEdit : Screen("routine_edit/{routineId}") {
        fun createRoute(routineId: Long = 0L) = "routine_edit/$routineId"
    }
    data object ActiveWorkout : Screen("active_workout")
    data object History : Screen("history")
    data object WorkoutDetail : Screen("workout_detail/{sessionId}") {
        fun createRoute(sessionId: Long) = "workout_detail/$sessionId"
    }
    data object Exercises : Screen("exercises")
    data object ExerciseProgress : Screen("exercise_progress/{exerciseId}") {
        fun createRoute(exerciseId: Long) = "exercise_progress/$exerciseId"
    }
    data object BodyMetrics : Screen("body_metrics")
    data object Settings : Screen("settings")
    data object Spike3D : Screen("spike_3d")
}
