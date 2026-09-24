package com.gymlog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.RoutineExerciseEntity
import kotlinx.coroutines.flow.Flow

data class RoutineWithExerciseCount(
    val id: Long,
    val name: String,
    val description: String,
    val createdAt: Long,
    val exerciseCount: Int
)

data class RoutineExerciseDetail(
    val id: Long, // routine_exercise id
    val routineId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int,
    val targetRepMin: Int,
    val targetRepMax: Int,
    val defaultRestSeconds: Int,
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String
)

@Dao
interface RoutineDao {
    @Query("""
        SELECT r.id, r.name, r.description, r.createdAt, COUNT(re.id) as exerciseCount
        FROM routines r
        LEFT JOIN routine_exercises re ON r.id = re.routineId
        GROUP BY r.id
        ORDER BY r.createdAt DESC
    """)
    fun getRoutinesWithCount(): Flow<List<RoutineWithExerciseCount>>

    @Query("SELECT * FROM routines ORDER BY name ASC")
    fun getAllRoutinesFlow(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY name ASC")
    suspend fun getAllRoutinesSync(): List<RoutineEntity>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutineById(id: Long): RoutineEntity?

    @Query("SELECT * FROM routines WHERE id = :id")
    fun getRoutineByIdFlow(id: Long): Flow<RoutineEntity?>

    @Query("""
        SELECT re.id, re.routineId, re.exerciseId, re.orderIndex, re.targetSets,
               re.targetRepMin, re.targetRepMax, re.defaultRestSeconds,
               e.name as exerciseName, e.muscleGroup as muscleGroup, e.equipment as equipment
        FROM routine_exercises re
        INNER JOIN exercises e ON re.exerciseId = e.id
        WHERE re.routineId = :routineId
        ORDER BY re.orderIndex ASC
    """)
    fun getRoutineExercisesFlow(routineId: Long): Flow<List<RoutineExerciseDetail>>

    @Query("""
        SELECT re.id, re.routineId, re.exerciseId, re.orderIndex, re.targetSets,
               re.targetRepMin, re.targetRepMax, re.defaultRestSeconds,
               e.name as exerciseName, e.muscleGroup as muscleGroup, e.equipment as equipment
        FROM routine_exercises re
        INNER JOIN exercises e ON re.exerciseId = e.id
        WHERE re.routineId = :routineId
        ORDER BY re.orderIndex ASC
    """)
    suspend fun getRoutineExercisesSync(routineId: Long): List<RoutineExerciseDetail>

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getRawRoutineExercises(routineId: Long): List<RoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutine(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>): List<Long>

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteRoutineExercises(routineId: Long)

    @Transaction
    suspend fun replaceRoutineExercises(routineId: Long, items: List<RoutineExerciseEntity>) {
        deleteRoutineExercises(routineId)
        val orderedItems = items.mapIndexed { index, item ->
            item.copy(id = 0, routineId = routineId, orderIndex = index)
        }
        insertRoutineExercises(orderedItems)
    }

    @Transaction
    suspend fun duplicateRoutine(sourceRoutineId: Long): Long {
        val source = getRoutineById(sourceRoutineId) ?: return 0L
        val exercises = getRawRoutineExercises(sourceRoutineId)
        val newRoutineId = insertRoutine(
            RoutineEntity(
                name = "${source.name} (Copy)",
                description = source.description,
                createdAt = System.currentTimeMillis()
            )
        )
        val newExercises = exercises.map {
            it.copy(id = 0, routineId = newRoutineId)
        }
        insertRoutineExercises(newExercises)
        return newRoutineId
    }
}
