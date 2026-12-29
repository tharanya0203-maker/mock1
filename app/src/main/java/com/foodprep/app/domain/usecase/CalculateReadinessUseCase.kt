package com.foodprep.app.domain.usecase

import com.foodprep.app.domain.model.ChecklistItem
import com.foodprep.app.domain.model.ExpiryStatus
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.ReadinessSummary
import com.foodprep.app.domain.model.WaterSupply
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Pure domain calculation computing household food, water, expiry,
 * and checklist readiness metrics (0..100 score).
 *
 * Score weighting:
 * - Food calories coverage: 45%
 * - Water supply coverage: 35%
 * - Checklist completion: 20%
 * - Small penalty for expired items (-4 each, capped at -20)
 */
class CalculateReadinessUseCase {

    operator fun invoke(
        profile: HouseholdProfile,
        foodItems: List<FoodItem>,
        waterSupplies: List<WaterSupply>,
        checklistItems: List<ChecklistItem>,
        today: LocalDate = LocalDate.now()
    ): ReadinessSummary {
        val dailyCalories = profile.dailyCaloriesNeeded.coerceAtLeast(1)
        val targetCalories = dailyCalories * profile.targetDays.coerceAtLeast(1)

        val validFoodItems = foodItems.filter { it.expiryStatus(today) != ExpiryStatus.EXPIRED }
        val totalCaloriesStored = validFoodItems.sumOf { it.totalCalories }
        val foodDaysCovered = totalCaloriesStored.toDouble() / dailyCalories.toDouble()
        val foodCoverageRatio = (totalCaloriesStored.toDouble() / targetCalories.toDouble()).coerceIn(0.0, 1.0)

        val dailyWater = profile.dailyWaterLitersNeeded.coerceAtLeast(0.5)
        val targetWater = dailyWater * profile.targetDays.coerceAtLeast(1)
        val totalWaterStored = waterSupplies.sumOf { it.liters }
        val waterDaysCovered = totalWaterStored / dailyWater
        val waterCoverageRatio = (totalWaterStored / targetWater).coerceIn(0.0, 1.0)

        val totalChecklist = checklistItems.size
        val completedChecklist = checklistItems.count { it.isCompleted }
        val checklistRatio = if (totalChecklist == 0) 0.0 else completedChecklist.toDouble() / totalChecklist.toDouble()

        val expiredCount = foodItems.count { it.expiryStatus(today) == ExpiryStatus.EXPIRED }
        val expiringSoonCount = foodItems.count { it.expiryStatus(today) == ExpiryStatus.EXPIRING_SOON }
        val waterNeedsRotationCount = waterSupplies.count { it.needsRotation(today) }

        val rawScore = (foodCoverageRatio * 45.0) + (waterCoverageRatio * 35.0) + (checklistRatio * 20.0)
        val expiryPenalty = (expiredCount * 4).coerceAtMost(20)
        val overallScore = (rawScore - expiryPenalty).roundToInt().coerceIn(0, 100)

        val readinessLevel = when {
            overallScore >= 85 -> "Prepared"
            overallScore >= 60 -> "Steady"
            overallScore >= 35 -> "Building"
            else -> "Vulnerable"
        }

        val alerts = buildList {
            if (expiredCount > 0) {
                add("$expiredCount food item${if (expiredCount == 1) "" else "s"} expired — remove or replace immediately.")
            }
            if (waterDaysCovered < 3.0) {
                add("Water reserves are below the critical 72-hour minimum (${String.format("%.1f", waterDaysCovered)} days).")
            }
            if (expiringSoonCount > 0) {
                add("$expiringSoonCount food item${if (expiringSoonCount == 1) "" else "s"} expiring within 30 days — rotate into meals.")
            }
            if (waterNeedsRotationCount > 0) {
                add("$waterNeedsRotationCount water container${if (waterNeedsRotationCount == 1) "" else "s"} overdue for 6-month rotation.")
            }
            if (foodDaysCovered < profile.targetDays && foodItems.isNotEmpty()) {
                val deficitDays = (profile.targetDays - foodDaysCovered).coerceAtLeast(0.0)
                add("Add ~${String.format("%.1f", deficitDays)} more days of calories to reach your ${profile.targetDays}-day goal.")
            }
            if (foodItems.isEmpty()) {
                add("Your pantry is empty. Add staples or use the Plan tab to calculate supplies.")
            }
        }

        return ReadinessSummary(
            overallScore = overallScore,
            readinessLevel = readinessLevel,
            foodCoveragePercent = (foodCoverageRatio * 100).roundToInt(),
            waterCoveragePercent = (waterCoverageRatio * 100).roundToInt(),
            checklistCoveragePercent = (checklistRatio * 100).roundToInt(),
            totalCaloriesStored = totalCaloriesStored,
            targetCaloriesTotal = targetCalories,
            foodDaysCovered = foodDaysCovered,
            totalWaterLitersStored = totalWaterStored,
            targetWaterLitersTotal = targetWater,
            waterDaysCovered = waterDaysCovered,
            expiredItemsCount = expiredCount,
            expiringSoonCount = expiringSoonCount,
            waterNeedsRotationCount = waterNeedsRotationCount,
            completedChecklistCount = completedChecklist,
            totalChecklistCount = totalChecklist,
            priorityAlerts = alerts
        )
    }
}
