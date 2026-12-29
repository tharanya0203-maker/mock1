package com.foodprep.app.ui.screens.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.WaterSupply
import com.foodprep.app.domain.repository.FoodPrepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PantryViewModel(
    private val repository: FoodPrepRepository
) : ViewModel() {

    private val activeTab = MutableStateFlow(PantryTab.FOOD)
    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<FoodCategory?>(null)

    val uiState: StateFlow<PantryUiState> = combine(
        activeTab,
        searchQuery,
        selectedCategory,
        repository.foodItems,
        repository.waterSupplies
    ) { tab, query, category, foods, waters ->
        val filtered = foods
            .filter { category == null || it.category == category }
            .filter {
                query.isBlank() ||
                    it.name.contains(query, ignoreCase = true) ||
                    it.location.label.contains(query, ignoreCase = true) ||
                    it.notes.contains(query, ignoreCase = true)
            }
            .sortedBy { it.daysUntilExpiry() }

        PantryUiState(
            activeTab = tab,
            searchQuery = query,
            selectedCategory = category,
            allFoodItems = foods,
            filteredFoodItems = filtered,
            waterSupplies = waters.sortedByDescending { it.needsRotation() },
            totalCalories = foods.sumOf { it.totalCalories },
            totalWaterLiters = waters.sumOf { it.liters }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PantryUiState()
    )

    fun selectTab(tab: PantryTab) {
        activeTab.value = tab
    }

    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: FoodCategory?) {
        selectedCategory.value = category
    }

    fun openFoodCategory(category: FoodCategory?) {
        activeTab.value = PantryTab.FOOD
        selectedCategory.value = category
    }

    fun openWaterTab() {
        activeTab.value = PantryTab.WATER
    }

    fun upsertFoodItem(item: FoodItem) {
        viewModelScope.launch { repository.upsertFoodItem(item) }
    }

    fun adjustFoodQuantity(id: String, delta: Double) {
        viewModelScope.launch { repository.adjustFoodQuantity(id, delta) }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { repository.toggleFoodFavorite(id) }
    }

    fun deleteFoodItem(id: String) {
        viewModelScope.launch { repository.deleteFoodItem(id) }
    }

    fun upsertWaterSupply(supply: WaterSupply) {
        viewModelScope.launch { repository.upsertWaterSupply(supply) }
    }

    fun markWaterRotated(id: String) {
        viewModelScope.launch { repository.markWaterRotated(id) }
    }

    fun deleteWaterSupply(id: String) {
        viewModelScope.launch { repository.deleteWaterSupply(id) }
    }

    companion object {
        fun factory(repository: FoodPrepRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PantryViewModel(repository) as T
                }
            }
    }
}
