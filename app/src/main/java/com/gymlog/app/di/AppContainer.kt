package com.gymlog.app.di

import android.content.Context
import com.gymlog.app.data.local.AppDatabase
import com.gymlog.app.data.repository.BodyMetricRepository
import com.gymlog.app.data.repository.ExerciseRepository
import com.gymlog.app.data.repository.RoutineRepository
import com.gymlog.app.data.repository.ScheduleRepository
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.data.repository.WorkoutRepository

interface AppContainer {
    val database: AppDatabase
    val exerciseRepository: ExerciseRepository
    val routineRepository: RoutineRepository
    val workoutRepository: WorkoutRepository
    val scheduleRepository: ScheduleRepository
    val settingsRepository: SettingsRepository
    val bodyMetricRepository: BodyMetricRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    override val exerciseRepository: ExerciseRepository by lazy {
        ExerciseRepository(database.exerciseDao())
    }

    override val routineRepository: RoutineRepository by lazy {
        RoutineRepository(database.routineDao())
    }

    override val workoutRepository: WorkoutRepository by lazy {
        WorkoutRepository(database.workoutDao(), routineRepository)
    }

    override val scheduleRepository: ScheduleRepository by lazy {
        ScheduleRepository(database.scheduleDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(database.settingsDao())
    }

    override val bodyMetricRepository: BodyMetricRepository by lazy {
        BodyMetricRepository(database.bodyMetricDao())
    }
}
