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
    val keepScreenOn: Boolean = true
)
