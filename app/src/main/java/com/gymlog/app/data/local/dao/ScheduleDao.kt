package com.gymlog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gymlog.app.data.local.entities.ScheduleEntryEntity
import kotlinx.coroutines.flow.Flow

data class ScheduleWithRoutine(
    val dayOfWeek: Int,
    val routineId: Long?,
    val routineName: String?
)

@Dao
interface ScheduleDao {
    @Query("""
        SELECT s.dayOfWeek, s.routineId, r.name as routineName
        FROM schedule_entries s
        LEFT JOIN routines r ON s.routineId = r.id
        ORDER BY s.dayOfWeek ASC
    """)
    fun getFullScheduleFlow(): Flow<List<ScheduleWithRoutine>>

    @Query("""
        SELECT s.dayOfWeek, s.routineId, r.name as routineName
        FROM schedule_entries s
        LEFT JOIN routines r ON s.routineId = r.id
        WHERE s.dayOfWeek = :dayOfWeek
        LIMIT 1
    """)
    suspend fun getScheduleForDay(dayOfWeek: Int): ScheduleWithRoutine?

    @Query("""
        SELECT s.dayOfWeek, s.routineId, r.name as routineName
        FROM schedule_entries s
        LEFT JOIN routines r ON s.routineId = r.id
        WHERE s.dayOfWeek = :dayOfWeek
        LIMIT 1
    """)
    fun getScheduleForDayFlow(dayOfWeek: Int): Flow<ScheduleWithRoutine?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSchedule(entry: ScheduleEntryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInitialDays(entries: List<ScheduleEntryEntity>)
}
