package com.jaostr.hydromate.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jaostr.hydromate.domain.model.WaterIntake
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(tableName = "water_intake")
data class WaterIntakeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amountMl: Int,
    val timestamp: Long, // epoch millis
    val date: String     // ISO date string "2026-04-14"
) {
    fun toDomain(): WaterIntake = WaterIntake(
        id = id,
        amountMl = amountMl,
        timestamp = LocalDateTime.ofEpochSecond(
            timestamp / 1000, 0,
            java.time.ZoneOffset.systemDefault().rules.getOffset(
                java.time.Instant.ofEpochMilli(timestamp)
            )
        ),
        date = LocalDate.parse(date)
    )

    companion object {
        fun fromDomain(intake: WaterIntake): WaterIntakeEntity = WaterIntakeEntity(
            id = intake.id,
            amountMl = intake.amountMl,
            timestamp = intake.timestamp
                .atZone(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
            date = intake.date.toString()
        )
    }
}
