package com.foodprep.app.domain.model

data class SupplyRecommendation(
    val name: String,
    val category: FoodCategory,
    val quantity: Double,
    val unit: String,
    val caloriesPerUnit: Int,
    val storageTip: String
)

data class SupplyPlan(
    val householdSize: Int,
    val targetDays: Int,
    val totalCaloriesRequired: Int,
    val totalWaterLitersRequired: Double,
    val drinkingWaterLiters: Double,
    val cookingHygieneWaterLiters: Double,
    val recommendations: List<SupplyRecommendation>
)

data class ReadinessSummary(
    val overallScore: Int,
    val readinessLevel: String,
    val foodCoveragePercent: Int,
    val waterCoveragePercent: Int,
    val checklistCoveragePercent: Int,
    val totalCaloriesStored: Int,
    val targetCaloriesTotal: Int,
    val foodDaysCovered: Double,
    val totalWaterLitersStored: Double,
    val targetWaterLitersTotal: Double,
    val waterDaysCovered: Double,
    val expiredItemsCount: Int,
    val expiringSoonCount: Int,
    val waterNeedsRotationCount: Int,
    val completedChecklistCount: Int,
    val totalChecklistCount: Int,
    val priorityAlerts: List<String>
)
