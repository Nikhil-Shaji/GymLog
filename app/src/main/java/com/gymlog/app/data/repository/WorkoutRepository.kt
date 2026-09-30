package com.gymlog.app.data.repository

import com.gymlog.app.data.local.dao.CompletedSessionSummary
import com.gymlog.app.data.local.dao.ExerciseHistoricalSet
import com.gymlog.app.data.local.dao.SessionExerciseWithDetails
import com.gymlog.app.data.local.dao.WorkoutDao
import com.gymlog.app.data.local.entities.SessionExerciseEntity
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.local.entities.WorkoutSessionEntity
import com.gymlog.app.domain.calculations.ExercisePRs
import com.gymlog.app.domain.calculations.PRBreakdown
import com.gymlog.app.domain.calculations.PRDetector
import com.gymlog.app.domain.calculations.SetLogRecord
import kotlinx.coroutines.flow.Flow

data class FinishedWorkoutSummary(
    val sessionId: Long,
    val durationMillis: Long,
    val totalVolumeKg: Double,
    val totalSets: Int,
    val completedSets: Int,
    val prCount: Int
)

class WorkoutRepository(
    private val workoutDao: WorkoutDao,
    private val routineRepository: RoutineRepository
) {
    val activeSession: Flow<WorkoutSessionEntity?> = workoutDao.getActiveSessionFlow()
    val completedSessions: Flow<List<CompletedSessionSummary>> = workoutDao.getCompletedSessionsSummaryFlow()

    suspend fun getActiveSessionSync(): WorkoutSessionEntity? = workoutDao.getActiveSessionSync()
    suspend fun getSessionById(id: Long): WorkoutSessionEntity? = workoutDao.getSessionById(id)
    fun getSessionByIdFlow(id: Long): Flow<WorkoutSessionEntity?> = workoutDao.getSessionByIdFlow(id)

    fun getSessionExercises(sessionId: Long): Flow<List<SessionExerciseWithDetails>> {
        return workoutDao.getSessionExercisesFlow(sessionId)
    }

    suspend fun getSessionExercisesSync(sessionId: Long): List<SessionExerciseWithDetails> {
        return workoutDao.getSessionExercisesSync(sessionId)
    }

    fun getAllSetsForSession(sessionId: Long): Flow<List<SetLogEntity>> {
        return workoutDao.getAllSetsForSessionFlow(sessionId)
    }

    suspend fun getAllSetsForSessionSync(sessionId: Long): List<SetLogEntity> {
        return workoutDao.getAllSetsForSessionSync(sessionId)
    }

    fun getCompletedSessionsInRange(startEpochMillis: Long, endEpochMillis: Long): Flow<List<WorkoutSessionEntity>> {
        return workoutDao.getCompletedSessionsInRangeFlow(startEpochMillis, endEpochMillis)
    }

    fun getCompletedSetsCountInRange(startEpochMillis: Long, endEpochMillis: Long): Flow<Int> {
        return workoutDao.getCompletedSetsCountInRangeFlow(startEpochMillis, endEpochMillis)
    }

    /**
     * Starts a new workout session from a routine or as an empty workout.
     */
    suspend fun startWorkout(routineId: Long?, workoutName: String): Long {
        val session = WorkoutSessionEntity(
            routineId = routineId,
            name = workoutName,
            startTimeMillis = System.currentTimeMillis(),
            status = "IN_PROGRESS"
        )
        val sessionId = workoutDao.insertSession(session)

        if (routineId != null) {
            val routineExercises = routineRepository.getRoutineExercisesSync(routineId)
            routineExercises.forEachIndexed { index, re ->
                val sessionExerciseId = workoutDao.insertSessionExercise(
                    SessionExerciseEntity(
                        sessionId = sessionId,
                        exerciseId = re.exerciseId,
                        orderIndex = index
                    )
                )

                // Check for previous completed session's sets to hint / autofill
                val prevSets = workoutDao.getLastCompletedSetsForExercise(re.exerciseId)
                val targetSets = if (re.targetSets > 0) re.targetSets else 3

                val initialSets = (0 until targetSets).map { setIndex ->
                    SetLogEntity(
                        sessionExerciseId = sessionExerciseId,
                        setOrder = setIndex,
                        weightKg = 0.0,
                        reps = 0,
                        rpe = null,
                        isDone = false
                    )
                }
                workoutDao.insertSetLogs(initialSets)
            }
        }
        return sessionId
    }

    suspend fun addExerciseToSession(sessionId: Long, exerciseId: Long, currentExerciseCount: Int): Long {
        val sessionExerciseId = workoutDao.insertSessionExercise(
            SessionExerciseEntity(
                sessionId = sessionId,
                exerciseId = exerciseId,
                orderIndex = currentExerciseCount
            )
        )
        // Check for previous completed session's sets to determine default set count
        val prevSets = workoutDao.getLastCompletedSetsForExercise(exerciseId)
        val defaultSets = if (prevSets.isNotEmpty()) prevSets.size else 3

        val initialSets = (0 until defaultSets).map { setIndex ->
            SetLogEntity(
                sessionExerciseId = sessionExerciseId,
                setOrder = setIndex,
                weightKg = 0.0,
                reps = 0,
                rpe = null,
                isDone = false
            )
        }
        workoutDao.insertSetLogs(initialSets)
        return sessionExerciseId
    }

    suspend fun removeExerciseFromSession(sessionExerciseId: Long) {
        workoutDao.deleteSessionExercise(sessionExerciseId)
    }

    suspend fun addSetToExercise(
        sessionExerciseId: Long,
        currentSetCount: Int,
        defaultWeight: Double,
        defaultReps: Int,
        setType: String = "WORKING"
    ): Long {
        return workoutDao.insertSetLog(
            SetLogEntity(
                sessionExerciseId = sessionExerciseId,
                setOrder = currentSetCount,
                weightKg = defaultWeight,
                reps = defaultReps,
                rpe = null,
                isDone = false,
                setType = setType
            )
        )
    }

    suspend fun deleteSet(setId: Long) {
        workoutDao.deleteSetLog(setId)
    }

    suspend fun updateSet(setId: Long, weightKg: Double, reps: Int, rpe: Double?, isDone: Boolean) {
        workoutDao.updateSet(setId, weightKg, reps, rpe, isDone)
    }

    suspend fun updateSetType(setId: Long, setType: String) {
        workoutDao.updateSetType(setId, setType)
    }

    suspend fun updateSessionNote(sessionId: Long, note: String) {
        val session = workoutDao.getSessionById(sessionId) ?: return
        workoutDao.updateSession(session.copy(note = note))
    }

    suspend fun updateSessionName(sessionId: Long, name: String) {
        val session = workoutDao.getSessionById(sessionId) ?: return
        workoutDao.updateSession(session.copy(name = name))
    }

    suspend fun discardWorkout(sessionId: Long) {
        workoutDao.deleteSession(sessionId)
    }

    suspend fun deleteCompletedWorkout(sessionId: Long) {
        workoutDao.deleteSession(sessionId)
    }

    suspend fun finishWorkout(sessionId: Long): FinishedWorkoutSummary {
        val session = workoutDao.getSessionById(sessionId) ?: return FinishedWorkoutSummary(sessionId, 0, 0.0, 0, 0, 0)
        val endTime = System.currentTimeMillis()
        val duration = endTime - session.startTimeMillis

        val exercises = workoutDao.getSessionExercisesSync(sessionId)
        val sets = workoutDao.getAllSetsForSessionSync(sessionId)

        var totalVolume = 0.0
        var totalSets = sets.size
        var completedSets = 0
        var totalPrCount = 0

        for (ex in exercises) {
            val exSets = sets.filter { it.sessionExerciseId == ex.sessionExerciseId && it.isDone }
            // Fetch historical sets before this session to detect PRs
            val history = workoutDao.getAllCompletedSetsForExerciseSync(ex.exerciseId)
                .filter { it.sessionId != sessionId }
                .map { SetLogRecord(it.weightKg, it.reps) }
            val existingPRs = PRDetector.computeExistingPRs(history)

            var exerciseHadPR = false
            for (set in exSets) {
                // Warm-up sets do not count toward completed working sets count, volume, or PRs!
                if (set.setType == "WARMUP") {
                    continue
                }
                completedSets++
                totalVolume += (set.weightKg * set.reps)
                val pr = PRDetector.detectPR(existingPRs, SetLogRecord(set.weightKg, set.reps))
                if (pr.isAnyPR) {
                    exerciseHadPR = true
                }
            }
            if (exerciseHadPR) {
                totalPrCount++
            }
        }

        workoutDao.updateSession(
            session.copy(
                endTimeMillis = endTime,
                status = "COMPLETED",
                restTimerTargetEpochMillis = null,
                restTimerDurationSeconds = null
            )
        )

        return FinishedWorkoutSummary(
            sessionId = sessionId,
            durationMillis = duration,
            totalVolumeKg = totalVolume,
            totalSets = totalSets,
            completedSets = completedSets,
            prCount = totalPrCount
        )
    }

    suspend fun updateRestTimer(sessionId: Long, targetEpochMillis: Long?, durationSeconds: Int?) {
        workoutDao.updateRestTimer(sessionId, targetEpochMillis, durationSeconds)
    }

    suspend fun clearRestTimer(sessionId: Long) {
        workoutDao.updateRestTimer(sessionId, null, null)
    }

    suspend fun getLastCompletedSetsForExercise(exerciseId: Long): List<SetLogEntity> {
        return workoutDao.getLastCompletedSetsForExercise(exerciseId)
    }

    fun getAllCompletedSetsForExercise(exerciseId: Long): Flow<List<ExerciseHistoricalSet>> {
        return workoutDao.getAllCompletedSetsForExerciseFlow(exerciseId)
    }
}
