package com.foodprep.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.foodprep.app.domain.model.ChecklistItem
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.WaterSupply
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.foodPrepDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "foodprep_store"
)

class FoodPrepLocalDataSource(
    private val context: Context,
    private val gson: Gson = Gson()
) {
    private object Keys {
        val FOOD_ITEMS = stringPreferencesKey("food_items_json")
        val WATER_SUPPLIES = stringPreferencesKey("water_supplies_json")
        val HOUSEHOLD_PROFILE = stringPreferencesKey("household_profile_json")
        val CHECKLIST_ITEMS = stringPreferencesKey("checklist_items_json")
    }

    val foodItems: Flow<List<FoodItem>> = context.foodPrepDataStore.data.map { prefs ->
        val raw = prefs[Keys.FOOD_ITEMS]
        if (raw.isNullOrBlank()) {
            DefaultSeedData.defaultFoodItems()
        } else {
            runCatching {
                val type = object : TypeToken<List<FoodItem>>() {}.type
                gson.fromJson<List<FoodItem>>(raw, type) ?: DefaultSeedData.defaultFoodItems()
            }.getOrDefault(DefaultSeedData.defaultFoodItems())
        }
    }

    val waterSupplies: Flow<List<WaterSupply>> = context.foodPrepDataStore.data.map { prefs ->
        val raw = prefs[Keys.WATER_SUPPLIES]
        if (raw.isNullOrBlank()) {
            DefaultSeedData.defaultWaterSupplies()
        } else {
            runCatching {
                val type = object : TypeToken<List<WaterSupply>>() {}.type
                gson.fromJson<List<WaterSupply>>(raw, type) ?: DefaultSeedData.defaultWaterSupplies()
            }.getOrDefault(DefaultSeedData.defaultWaterSupplies())
        }
    }

    val householdProfile: Flow<HouseholdProfile> = context.foodPrepDataStore.data.map { prefs ->
        val raw = prefs[Keys.HOUSEHOLD_PROFILE]
        if (raw.isNullOrBlank()) {
            DefaultSeedData.defaultProfile()
        } else {
            runCatching {
                gson.fromJson(raw, HouseholdProfile::class.java) ?: DefaultSeedData.defaultProfile()
            }.getOrDefault(DefaultSeedData.defaultProfile())
        }
    }

    val checklistItems: Flow<List<ChecklistItem>> = context.foodPrepDataStore.data.map { prefs ->
        val raw = prefs[Keys.CHECKLIST_ITEMS]
        if (raw.isNullOrBlank()) {
            DefaultSeedData.defaultChecklistItems()
        } else {
            runCatching {
                val type = object : TypeToken<List<ChecklistItem>>() {}.type
                gson.fromJson<List<ChecklistItem>>(raw, type) ?: DefaultSeedData.defaultChecklistItems()
            }.getOrDefault(DefaultSeedData.defaultChecklistItems())
        }
    }

    suspend fun saveFoodItems(items: List<FoodItem>) {
        context.foodPrepDataStore.edit { prefs ->
            prefs[Keys.FOOD_ITEMS] = gson.toJson(items)
        }
    }

    suspend fun saveWaterSupplies(supplies: List<WaterSupply>) {
        context.foodPrepDataStore.edit { prefs ->
            prefs[Keys.WATER_SUPPLIES] = gson.toJson(supplies)
        }
    }

    suspend fun saveHouseholdProfile(profile: HouseholdProfile) {
        context.foodPrepDataStore.edit { prefs ->
            prefs[Keys.HOUSEHOLD_PROFILE] = gson.toJson(profile)
        }
    }

    suspend fun saveChecklistItems(items: List<ChecklistItem>) {
        context.foodPrepDataStore.edit { prefs ->
            prefs[Keys.CHECKLIST_ITEMS] = gson.toJson(items)
        }
    }
}
