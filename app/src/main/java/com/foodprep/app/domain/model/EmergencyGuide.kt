package com.foodprep.app.domain.model

enum class GuideCategory(val label: String) {
    FOOD_SAFETY("Food Safety"),
    WATER_TREATMENT("Water Treatment"),
    SHELF_LIFE("Shelf Life"),
    COOKING_OFFGRID("Off-Grid Cooking"),
    STORAGE("Storage & FIFO")
}

data class EmergencyGuide(
    val id: String,
    val title: String,
    val summary: String,
    val category: GuideCategory,
    val readTimeMinutes: Int,
    val keySteps: List<String>,
    val warningNote: String? = null
)
