package com.gymlog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.gymlog.app.data.local.entities.SessionExerciseEntity
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

data class CompletedSessionSummary(
    val id: Long,
    val routineId: Long?,
    val name: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long?,
    val note: String,
    val totalSets: Int,
    val completedSets: Int,
    val totalVolumeKg: Double,
    val exerciseCount: Int
)

data class SessionExerciseWithDetails(
    val sessionExerciseId: Long,
    val sessionId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val note: String,
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val defaultRestSeconds: Int
)

data class ExerciseHistoricalSet(
    val sessionId: Long,
    val sessionStartTime: Long,
    val weightKg: Double,
    val reps: Int,
    val rpe: Double?,
    val isDone: Boolean,
    val setType: String = "WORKING"
)

@Dao
interface WorkoutDao {

    // --- Active Session ---
    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' ORDER BY startTimeMillis DESC LIMIT 1")
    fun getActiveSessionFlow(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' ORDER BY startTimeMillis DESC LIMIT 1")
    suspend fun getActiveSessionSync(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    fun getSessionByIdFlow(id: Long): Flow<WorkoutSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("UPDATE workout_sessions SET restTimerTargetEpochMillis = :targetEpochMillis, restTimerDurationSeconds = :durationSeconds WHERE id = :sessionId")
    suspend fun updateRestTimer(sessionId: Long, targetEpochMillis: Long?, durationSeconds: Int?)

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    // --- Session Exercises ---
    @Query("""
        SELECT se.id as sessionExerciseId, se.sessionId, se.exerciseId, se.orderIndex, se.note,
               e.name as exerciseName, e.muscleGroup as muscleGroup, e.equipment as equipment,
               e.defaultRestSeconds as defaultRestSeconds
        FROM session_exercises se
        INNER JOIN exercises e ON se.exerciseId = e.id
        WHERE se.sessionId = :sessionId
        ORDER BY se.orderIndex ASC
    """)
    fun getSessionExercisesFlow(sessionId: Long): Flow<List<SessionExerciseWithDetails>>

    @Query("""
        SELECT se.id as sessionExerciseId, se.sessionId, se.exerciseId, se.orderIndex, se.note,
               e.name as exerciseName, e.muscleGroup as muscleGroup, e.equipment as equipment,
               e.defaultRestSeconds as defaultRestSeconds
        FROM session_exercises se
        INNER JOIN exercises e ON se.exerciseId = e.id
        WHERE se.sessionId = :sessionId
        ORDER BY se.orderIndex ASC
    """)
    suspend fun getSessionExercisesSync(sessionId: Long): List<SessionExerciseWithDetails>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionExercise(sessionExercise: SessionExerciseEntity): Long

    @Update
    suspend fun updateSessionExercise(sessionExercise: SessionExerciseEntity)

    @Query("DELETE FROM session_exercises WHERE id = :sessionExerciseId")
    suspend fun deleteSessionExercise(sessionExerciseId: Long)

    // --- Set Logs ---
    @Query("SELECT * FROM set_logs WHERE sessionExerciseId = :sessionExerciseId ORDER BY setOrder ASC")
    fun getSetLogsFlow(sessionExerciseId: Long): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM set_logs WHERE sessionExerciseId = :sessionExerciseId ORDER BY setOrder ASC")
    suspend fun getSetLogsSync(sessionExerciseId: Long): List<SetLogEntity>

    @Query("""
        SELECT sl.* FROM set_logs sl
        INNER JOIN session_exercises se ON sl.sessionExerciseId = se.id
        WHERE se.sessionId = :sessionId
        ORDER BY se.orderIndex ASC, sl.setOrder ASC
    """)
    fun getAllSetsForSessionFlow(sessionId: Long): Flow<List<SetLogEntity>>

    @Query("""
        SELECT sl.* FROM set_logs sl
        INNER JOIN session_exercises se ON sl.sessionExerciseId = se.id
        WHERE se.sessionId = :sessionId
        ORDER BY se.orderIndex ASC, sl.setOrder ASC
    """)
    suspend fun getAllSetsForSessionSync(sessionId: Long): List<SetLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLog(setLog: SetLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(setLogs: List<SetLogEntity>): List<Long>

    @Update
    suspend fun updateSetLog(setLog: SetLogEntity)

    @Query("UPDATE set_logs SET weightKg = :weightKg, reps = :reps, rpe = :rpe, isDone = :isDone WHERE id = :id")
    suspend fun updateSet(id: Long, weightKg: Double, reps: Int, rpe: Double?, isDone: Boolean)

    @Query("UPDATE set_logs SET setType = :setType WHERE id = :id")
    suspend fun updateSetType(id: Long, setType: String)

    @Query("DELETE FROM set_logs WHERE id = :id")
    suspend fun deleteSetLog(id: Long)

    // --- History Queries ---
    @Query("""
        SELECT s.id, s.routineId, s.name, s.startTimeMillis, s.endTimeMillis, s.note,
               COUNT(sl.id) as totalSets,
               SUM(CASE WHEN sl.isDone = 1 AND sl.setType != 'WARMUP' THEN 1 ELSE 0 END) as completedSets,
               SUM(CASE WHEN sl.isDone = 1 AND sl.setType != 'WARMUP' THEN (sl.weightKg * sl.reps) ELSE 0.0 END) as totalVolumeKg,
               COUNT(DISTINCT se.id) as exerciseCount
        FROM workout_sessions s
        LEFT JOIN session_exercises se ON s.id = se.sessionId
        LEFT JOIN set_logs sl ON se.id = sl.sessionExerciseId
        WHERE s.status = 'COMPLETED'
        GROUP BY s.id
        ORDER BY s.startTimeMillis DESC
    """)
    fun getCompletedSessionsSummaryFlow(): Flow<List<CompletedSessionSummary>>

    // --- Activity & Heatmap Queries ---
    @Query("""
        SELECT * FROM workout_sessions
        WHERE status = 'COMPLETED'
          AND startTimeMillis >= :startEpochMillis
          AND startTimeMillis < :endEpochMillis
        ORDER BY startTimeMillis ASC
    """)
    fun getCompletedSessionsInRangeFlow(startEpochMillis: Long, endEpochMillis: Long): Flow<List<WorkoutSessionEntity>>

    @Query("""
        SELECT COUNT(sl.id) FROM set_logs sl
        INNER JOIN session_exercises se ON sl.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE s.status = 'COMPLETED'
          AND sl.isDone = 1
          AND sl.setType != 'WARMUP'
          AND s.startTimeMillis >= :startEpochMillis
          AND s.startTimeMillis < :endEpochMillis
    """)
    fun getCompletedSetsCountInRangeFlow(startEpochMillis: Long, endEpochMillis: Long): Flow<Int>

    // --- Last Session Hint / Autofill ---
    @Query("""
        SELECT sl.* FROM set_logs sl
        INNER JOIN session_exercises se ON sl.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE se.exerciseId = :exerciseId
          AND s.status = 'COMPLETED'
          AND sl.isDone = 1
          AND s.id = (
              SELECT s2.id FROM workout_sessions s2
              INNER JOIN session_exercises se2 ON s2.id = se2.sessionId
              WHERE se2.exerciseId = :exerciseId AND s2.status = 'COMPLETED'
              ORDER BY s2.startTimeMillis DESC
              LIMIT 1
          )
        ORDER BY sl.setOrder ASC
    """)
    suspend fun getLastCompletedSetsForExercise(exerciseId: Long): List<SetLogEntity>

    // --- Progress & Chart Queries ---
    @Query("""
        SELECT s.id as sessionId, s.startTimeMillis as sessionStartTime,
               sl.weightKg, sl.reps, sl.rpe, sl.isDone, sl.setType
        FROM set_logs sl
        INNER JOIN session_exercises se ON sl.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE se.exerciseId = :exerciseId
          AND s.status = 'COMPLETED'
          AND sl.isDone = 1
          AND sl.setType != 'WARMUP'
        ORDER BY s.startTimeMillis ASC, sl.setOrder ASC
    """)
    fun getAllCompletedSetsForExerciseFlow(exerciseId: Long): Flow<List<ExerciseHistoricalSet>>

    @Query("""
        SELECT s.id as sessionId, s.startTimeMillis as sessionStartTime,
               sl.weightKg, sl.reps, sl.rpe, sl.isDone, sl.setType
        FROM set_logs sl
        INNER JOIN session_exercises se ON sl.sessionExerciseId = se.id
        INNER JOIN workout_sessions s ON se.sessionId = s.id
        WHERE se.exerciseId = :exerciseId
          AND s.status = 'COMPLETED'
          AND sl.isDone = 1
          AND sl.setType != 'WARMUP'
        ORDER BY s.startTimeMillis ASC, sl.setOrder ASC
    """)
    suspend fun getAllCompletedSetsForExerciseSync(exerciseId: Long): List<ExerciseHistoricalSet>
}
