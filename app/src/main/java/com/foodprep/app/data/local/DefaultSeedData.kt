package com.foodprep.app.data.local

import com.foodprep.app.domain.model.ChecklistCategory
import com.foodprep.app.domain.model.ChecklistItem
import com.foodprep.app.domain.model.EmergencyGuide
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.GuideCategory
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.StorageLocation
import com.foodprep.app.domain.model.WaterContainerType
import com.foodprep.app.domain.model.WaterSupply
import java.time.LocalDate

object DefaultSeedData {

    fun defaultProfile(): HouseholdProfile = HouseholdProfile(
        adults = 2,
        children = 1,
        seniors = 0,
        pets = 0,
        targetDays = 14,
        hotClimate = false,
        dietaryNotes = "Balanced family emergency pantry"
    )

    fun defaultFoodItems(today: LocalDate = LocalDate.now()): List<FoodItem> = listOf(
        FoodItem(
            id = "food-rice-1",
            name = "White Jasmine Rice",
            category = FoodCategory.GRAINS,
            quantity = 10.0,
            unit = "kg",
            caloriesPerUnit = 3600,
            expiryDateIso = today.plusMonths(24).toString(),
            location = StorageLocation.COOL_PANTRY,
            notes = "Sealed in airtight container with moisture absorber",
            isFavorite = true
        ),
        FoodItem(
            id = "food-beans-1",
            name = "Red Lentils",
            category = FoodCategory.PROTEIN,
            quantity = 4.0,
            unit = "kg",
            caloriesPerUnit = 3400,
            expiryDateIso = today.plusMonths(16).toString(),
            location = StorageLocation.COOL_PANTRY,
            notes = "Fast-cooking protein source"
        ),
        FoodItem(
            id = "food-tuna-1",
            name = "Canned Tuna in Oil",
            category = FoodCategory.PROTEIN,
            quantity = 12.0,
            unit = "cans",
            caloriesPerUnit = 280,
            expiryDateIso = today.plusMonths(18).toString(),
            location = StorageLocation.CABINET,
            notes = "No-cook protein; oil adds calories",
            isFavorite = true
        ),
        FoodItem(
            id = "food-oats-1",
            name = "Rolled Oats",
            category = FoodCategory.GRAINS,
            quantity = 3.0,
            unit = "kg",
            caloriesPerUnit = 3700,
            expiryDateIso = today.plusDays(24).toString(),
            location = StorageLocation.CABINET,
            notes = "Rotate into breakfast meals soon"
        ),
        FoodItem(
            id = "food-pb-1",
            name = "Peanut Butter",
            category = FoodCategory.READY_TO_EAT,
            quantity = 2.0,
            unit = "jars",
            caloriesPerUnit = 2600,
            expiryDateIso = today.plusMonths(9).toString(),
            location = StorageLocation.GO_BAG,
            notes = "450g jars, high energy density",
            isFavorite = true
        ),
        FoodItem(
            id = "food-soup-1",
            name = "Black Bean Chili",
            category = FoodCategory.CANNED_GOODS,
            quantity = 8.0,
            unit = "cans",
            caloriesPerUnit = 420,
            expiryDateIso = today.plusMonths(14).toString(),
            location = StorageLocation.BASEMENT_RACK,
            notes = "Pull-tab lids"
        ),
        FoodItem(
            id = "food-fruit-1",
            name = "Canned Peaches",
            category = FoodCategory.FRUITS_VEG,
            quantity = 6.0,
            unit = "cans",
            caloriesPerUnit = 210,
            expiryDateIso = today.plusDays(68).toString(),
            location = StorageLocation.BASEMENT_RACK,
            notes = "In juice for extra hydration"
        ),
        FoodItem(
            id = "food-oil-1",
            name = "Canola Cooking Oil",
            category = FoodCategory.FATS_OILS,
            quantity = 2.0,
            unit = "L",
            caloriesPerUnit = 8000,
            expiryDateIso = today.plusMonths(10).toString(),
            location = StorageLocation.COOL_PANTRY,
            notes = "Store away from heat and light"
        )
    )

    fun defaultWaterSupplies(today: LocalDate = LocalDate.now()): List<WaterSupply> = listOf(
        WaterSupply(
            id = "water-jug-1",
            label = "Kitchen 5-Gallon Jugs",
            liters = 38.0,
            containerType = WaterContainerType.WATER_JUG,
            lastRotatedIso = today.minusMonths(2).toString(),
            treated = true
        ),
        WaterSupply(
            id = "water-bottle-1",
            label = "Sealed Bottled Water Cases",
            liters = 24.0,
            containerType = WaterContainerType.SEALED_BOTTLES,
            lastRotatedIso = today.minusMonths(7).toString(),
            treated = true
        )
    )

    fun defaultChecklistItems(): List<ChecklistItem> = listOf(
        ChecklistItem(
            id = "chk-po-1",
            title = "Keep a manual can opener in the pantry",
            detail = "Test it on a standard can and store a backup in your go-bag.",
            category = ChecklistCategory.POWER_OUTAGE
        ),
        ChecklistItem(
            id = "chk-po-2",
            title = "Store an appliance thermometer in fridge & freezer",
            detail = "Helps confirm if food stayed below 4°C (40°F) during an outage.",
            category = ChecklistCategory.POWER_OUTAGE
        ),
        ChecklistItem(
            id = "chk-po-3",
            title = "Stock backup cooking fuel & lighter",
            detail = "Camp stove canisters, sterno cans, or solar cooker with waterproof matches.",
            category = ChecklistCategory.POWER_OUTAGE
        ),
        ChecklistItem(
            id = "chk-wt-1",
            title = "Maintain 72-hour minimum water reserve",
            detail = "Target at least 4 liters per person per day for drinking, cooking, and sanitation.",
            category = ChecklistCategory.WATER_SAFETY
        ),
        ChecklistItem(
            id = "chk-wt-2",
            title = "Pack water purification backup",
            detail = "Keep a gravity/pump filter or unscented bleach/purification tablets sealed.",
            category = ChecklistCategory.WATER_SAFETY
        ),
        ChecklistItem(
            id = "chk-wt-3",
            title = "Label water containers with fill dates",
            detail = "Rotate tap-filled water every 6 months; store off bare concrete.",
            category = ChecklistCategory.WATER_SAFETY
        ),
        ChecklistItem(
            id = "chk-sr-1",
            title = "Apply FIFO shelf rotation",
            detail = "Place newly purchased items behind older stock so earliest dates are used first.",
            category = ChecklistCategory.STORAGE_ROTATION
        ),
        ChecklistItem(
            id = "chk-sr-2",
            title = "Seal dry grains against pests & humidity",
            detail = "Use airtight food-grade buckets, glass jars, or heat-sealed mylar bags.",
            category = ChecklistCategory.STORAGE_ROTATION
        ),
        ChecklistItem(
            id = "chk-sr-3",
            title = "Run quarterly expiry inspection",
            detail = "Check for dented cans, rust, swelling, or oil going rancid.",
            category = ChecklistCategory.STORAGE_ROTATION
        ),
        ChecklistItem(
            id = "chk-gb-1",
            title = "Pack 3 days of no-cook foods per go-bag",
            detail = "Energy bars, nut butter packets, trail mix, dried fruit, and tuna pouches.",
            category = ChecklistCategory.GO_BAG
        ),
        ChecklistItem(
            id = "chk-gb-2",
            title = "Include electrolytes & instant drinks",
            detail = "ORS packets, coffee, or tea sachets help hydration and morale.",
            category = ChecklistCategory.GO_BAG
        ),
        ChecklistItem(
            id = "chk-gb-3",
            title = "Pack utensils, mess kit & wet wipes",
            detail = "Disposable plates/spoons reduce dishwashing water consumption.",
            category = ChecklistCategory.GO_BAG
        )
    )

    fun defaultGuides(): List<EmergencyGuide> = listOf(
        EmergencyGuide(
            id = "guide-power-outage",
            title = "Fridge & Freezer Safety During Outages",
            summary = "Know exact safe holding times when electricity goes out so you eat perishables safely and discard spoiled food.",
            category = GuideCategory.FOOD_SAFETY,
            readTimeMinutes = 3,
            keySteps = listOf(
                "Keep refrigerator and freezer doors closed as much as possible.",
                "A closed refrigerator stays safe for about 4 hours.",
                "A full freezer holds temperature for ~48 hours (24 hours if half-full).",
                "Group perishable food together and place blocks of ice or frozen water bottles inside.",
                "Eat fresh fridge items first, then freezer items, then pantry staples.",
                "When power returns, check thermometer: discard meat, dairy, eggs, or leftovers held above 4°C (40°F) for 2+ hours."
            ),
            warningNote = "Never taste food to determine if it is safe. When in doubt, throw it out."
        ),
        EmergencyGuide(
            id = "guide-water-purification",
            title = "Safe Water Disinfection Methods",
            summary = "Step-by-step boiling, filtration, and chemical treatment methods when tap water is unsafe or interrupted.",
            category = GuideCategory.WATER_TREATMENT,
            readTimeMinutes = 4,
            keySteps = listOf(
                "Filter cloudy water through clean cloth, coffee filter, or paper towels first.",
                "Boiling (most reliable): bring clear water to a rolling boil for 1 full minute (3 minutes above 2,000m elevation).",
                "Bleach disinfection: use ONLY unscented household liquid bleach (5–6% sodium hypochlorite).",
                "Add 2 drops of bleach per liter (or 8 drops per gallon) of clear water; double for slightly cloudy water.",
                "Stir well and wait 30 minutes before drinking. It should have a faint chlorine smell.",
                "Store treated water in sanitized, food-grade, tightly capped containers."
            ),
            warningNote = "Never use scented, color-safe, or splash-less bleach for drinking water."
        ),
        EmergencyGuide(
            id = "guide-fifo-rotation",
            title = "Building a Zero-Waste FIFO Pantry",
            summary = "First-In, First-Out rotation keeps your emergency food fresh, affordable, and familiar to your household.",
            category = GuideCategory.STORAGE,
            readTimeMinutes = 3,
            keySteps = listOf(
                "Stock foods your family already eats so emergencies don't cause stomach upset.",
                "Write purchase month and expiry date prominently on top of cans and bins with a marker.",
                "Always place newer stock behind older items so older items are consumed naturally.",
                "Keep storage areas cool (10–21°C / 50–70°F), dark, dry, and elevated off concrete floors.",
                "Use a rolling 3-day -> 14-day -> 30-day target instead of buying everything at once.",
                "Inspect cans twice a year for swelling, heavy rust, or seam dents."
            )
        ),
        EmergencyGuide(
            id = "guide-shelf-life",
            title = "Practical Shelf-Life Reference",
            summary = "Realistic storage timelines for core emergency staples kept in cool, airtight conditions.",
            category = GuideCategory.SHELF_LIFE,
            readTimeMinutes = 3,
            keySteps = listOf(
                "White rice, salt, sugar, honey: 10–30+ years when sealed airtight and dry.",
                "Dried beans, lentils, split peas, pasta: 8–20 years in oxygen-free containers (2–4 years in retail bags).",
                "Rolled oats & powdered milk: 1–2 years in retail packaging (10+ years sealed with oxygen absorbers).",
                "Canned meats, chili, beans, vegetables: 2–5 years past best-by date if cans remain intact.",
                "Peanut butter & cooking oils: 9–18 months (high fat foods go rancid over time).",
                "Brown rice & whole-wheat flour: 6–12 months due to natural oils."
            ),
            warningNote = "Discard any can that is bulging, leaking, spurting foam when opened, or smells off."
        ),
        EmergencyGuide(
            id = "guide-offgrid-cooking",
            title = "Cooking Safely Without Electricity",
            summary = "Low-fuel techniques and ventilation rules for preparing hot meals during blackouts.",
            category = GuideCategory.COOKING_OFFGRID,
            readTimeMinutes = 4,
            keySteps = listOf(
                "Prioritize no-cook meals (nut butter, canned tuna/beans, oats soaked overnight) on day 1.",
                "Soak dry beans, pasta, or rice in water beforehand to cut stove fuel usage by up to 60%.",
                "Use a thermal haybox or wrap a hot lidded pot in thick towels to finish simmering without flame.",
                "Use lids on every pot and cook one-pot meals to minimize water and fuel waste.",
                "Use gas/propane camp stoves and charcoal grills ONLY outdoors with full airflow."
            ),
            warningNote = "Carbon monoxide risk: never burn charcoal, camp stoves, or generators indoors or inside garages."
        )
    )
}
