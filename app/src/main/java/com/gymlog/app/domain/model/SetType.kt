package com.gymlog.app.domain.model

enum class SetType(val label: String, val shortBadge: String) {
    WORKING("Working Set", ""),
    WARMUP("Warm-up Set", "W"),
    DROP("Drop Set", "D"),
    FAILURE("To Failure", "F");

    val isWarmup: Boolean get() = this == WARMUP
    val countsTowardsVolumeAndPR: Boolean get() = this != WARMUP

    companion object {
        fun fromString(value: String?): SetType {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: WORKING
        }

        fun isValid(value: String?): Boolean {
            return entries.any { it.name.equals(value, ignoreCase = true) }
        }
    }
}
