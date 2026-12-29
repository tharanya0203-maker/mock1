package com.foodprep.app.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class FoodCategory(val label: String) {
    GRAINS("Grains & Pasta"),
    PROTEIN("Proteins & Beans"),
    CANNED_GOODS("Canned Goods"),
    FRUITS_VEG("Fruits & Veg"),
    FATS_OILS("Fats & Oils"),
    DAIRY_SHELF("Shelf Dairy"),
    READY_TO_EAT("Ready-to-Eat"),
    STAPLES("Staples & Seasonings")
}

enum class StorageLocation(val label: String) {
    COOL_PANTRY("Cool Pantry"),
    BASEMENT_RACK("Basement Rack"),
    GO_BAG("Go-Bag / Kit"),
    CABINET("Kitchen Cabinet"),
    ROOT_CELLAR("Root Cellar")
}

enum class ExpiryStatus(val label: String) {
    EXPIRED("Expired"),
    EXPIRING_SOON("Expiring Soon"),
    ROTATE_NEXT("Rotate Within 90d"),
    FRESH("Fresh")
}

data class FoodItem(
    val id: String,
    val name: String,
    val category: FoodCategory,
    val quantity: Double,
    val unit: String,
    val caloriesPerUnit: Int,
    val expiryDateIso: String,
    val location: StorageLocation,
    val notes: String = "",
    val isFavorite: Boolean = false
) {
    val totalCalories: Int
        get() = (quantity * caloriesPerUnit).toInt()

    fun daysUntilExpiry(today: LocalDate = LocalDate.now()): Long {
        return try {
            ChronoUnit.DAYS.between(today, LocalDate.parse(expiryDateIso))
        } catch (_: Exception) {
            365L
        }
    }

    fun expiryStatus(today: LocalDate = LocalDate.now()): ExpiryStatus {
        val days = daysUntilExpiry(today)
        return when {
            days < 0 -> ExpiryStatus.EXPIRED
            days <= 30 -> ExpiryStatus.EXPIRING_SOON
            days <= 90 -> ExpiryStatus.ROTATE_NEXT
            else -> ExpiryStatus.FRESH
        }
    }
}
