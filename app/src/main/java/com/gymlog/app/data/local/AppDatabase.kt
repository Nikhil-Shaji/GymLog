package com.gymlog.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.gymlog.app.data.local.dao.ExerciseDao
import com.gymlog.app.data.local.dao.RoutineDao
import com.gymlog.app.data.local.dao.ScheduleDao
import com.gymlog.app.data.local.dao.SettingsDao
import com.gymlog.app.data.local.dao.WorkoutDao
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

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SetLogEntity::class,
        ScheduleEntryEntity::class,
        SettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gymlog.db"
                )
                    .fallbackToDestructiveMigration()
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
