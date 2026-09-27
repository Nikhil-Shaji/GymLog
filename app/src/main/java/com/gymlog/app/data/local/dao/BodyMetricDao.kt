package com.gymlog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymlog.app.data.local.entities.BodyMetricEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyMetricDao {
    @Query("SELECT * FROM body_metrics ORDER BY dateEpochMillis DESC, id DESC")
    fun getAll(): Flow<List<BodyMetricEntity>>

    @Query("SELECT * FROM body_metrics WHERE id = :id")
    suspend fun getById(id: Long): BodyMetricEntity?

    @Query("SELECT * FROM body_metrics WHERE weightKg IS NOT NULL ORDER BY dateEpochMillis ASC, id ASC")
    fun getWeightHistory(): Flow<List<BodyMetricEntity>>

    @Query("SELECT * FROM body_metrics WHERE weightKg IS NOT NULL ORDER BY dateEpochMillis DESC, id DESC LIMIT 1")
    fun getLatestWeightMetric(): Flow<BodyMetricEntity?>

    @Query("SELECT * FROM body_metrics WHERE heightCm IS NOT NULL ORDER BY dateEpochMillis DESC, id DESC LIMIT 1")
    fun getLatestHeightMetric(): Flow<BodyMetricEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(metric: BodyMetricEntity): Long

    @Update
    suspend fun update(metric: BodyMetricEntity)

    @Delete
    suspend fun delete(metric: BodyMetricEntity)

    @Query("DELETE FROM body_metrics WHERE id = :id")
    suspend fun deleteById(id: Long)
}
