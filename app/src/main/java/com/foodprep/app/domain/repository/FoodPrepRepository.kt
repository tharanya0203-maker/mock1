package com.foodprep.app.domain.repository

import com.foodprep.app.domain.model.ChecklistItem
import com.foodprep.app.domain.model.EmergencyGuide
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.WaterSupply
import kotlinx.coroutines.flow.Flow

interface FoodPrepRepository {
    val foodItems: Flow<List<FoodItem>>
    val waterSupplies: Flow<List<WaterSupply>>
    val householdProfile: Flow<HouseholdProfile>
    val checklistItems: Flow<List<ChecklistItem>>
    val emergencyGuides: Flow<List<EmergencyGuide>>

    suspend fun upsertFoodItem(item: FoodItem)
    suspend fun deleteFoodItem(id: String)
    suspend fun adjustFoodQuantity(id: String, delta: Double)
    suspend fun toggleFoodFavorite(id: String)

    suspend fun upsertWaterSupply(supply: WaterSupply)
    suspend fun deleteWaterSupply(id: String)
    suspend fun markWaterRotated(id: String)

    suspend fun updateHouseholdProfile(profile: HouseholdProfile)

    suspend fun toggleChecklistItem(id: String)
    suspend fun addCustomChecklistItem(item: ChecklistItem)
    suspend fun deleteChecklistItem(id: String)
    suspend fun resetChecklist()
}
