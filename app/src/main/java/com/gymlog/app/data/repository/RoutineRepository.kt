package com.gymlog.app.data.repository

import com.gymlog.app.data.local.dao.RoutineDao
import com.gymlog.app.data.local.dao.RoutineExerciseDetail
import com.gymlog.app.data.local.dao.RoutineWithExerciseCount
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.data.local.entities.RoutineExerciseEntity
import kotlinx.coroutines.flow.Flow

class RoutineRepository(private val routineDao: RoutineDao) {
    val routinesWithCount: Flow<List<RoutineWithExerciseCount>> = routineDao.getRoutinesWithCount()
    val allRoutines: Flow<List<RoutineEntity>> = routineDao.getAllRoutinesFlow()

    suspend fun getAllRoutinesSync(): List<RoutineEntity> = routineDao.getAllRoutinesSync()
    suspend fun getRoutineById(id: Long): RoutineEntity? = routineDao.getRoutineById(id)
    fun getRoutineByIdFlow(id: Long): Flow<RoutineEntity?> = routineDao.getRoutineByIdFlow(id)

    fun getRoutineExercises(routineId: Long): Flow<List<RoutineExerciseDetail>> {
        return routineDao.getRoutineExercisesFlow(routineId)
    }

    suspend fun getRoutineExercisesSync(routineId: Long): List<RoutineExerciseDetail> {
        return routineDao.getRoutineExercisesSync(routineId)
    }

    suspend fun saveRoutine(
        routine: RoutineEntity,
        exercises: List<RoutineExerciseEntity>
    ): Long {
        val routineId = if (routine.id == 0L) {
            routineDao.insertRoutine(routine)
        } else {
            routineDao.updateRoutine(routine)
            routine.id
        }
        routineDao.replaceRoutineExercises(routineId, exercises)
        return routineId
    }

    suspend fun deleteRoutine(id: Long) {
        routineDao.deleteRoutine(id)
    }

    suspend fun duplicateRoutine(id: Long): Long {
        return routineDao.duplicateRoutine(id)
    }
}
