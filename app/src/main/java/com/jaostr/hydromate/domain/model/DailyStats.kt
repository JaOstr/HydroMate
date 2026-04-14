package com.jaostr.hydromate.domain.model

import java.time.LocalDate

/**
 * Aggregated water intake stats for a single day.
 */
data class DailyStats(
    val date: LocalDate,
    val totalMl: Int,
    val goalMl: Int,
    val entryCount: Int
) {
    val progress: Float
        get() = if (goalMl > 0) (totalMl.toFloat() / goalMl).coerceIn(0f, 1.5f) else 0f

    val goalMet: Boolean
        get() = totalMl >= goalMl
}
