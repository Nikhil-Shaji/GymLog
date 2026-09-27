package com.gymlog.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class SettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val weightUnit: String = "KG",      // KG or LB
    val defaultRestSeconds: Int = 90,
    val themeMode: String = "SYSTEM",   // SYSTEM, LIGHT, DARK
    val keepScreenOn: Boolean = true,
    val barWeightKg: Double = 20.0,
    val availablePlatesKg: String = "25.0,20.0,15.0,10.0,5.0,2.5,1.25"
) {
    fun getAvailablePlatesList(): List<Double> {
        return availablePlatesKg.split(",")
            .mapNotNull { it.trim().toDoubleOrNull() }
            .filter { it > 0.0 }
            .sortedDescending()
    }
}
