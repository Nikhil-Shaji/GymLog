package com.gymlog.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymlog.app.data.local.entities.SettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<SettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsSync(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInitial(settings: SettingsEntity)

    @Update
    suspend fun updateSettings(settings: SettingsEntity)

    @Query("UPDATE user_settings SET weightUnit = :unit WHERE id = 1")
    suspend fun updateWeightUnit(unit: String)

    @Query("UPDATE user_settings SET defaultRestSeconds = :seconds WHERE id = 1")
    suspend fun updateDefaultRestSeconds(seconds: Int)

    @Query("UPDATE user_settings SET themeMode = :mode WHERE id = 1")
    suspend fun updateThemeMode(mode: String)

    @Query("UPDATE user_settings SET keepScreenOn = :keepOn WHERE id = 1")
    suspend fun updateKeepScreenOn(keepOn: Boolean)

    @Query("UPDATE user_settings SET barWeightKg = :barWeightKg WHERE id = 1")
    suspend fun updateBarWeight(barWeightKg: Double)

    @Query("UPDATE user_settings SET availablePlatesKg = :platesCsv WHERE id = 1")
    suspend fun updateAvailablePlates(platesCsv: String)
}
