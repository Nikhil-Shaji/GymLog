package com.gymlog.app.data.repository

import com.gymlog.app.data.local.dao.ScheduleDao
import com.gymlog.app.data.local.dao.ScheduleWithRoutine
import com.gymlog.app.data.local.entities.ScheduleEntryEntity
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(private val scheduleDao: ScheduleDao) {
    val fullSchedule: Flow<List<ScheduleWithRoutine>> = scheduleDao.getFullScheduleFlow()

    fun getScheduleForDayFlow(dayOfWeek: Int): Flow<ScheduleWithRoutine?> {
        return scheduleDao.getScheduleForDayFlow(dayOfWeek)
    }

    suspend fun getScheduleForDay(dayOfWeek: Int): ScheduleWithRoutine? {
        return scheduleDao.getScheduleForDay(dayOfWeek)
    }

    suspend fun setDayRoutine(dayOfWeek: Int, routineId: Long?) {
        scheduleDao.insertOrUpdateSchedule(
            ScheduleEntryEntity(
                dayOfWeek = dayOfWeek,
                routineId = routineId
            )
        )
    }
}
