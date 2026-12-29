package com.foodprep.app

import com.foodprep.app.domain.model.ChecklistCategory
import com.foodprep.app.domain.model.ChecklistItem
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.StorageLocation
import com.foodprep.app.domain.model.WaterContainerType
import com.foodprep.app.domain.model.WaterSupply
import com.foodprep.app.domain.usecase.CalculateReadinessUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CalculateReadinessUseCaseTest {

    private val useCase = CalculateReadinessUseCase()
    private val today = LocalDate.of(2026, 12, 29)

    @Test
    fun emptyInventory_returnsZeroScoreAndAlerts() {
        val profile = HouseholdProfile(adults = 2, children = 0, seniors = 0, targetDays = 7)
        val result = useCase(profile, emptyList(), emptyList(), emptyList(), today)

        assertEquals(0, result.overallScore)
        assertEquals(0, result.foodCoveragePercent)
        assertEquals(0, result.waterCoveragePercent)
        assertEquals("Vulnerable", result.readinessLevel)
        assertTrue(result.priorityAlerts.any { it.contains("pantry is empty", ignoreCase = true) })
    }

    @Test
    fun fullyStockedHousehold_returnsHundredScore() {
        val profile = HouseholdProfile(adults = 1, children = 0, seniors = 0, targetDays = 10)
        val foods = listOf(
            FoodItem(
                id = "f1",
                name = "White Rice",
                category = FoodCategory.GRAINS,
                quantity = 10.0,
                unit = "kg",
                caloriesPerUnit = 3600, // 36,000 kcal > 22,000 target
                expiryDateIso = today.plusMonths(12).toString(),
                location = StorageLocation.COOL_PANTRY
            )
        )
        val waters = listOf(
            WaterSupply(
                id = "w1",
                label = "Drum",
                liters = 50.0, // > 40L target
                containerType = WaterContainerType.FOOD_GRADE_DRUM,
                lastRotatedIso = today.minusMonths(1).toString()
            )
        )
        val checks = listOf(
            ChecklistItem("c1", "Can opener", "", ChecklistCategory.POWER_OUTAGE, isCompleted = true)
        )

        val result = useCase(profile, foods, waters, checks, today)

        assertEquals(100, result.overallScore)
        assertEquals("Prepared", result.readinessLevel)
        assertEquals(100, result.foodCoveragePercent)
        assertEquals(100, result.waterCoveragePercent)
        assertEquals(100, result.checklistCoveragePercent)
    }

    @Test
    fun expiredItems_areExcludedFromCaloriesAndPenalized() {
        val profile = HouseholdProfile(adults = 1, children = 0, seniors = 0, targetDays = 10)
        val foods = listOf(
            FoodItem(
                id = "expired",
                name = "Old Oats",
                category = FoodCategory.GRAINS,
                quantity = 5.0,
                unit = "kg",
                caloriesPerUnit = 3600,
                expiryDateIso = today.minusDays(5).toString(),
                location = StorageLocation.CABINET
            ),
            FoodItem(
                id = "soon",
                name = "Canned Beans",
                category = FoodCategory.PROTEIN,
                quantity = 10.0,
                unit = "cans",
                caloriesPerUnit = 300,
                expiryDateIso = today.plusDays(12).toString(),
                location = StorageLocation.COOL_PANTRY
            )
        )

        val result = useCase(profile, foods, emptyList(), emptyList(), today)

        assertEquals(3000, result.totalCaloriesStored)
        assertEquals(1, result.expiredItemsCount)
        assertEquals(1, result.expiringSoonCount)
        assertTrue(result.priorityAlerts.any { it.contains("expired", ignoreCase = true) })
    }
}
