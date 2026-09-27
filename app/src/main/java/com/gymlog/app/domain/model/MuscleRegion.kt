package com.gymlog.app.domain.model

enum class MuscleRegion(
    val id: String,
    val displayName: String,
    val anatomicalGroup: String
) {
    CHEST("chest", "Chest", "Pectoralis major & minor"),
    FRONT_DELTS("front_delts", "Front Delts", "Anterior Deltoid"),
    SIDE_DELTS("side_delts", "Side Delts", "Lateral Deltoid"),
    REAR_DELTS("rear_delts", "Rear Delts", "Posterior Deltoid"),
    BICEPS("biceps", "Biceps", "Biceps Brachii"),
    TRICEPS("triceps", "Triceps", "Triceps Brachii"),
    FOREARMS("forearms", "Forearms", "Brachioradialis & Forearm Flexors/Extensors"),
    ABS("abs", "Abs", "Rectus Abdominis"),
    OBLIQUES("obliques", "Obliques", "External Obliques"),
    LATS("lats", "Lats", "Latissimus Dorsi"),
    TRAPS("traps", "Traps", "Trapezius & Rhomboids"),
    LOWER_BACK("lower_back", "Lower Back", "Erector Spinae & Thoracolumbar Fascia"),
    GLUTES("glutes", "Glutes", "Gluteus Maximus & Medius"),
    QUADS("quads", "Quads", "Quadriceps Femoris"),
    HAMSTRINGS("hamstrings", "Hamstrings", "Biceps Femoris & Semitendinosus"),
    CALVES("calves", "Calves", "Gastrocnemius, Soleus & Tibialis"),
    ADDUCTORS("adductors", "Adductors", "Inner Thigh Adductor Group");

    companion object {
        private val ID_MAP = entries.associateBy { it.id }

        fun fromId(id: String): MuscleRegion? = ID_MAP[id.trim().lowercase()]

        fun parseCommaSeparated(csv: String?): List<MuscleRegion> {
            if (csv.isNullOrBlank()) return emptyList()
            return csv.split(",")
                .mapNotNull { fromId(it) }
        }

        fun toCommaSeparated(regions: Collection<MuscleRegion>): String {
            return regions.joinToString(",") { it.id }
        }
    }
}
