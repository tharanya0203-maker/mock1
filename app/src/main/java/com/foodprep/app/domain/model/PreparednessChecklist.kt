package com.foodprep.app.domain.model

enum class ChecklistCategory(val label: String) {
    POWER_OUTAGE("Power Outage"),
    WATER_SAFETY("Water & Sanitation"),
    STORAGE_ROTATION("Storage & Rotation"),
    GO_BAG("Grab-and-Go Kit")
}

data class ChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val category: ChecklistCategory,
    val isCompleted: Boolean = false,
    val isCustom: Boolean = false
)
