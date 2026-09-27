package com.gymlog.app.domain.model

enum class MuscleMapStyle(val displayName: String) {
    STYLE_2D("2D Diagram"),
    STYLE_3D("3D Model");

    companion object {
        fun fromString(value: String?): MuscleMapStyle = when (value?.uppercase()) {
            "3D", "STYLE_3D" -> STYLE_3D
            else -> STYLE_2D
        }
    }
}
