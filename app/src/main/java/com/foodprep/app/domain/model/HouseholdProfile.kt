package com.foodprep.app.domain.model

data class HouseholdProfile(
    val adults: Int = 2,
    val children: Int = 1,
    val seniors: Int = 0,
    val pets: Int = 0,
    val targetDays: Int = 14,
    val hotClimate: Boolean = false,
    val dietaryNotes: String = ""
) {
    val totalPeople: Int
        get() = (adults + children + seniors).coerceAtLeast(1)

    val dailyCaloriesNeeded: Int
        get() = (adults * 2200) + (children * 1600) + (seniors * 1850)

    val dailyWaterLitersNeeded: Double
        get() {
            val basePerPerson = if (hotClimate) 5.0 else 4.0 // Drinking + cooking + basic hygiene
            val petWater = pets * 0.75
            return (totalPeople * basePerPerson) + petWater
        }
}
