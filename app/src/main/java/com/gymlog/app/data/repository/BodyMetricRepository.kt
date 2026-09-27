package com.gymlog.app.data.repository

import com.gymlog.app.data.local.dao.BodyMetricDao
import com.gymlog.app.data.local.entities.BodyMetricEntity
import kotlinx.coroutines.flow.Flow

class BodyMetricRepository(private val bodyMetricDao: BodyMetricDao) {
    val allMetrics: Flow<List<BodyMetricEntity>> = bodyMetricDao.getAll()
    val weightHistory: Flow<List<BodyMetricEntity>> = bodyMetricDao.getWeightHistory()
    val latestWeightMetric: Flow<BodyMetricEntity?> = bodyMetricDao.getLatestWeightMetric()
    val latestHeightMetric: Flow<BodyMetricEntity?> = bodyMetricDao.getLatestHeightMetric()

    suspend fun getMetricById(id: Long): BodyMetricEntity? = bodyMetricDao.getById(id)

    suspend fun addMetric(metric: BodyMetricEntity): Long = bodyMetricDao.insert(metric)

    suspend fun updateMetric(metric: BodyMetricEntity) = bodyMetricDao.update(metric)

    suspend fun deleteMetric(id: Long) = bodyMetricDao.deleteById(id)
}
