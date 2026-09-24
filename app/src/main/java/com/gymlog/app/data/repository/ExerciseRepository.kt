package com.gymlog.app.data.repository

import com.gymlog.app.data.local.dao.ExerciseDao
import com.gymlog.app.data.local.entities.ExerciseEntity
import kotlinx.coroutines.flow.Flow

class ExerciseRepository(private val exerciseDao: ExerciseDao) {
    val allActiveExercises: Flow<List<ExerciseEntity>> = exerciseDao.getAllActive()
    val allExercises: Flow<List<ExerciseEntity>> = exerciseDao.getAll()

    fun getExerciseById(id: Long): Flow<ExerciseEntity?> = exerciseDao.getByIdFlow(id)
    suspend fun getExerciseByIdSync(id: Long): ExerciseEntity? = exerciseDao.getById(id)

    suspend fun addExercise(exercise: ExerciseEntity): Long {
        return exerciseDao.insert(exercise)
    }

    suspend fun updateExercise(exercise: ExerciseEntity) {
        exerciseDao.update(exercise)
    }

    suspend fun setArchived(id: Long, archived: Boolean) {
        exerciseDao.setArchived(id, archived)
    }

    suspend fun deleteCustomExercise(id: Long) {
        exerciseDao.deleteCustom(id)
    }
}
