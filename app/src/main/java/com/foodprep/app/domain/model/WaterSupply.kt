package com.foodprep.app.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class WaterContainerType(val label: String) {
    SEALED_BOTTLES("Sealed Bottles"),
    WATER_JUG("5-Gallon Jug"),
    FOOD_GRADE_DRUM("Storage Drum"),
    WATER_BRICK("Water Bricks")
}

data class WaterSupply(
    val id: String,
    val label: String,
    val liters: Double,
    val containerType: WaterContainerType,
    val lastRotatedIso: String,
    val treated: Boolean = true
) {
    fun monthsSinceRotation(today: LocalDate = LocalDate.now()): Long {
        return try {
            ChronoUnit.MONTHS.between(LocalDate.parse(lastRotatedIso), today).coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    fun needsRotation(today: LocalDate = LocalDate.now()): Boolean =
        monthsSinceRotation(today) >= 6
}
