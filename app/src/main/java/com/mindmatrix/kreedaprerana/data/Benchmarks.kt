package com.mindmatrix.kreedaprerana.data

/**
 * Preset benchmarks for "District Level Ready" badge.
 * For sprint events: score must be BELOW the threshold (faster is better).
 * For distance events: score must be ABOVE the threshold (further is better).
 */
object Benchmarks {

    private val sprintTypes = setOf("100m Sprint", "200m Sprint", "400m Sprint")

    // testType -> threshold score
    private val thresholds = mapOf(
        "100m Sprint" to 13.5,   // seconds — sub-13.5s = District Level Ready
        "200m Sprint" to 28.0,
        "400m Sprint" to 65.0,
        "Long Jump"   to  4.5,   // metres — 4.5m+ = District Level Ready
        "Shot Put"    to  8.0,
        "High Jump"   to  1.2
    )

    fun isSprint(testType: String) = testType in sprintTypes

    /**
     * Returns true if the score qualifies for "District Level Ready".
     */
    fun qualifies(testType: String, score: Double): Boolean {
        val threshold = thresholds[testType] ?: return false
        return if (isSprint(testType)) score <= threshold else score >= threshold
    }

    val allSports = listOf(
        "100m Sprint", "200m Sprint", "400m Sprint",
        "Long Jump", "High Jump", "Shot Put"
    )

    const val DISTRICT_BADGE = "District Level Ready"
}
