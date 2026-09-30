package com.gymlog.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.gymlog.app.data.local.dao.BodyMetricDao
import com.gymlog.app.data.local.dao.ExerciseDao
import com.gymlog.app.data.local.dao.RoutineDao
import com.gymlog.app.data.local.dao.ScheduleDao
import com.gymlog.app.data.local.dao.SettingsDao
import com.gymlog.app.data.local.dao.WorkoutDao
import com.gymlog.app.data.local.entities.BodyMetricEntity
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.RoutineExerciseEntity
import com.gymlog.app.data.local.entities.ScheduleEntryEntity
import com.gymlog.app.data.local.entities.SessionExerciseEntity
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.local.entities.SettingsEntity
import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import com.gymlog.app.data.local.seed.SeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import androidx.room.migration.Migration

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SetLogEntity::class,
        ScheduleEntryEntity::class,
        SettingsEntity::class,
        BodyMetricEntity::class
    ],
    version = 8,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun settingsDao(): SettingsDao
    abstract fun bodyMetricDao(): BodyMetricDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN primaryMuscles TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN secondaryMuscles TEXT NOT NULL DEFAULT ''")
                SeedData.updateExerciseActivations(db)
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_settings ADD COLUMN barWeightKg REAL NOT NULL DEFAULT 20.0")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN availablePlatesKg TEXT NOT NULL DEFAULT '25.0,20.0,15.0,10.0,5.0,2.5,1.25'")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val updates = listOf(
                    Triple("Barbell Deadlift", "glutes,hamstrings", "lower_back,quads,traps,forearms,lats"),
                    Triple("Romanian Deadlift", "hamstrings,glutes", "lower_back,forearms"),
                    Triple("Dumbbell Romanian Deadlift", "hamstrings,glutes", "lower_back,forearms"),
                    Triple("Overhead Barbell Press (OHP)", "front_delts,side_delts", "triceps,traps"),
                    Triple("Push-Up", "chest,triceps", "front_delts,abs"),
                    Triple("Close-Grip Bench Press", "triceps,chest", "front_delts"),
                    Triple("Barbell Hip Thrust", "glutes", "hamstrings,adductors,quads")
                )
                val stmt = db.compileStatement("UPDATE exercises SET primaryMuscles = ?, secondaryMuscles = ? WHERE name = ?")
                db.beginTransaction()
                try {
                    for ((name, primary, secondary) in updates) {
                        stmt.bindString(1, primary)
                        stmt.bindString(2, secondary)
                        stmt.bindString(3, name)
                        stmt.executeUpdateDelete()
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                    stmt.close()
                }
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val stmt = db.compileStatement(
                    """
                    INSERT OR IGNORE INTO exercises (name, muscleGroup, equipment, isCustom, isArchived, defaultRestSeconds, primaryMuscles, secondaryMuscles)
                    VALUES (?, ?, ?, 0, 0, ?, ?, ?)
                    """.trimIndent()
                )
                db.beginTransaction()
                try {
                    for (ex in SeedData.newExercisesV5) {
                        stmt.bindString(1, ex.name)
                        stmt.bindString(2, ex.muscleGroup)
                        stmt.bindString(3, ex.equipment)
                        stmt.bindLong(4, ex.defaultRestSeconds.toLong())
                        stmt.bindString(5, ex.primaryMuscles)
                        stmt.bindString(6, ex.secondaryMuscles)
                        stmt.executeUpdateDelete()
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                    stmt.close()
                }
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_metrics` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateEpochMillis` INTEGER NOT NULL,
                        `weightKg` REAL,
                        `heightCm` REAL,
                        `note` TEXT
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `set_logs` ADD COLUMN `setType` TEXT NOT NULL DEFAULT 'WORKING'")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `workout_sessions` ADD COLUMN `restTimerTargetEpochMillis` INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE `workout_sessions` ADD COLUMN `restTimerDurationSeconds` INTEGER DEFAULT NULL")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gymlog.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Initial seeding performed via coroutine
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedDatabase(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedDatabase(database: AppDatabase) {
            val exerciseDao = database.exerciseDao()
            val routineDao = database.routineDao()
            val scheduleDao = database.scheduleDao()
            val settingsDao = database.settingsDao()

            database.withTransaction {
                // 1. Initial settings
                settingsDao.insertInitial(SettingsEntity())

                // 2. Seed exercises and sample routine if empty
                var sampleRoutineId: Long? = null
                if (exerciseDao.count() == 0) {
                    exerciseDao.insertAll(SeedData.initialExercises)

                    // Insert sample routine FIRST so foreign key exists
                    sampleRoutineId = routineDao.insertRoutine(SeedData.sampleRoutine)

                    val exercisesInDb = database.query("SELECT id, name FROM exercises", null)
                    val idMap = mutableMapOf<String, Long>()
                    if (exercisesInDb.moveToFirst()) {
                        do {
                            val id = exercisesInDb.getLong(0)
                            val name = exercisesInDb.getString(1)
                            idMap[name] = id
                        } while (exercisesInDb.moveToNext())
                    }
                    exercisesInDb.close()

                    val routineExercises = SeedData.createSampleRoutineExercises(sampleRoutineId, idMap)
                    if (routineExercises.isNotEmpty()) {
                        routineDao.insertRoutineExercises(routineExercises)
                    }
                } else {
                    sampleRoutineId = routineDao.getAllRoutinesSync().firstOrNull()?.id
                }

                // 3. Initial weekdays schedule (1 = Mon .. 7 = Sun)
                // Only link sampleRoutineId if it actually exists in routines table
                val initialSchedule = (1..7).map { day ->
                    ScheduleEntryEntity(
                        dayOfWeek = day,
                        routineId = if (day == 1 || day == 3 || day == 5) sampleRoutineId else null
                    )
                }
                scheduleDao.insertInitialDays(initialSchedule)
            }
        }
    }
}
