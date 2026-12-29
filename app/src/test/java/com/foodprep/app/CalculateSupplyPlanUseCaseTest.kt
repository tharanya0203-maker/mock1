package com.foodprep.app

import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.usecase.CalculateSupplyPlanUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateSupplyPlanUseCaseTest {

    private val useCase = CalculateSupplyPlanUseCase()

    @Test
    fun computesCaloriesAndWaterForStandardHousehold() {
        val profile = HouseholdProfile(
            adults = 2,
            children = 1,
            seniors = 1,
            pets = 2,
            targetDays = 14,
            hotClimate = false
        )

        val plan = useCase(profile)

        val expectedDailyCalories = (2 * 2200) + 1600 + 1850
        assertEquals(4, plan.householdSize)
        assertEquals(14, plan.targetDays)
        assertEquals(expectedDailyCalories * 14, plan.totalCaloriesRequired)
        val expectedWater = ((4 * 4.0) + (2 * 0.75)) * 14
        assertEquals(expectedWater, plan.totalWaterLitersRequired, 0.01)
        assertTrue(plan.recommendations.size >= 8)
    }

    @Test
    fun hotClimateIncreasesWaterRequirement() {
        val temperate = useCase(HouseholdProfile(adults = 2, children = 0, targetDays = 7, hotClimate = false))
        val hot = useCase(HouseholdProfile(adults = 2, children = 0, targetDays = 7, hotClimate = true))

        assertTrue(hot.totalWaterLitersRequired > temperate.totalWaterLitersRequired)
        assertEquals(56.0, temperate.totalWaterLitersRequired, 0.01)
        assertEquals(70.0, hot.totalWaterLitersRequired, 0.01)
    }
}
