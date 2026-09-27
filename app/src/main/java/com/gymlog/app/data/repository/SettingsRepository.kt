package com.gymlog.app.data.repository

import com.gymlog.app.data.local.dao.SettingsDao
import com.gymlog.app.data.local.entities.SettingsEntity
import com.gymlog.app.domain.model.ThemeMode
import com.gymlog.app.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val settingsDao: SettingsDao) {
    val settings: Flow<SettingsEntity> = settingsDao.getSettingsFlow().map { it ?: SettingsEntity() }

    suspend fun getSettingsSync(): SettingsEntity = settingsDao.getSettingsSync() ?: SettingsEntity()

    suspend fun setWeightUnit(unit: WeightUnit) {
        settingsDao.updateWeightUnit(unit.name)
    }

    suspend fun setDefaultRestSeconds(seconds: Int) {
        settingsDao.updateDefaultRestSeconds(seconds)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        settingsDao.updateThemeMode(mode.name)
    }

    suspend fun setKeepScreenOn(keepOn: Boolean) {
        settingsDao.updateKeepScreenOn(keepOn)
    }

    suspend fun setBarWeight(barWeightKg: Double) {
        settingsDao.updateBarWeight(barWeightKg)
    }

    suspend fun setAvailablePlates(plates: List<Double>) {
        val csv = plates.sortedDescending().joinToString(",") { it.toString() }
        settingsDao.updateAvailablePlates(csv)
    }
}
