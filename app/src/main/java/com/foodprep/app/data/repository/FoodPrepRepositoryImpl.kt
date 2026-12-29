package com.foodprep.app.data.repository

import com.foodprep.app.data.local.DefaultSeedData
import com.foodprep.app.data.local.FoodPrepLocalDataSource
import com.foodprep.app.domain.model.ChecklistItem
import com.foodprep.app.domain.model.EmergencyGuide
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.WaterSupply
import com.foodprep.app.domain.repository.FoodPrepRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

class FoodPrepRepositoryImpl(
    private val localDataSource: FoodPrepLocalDataSource
) : FoodPrepRepository {

    override val foodItems: Flow<List<FoodItem>> = localDataSource.foodItems
    override val waterSupplies: Flow<List<WaterSupply>> = localDataSource.waterSupplies
    override val householdProfile: Flow<HouseholdProfile> = localDataSource.householdProfile
    override val checklistItems: Flow<List<ChecklistItem>> = localDataSource.checklistItems
    override val emergencyGuides: Flow<List<EmergencyGuide>> = flowOf(DefaultSeedData.defaultGuides())

    override suspend fun upsertFoodItem(item: FoodItem) {
        val current = localDataSource.foodItems.first().toMutableList()
        val existingIdx = current.indexOfFirst { it.id == item.id }
        if (existingIdx >= 0) {
            current[existingIdx] = item
        } else {
            current.add(0, item)
        }
        localDataSource.saveFoodItems(current)
    }

    override suspend fun deleteFoodItem(id: String) {
        val updated = localDataSource.foodItems.first().filterNot { it.id == id }
        localDataSource.saveFoodItems(updated)
    }

    override suspend fun adjustFoodQuantity(id: String, delta: Double) {
        val updated = localDataSource.foodItems.first().map { item ->
            if (item.id == id) {
                val newQty = (item.quantity + delta).coerceAtLeast(0.0)
                item.copy(quantity = Math.round(newQty * 10.0) / 10.0)
            } else {
                item
            }
        }
        localDataSource.saveFoodItems(updated)
    }

    override suspend fun toggleFoodFavorite(id: String) {
        val updated = localDataSource.foodItems.first().map { item ->
            if (item.id == id) item.copy(isFavorite = !item.isFavorite) else item
        }
        localDataSource.saveFoodItems(updated)
    }

    override suspend fun upsertWaterSupply(supply: WaterSupply) {
        val current = localDataSource.waterSupplies.first().toMutableList()
        val existingIdx = current.indexOfFirst { it.id == supply.id }
        if (existingIdx >= 0) {
            current[existingIdx] = supply
        } else {
            current.add(0, supply)
        }
        localDataSource.saveWaterSupplies(current)
    }

    override suspend fun deleteWaterSupply(id: String) {
        val updated = localDataSource.waterSupplies.first().filterNot { it.id == id }
        localDataSource.saveWaterSupplies(updated)
    }

    override suspend fun markWaterRotated(id: String) {
        val todayIso = LocalDate.now().toString()
        val updated = localDataSource.waterSupplies.first().map { supply ->
            if (supply.id == id) supply.copy(lastRotatedIso = todayIso) else supply
        }
        localDataSource.saveWaterSupplies(updated)
    }

    override suspend fun updateHouseholdProfile(profile: HouseholdProfile) {
        localDataSource.saveHouseholdProfile(profile)
    }

    override suspend fun toggleChecklistItem(id: String) {
        val updated = localDataSource.checklistItems.first().map { item ->
            if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
        }
        localDataSource.saveChecklistItems(updated)
    }

    override suspend fun addCustomChecklistItem(item: ChecklistItem) {
        val current = localDataSource.checklistItems.first().toMutableList()
        current.add(0, item)
        localDataSource.saveChecklistItems(current)
    }

    override suspend fun deleteChecklistItem(id: String) {
        val updated = localDataSource.checklistItems.first().filterNot { it.id == id }
        localDataSource.saveChecklistItems(updated)
    }

    override suspend fun resetChecklist() {
        val defaults = DefaultSeedData.defaultChecklistItems()
        localDataSource.saveChecklistItems(defaults)
    }
}
