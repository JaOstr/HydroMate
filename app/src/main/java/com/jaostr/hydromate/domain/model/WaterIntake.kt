package com.jaostr.hydromate.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Represents a single water intake entry logged by the user.
 */
data class WaterIntake(
    val id: Long = 0,
    val amountMl: Int,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val date: LocalDate = timestamp.toLocalDate()
)
