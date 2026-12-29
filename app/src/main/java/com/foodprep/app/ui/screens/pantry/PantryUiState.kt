package com.foodprep.app.ui.screens.pantry

import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.WaterSupply

enum class PantryTab(val label: String) {
    FOOD("Food Stock"),
    WATER("Water Reserve")
}

data class PantryUiState(
    val activeTab: PantryTab = PantryTab.FOOD,
    val searchQuery: String = "",
    val selectedCategory: FoodCategory? = null,
    val allFoodItems: List<FoodItem> = emptyList(),
    val filteredFoodItems: List<FoodItem> = emptyList(),
    val waterSupplies: List<WaterSupply> = emptyList(),
    val totalCalories: Int = 0,
    val totalWaterLiters: Double = 0.0
)
