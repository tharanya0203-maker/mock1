package com.foodprep.app.domain.usecase

import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.SupplyPlan
import com.foodprep.app.domain.model.SupplyRecommendation
import kotlin.math.ceil

/**
 * Generates an emergency food & water supply plan proportional to household size,
 * climate adjustment, and target duration using practical shelf-stable staples.
 */
class CalculateSupplyPlanUseCase {

    operator fun invoke(profile: HouseholdProfile): SupplyPlan {
        val days = profile.targetDays.coerceAtLeast(1)
        val totalCalories = profile.dailyCaloriesNeeded * days
        val totalWater = profile.dailyWaterLitersNeeded * days
        val drinkingWater = totalWater * 0.65
        val cookingHygieneWater = totalWater * 0.35

        // Practical calorie allocation across resilient pantry categories
        val riceKg = roundUpHalf((totalCalories * 0.28) / 3600.0)          // ~3,600 kcal/kg dry white rice
        val oatsPastaKg = roundUpHalf((totalCalories * 0.14) / 3550.0)     // ~3,550 kcal/kg pasta/oats
        val dryBeansKg = roundUpHalf((totalCalories * 0.16) / 3400.0)      // ~3,400 kcal/kg dried legumes
        val cannedProtein = ceil((totalCalories * 0.14) / 280.0)           // ~280 kcal per tuna/chicken can
        val cookingOilLiters = roundUpHalf((totalCalories * 0.10) / 8000.0) // ~8,000 kcal/L olive/canola oil
        val nutButterJars = ceil((totalCalories * 0.08) / 2600.0)          // ~2,600 kcal per 450g jar
        val cannedVegFruit = ceil((totalCalories * 0.05) / 160.0)          // ~160 kcal per can
        val readyMeals = ceil((totalCalories * 0.05) / 420.0)              // ~420 kcal per ready pouch/can

        val recommendations = listOf(
            SupplyRecommendation(
                name = "White Rice (Sealed)",
                category = FoodCategory.GRAINS,
                quantity = riceKg,
                unit = "kg",
                caloriesPerUnit = 3600,
                storageTip = "Store in airtight food-grade buckets or mylar bags; lasts 10+ years cool & dry."
            ),
            SupplyRecommendation(
                name = "Rolled Oats & Dry Pasta",
                category = FoodCategory.GRAINS,
                quantity = oatsPastaKg,
                unit = "kg",
                caloriesPerUnit = 3550,
                storageTip = "Keep off concrete floors and away from moisture; rotate every 18–24 months."
            ),
            SupplyRecommendation(
                name = "Dried Beans & Lentils",
                category = FoodCategory.PROTEIN,
                quantity = dryBeansKg,
                unit = "kg",
                caloriesPerUnit = 3400,
                storageTip = "Lentils cook fastest without soaking — ideal when fuel is limited."
            ),
            SupplyRecommendation(
                name = "Canned Tuna / Chicken",
                category = FoodCategory.PROTEIN,
                quantity = cannedProtein,
                unit = "cans",
                caloriesPerUnit = 280,
                storageTip = "Ready to eat cold with zero cooking needed during power outages."
            ),
            SupplyRecommendation(
                name = "Cooking Oil",
                category = FoodCategory.FATS_OILS,
                quantity = cookingOilLiters,
                unit = "L",
                caloriesPerUnit = 8000,
                storageTip = "High-density calories; store in a dark cabinet and rotate annually."
            ),
            SupplyRecommendation(
                name = "Peanut Butter",
                category = FoodCategory.READY_TO_EAT,
                quantity = nutButterJars,
                unit = "jars",
                caloriesPerUnit = 2600,
                storageTip = "Calorie-dense no-cook staple favored in 72-hour and family kits."
            ),
            SupplyRecommendation(
                name = "Canned Fruits & Vegetables",
                category = FoodCategory.FRUITS_VEG,
                quantity = cannedVegFruit,
                unit = "cans",
                caloriesPerUnit = 160,
                storageTip = "Provides micronutrients and usable liquid when water is scarce."
            ),
            SupplyRecommendation(
                name = "Ready-to-Eat Soups / Chili",
                category = FoodCategory.CANNED_GOODS,
                quantity = readyMeals,
                unit = "cans",
                caloriesPerUnit = 420,
                storageTip = "Pack a manual can opener alongside your canned meals."
            )
        )

        return SupplyPlan(
            householdSize = profile.totalPeople,
            targetDays = days,
            totalCaloriesRequired = totalCalories,
            totalWaterLitersRequired = totalWater,
            drinkingWaterLiters = drinkingWater,
            cookingHygieneWaterLiters = cookingHygieneWater,
            recommendations = recommendations
        )
    }

    private fun roundUpHalf(value: Double): Double = ceil(value * 2.0) / 2.0
}
