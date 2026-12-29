package com.foodprep.app.ui.screens.dashboard

import com.foodprep.app.domain.model.EmergencyGuide
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.ReadinessSummary

data class DashboardUiState(
    val profile: HouseholdProfile = HouseholdProfile(),
    val summary: ReadinessSummary = ReadinessSummary(
        overallScore = 0,
        readinessLevel = "Building",
        foodCoveragePercent = 0,
        waterCoveragePercent = 0,
        checklistCoveragePercent = 0,
        totalCaloriesStored = 0,
        targetCaloriesTotal = 1,
        foodDaysCovered = 0.0,
        totalWaterLitersStored = 0.0,
        targetWaterLitersTotal = 1.0,
        waterDaysCovered = 0.0,
        expiredItemsCount = 0,
        expiringSoonCount = 0,
        waterNeedsRotationCount = 0,
        completedChecklistCount = 0,
        totalChecklistCount = 0,
        priorityAlerts = emptyList()
    ),
    val searchQuery: String = "",
    val featuredFoods: List<FoodItem> = emptyList(),
    val favoriteFoods: List<FoodItem> = emptyList(),
    val categoryCounts: Map<FoodCategory, Int> = emptyMap(),
    val rotationQueue: List<FoodItem> = emptyList(),
    val guidePreviews: List<EmergencyGuide> = emptyList(),
    val searchMatchingFoods: List<FoodItem> = emptyList(),
    val searchMatchingCategories: List<FoodCategory> = emptyList(),
    val searchMatchingGuides: List<EmergencyGuide> = emptyList(),
    val isLoading: Boolean = true
) {
    val isSearching: Boolean
        get() = searchQuery.isNotBlank()

    val hasSearchResults: Boolean
        get() = searchMatchingFoods.isNotEmpty() ||
            searchMatchingCategories.isNotEmpty() ||
            searchMatchingGuides.isNotEmpty()
}
