package com.gymlog.app.domain.search

/**
 * Utility for flexible exercise search matching:
 * - Case-insensitive whitespace & punctuation tokenization.
 * - Out-of-order token matching (all tokens must match the exercise name).
 * - Morphological normalization for common fitness terms (singular/plural variations like
 *   tricep <-> triceps, bicep <-> biceps, delt <-> delts, ab <-> abs, calf <-> calves).
 * - Guarded short-token (length <= 2) matching: matches as word prefixes to prevent false
 *   positives (e.g. query "ab" matches "Ab Wheel Rollout" and "Abdominal Crunch", but NOT "Cable").
 */
object ExerciseSearch {

    private val PUNCTUATION_REGEX = Regex("[^a-zA-Z0-9]+")

    /**
     * Canonical synonym / morphological normalization mapping.
     * Plural and singular forms map to a single canonical representation.
     */
    private val NORMALIZATION_MAP = mapOf(
        "triceps" to "tricep",
        "tricep" to "tricep",
        "biceps" to "bicep",
        "bicep" to "bicep",
        "delts" to "delt",
        "delt" to "delt",
        "abs" to "ab",
        "ab" to "ab",
        "calves" to "calf",
        "calf" to "calf",
        "quads" to "quad",
        "quad" to "quad",
        "lats" to "lat",
        "lat" to "lat",
        "traps" to "trap",
        "trap" to "trap",
        "glutes" to "glute",
        "glute" to "glute",
        "hamstrings" to "hamstring",
        "hamstring" to "hamstring",
        "pecs" to "pec",
        "pec" to "pec",
        "shrugs" to "shrug",
        "shrug" to "shrug",
        "curls" to "curl",
        "curl" to "curl",
        "raises" to "raise",
        "raise" to "raise",
        "extensions" to "extension",
        "extension" to "extension",
        "crunches" to "crunch",
        "crunch" to "crunch",
        "presses" to "press",
        "press" to "press",
        "flies" to "fly",
        "flyes" to "fly",
        "flys" to "fly",
        "fly" to "fly",
        "pushups" to "pushup",
        "pushup" to "pushup",
        "pullups" to "pullup",
        "pullup" to "pullup"
    )

    fun normalizeToken(token: String): String {
        val lower = token.lowercase()
        return NORMALIZATION_MAP[lower] ?: lower
    }

    fun tokenize(text: String): List<String> {
        return text
            .split(PUNCTUATION_REGEX)
            .filter { it.isNotBlank() }
    }

    /**
     * Checks if [exerciseName] matches the user [query].
     *
     * Returns true if query is blank.
     * Otherwise, returns true if EVERY token in [query] matches against [exerciseName].
     */
    fun matches(exerciseName: String, query: String): Boolean {
        if (query.isBlank()) return true

        val queryTokens = tokenize(query).map { normalizeToken(it) }
        if (queryTokens.isEmpty()) return true

        val nameTokens = tokenize(exerciseName)
        val rawLowerWords = nameTokens.map { it.lowercase() }
        val normalizedWords = rawLowerWords.map { normalizeToken(it) }
        val compactCleanName = exerciseName.filter { it.isLetterOrDigit() }.lowercase()

        return queryTokens.all { qToken ->
            if (qToken.length <= 2) {
                // Short tokens (<= 2 chars, e.g. "ab") must match as word prefix to prevent false positives
                // such as "ab" matching "Cable" or "Barbell".
                rawLowerWords.any { it.startsWith(qToken) } ||
                    normalizedWords.any { it.startsWith(qToken) }
            } else {
                // Tokens >= 3 chars can match as substrings of any word in raw or normalized name,
                // or against the compact alphanumeric name (handling e.g. "pushup" matching "Push-Up").
                rawLowerWords.any { it.contains(qToken) } ||
                    normalizedWords.any { it.contains(qToken) } ||
                    compactCleanName.contains(qToken)
            }
        }
    }
}
