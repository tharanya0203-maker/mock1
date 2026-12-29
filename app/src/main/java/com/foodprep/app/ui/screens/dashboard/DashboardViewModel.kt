package com.foodprep.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.app.domain.model.EmergencyGuide
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.repository.FoodPrepRepository
import com.foodprep.app.domain.usecase.CalculateReadinessUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: FoodPrepRepository,
    calculateReadiness: CalculateReadinessUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    private val baseDataFlow = combine(
        repository.householdProfile,
        repository.foodItems,
        repository.waterSupplies,
        repository.checklistItems,
        repository.emergencyGuides
    ) { profile, foods, waters, checklist, guides ->
        DashboardBundle(
            profile = profile,
            foods = foods,
            waters = waters,
            checklist = checklist,
            guides = guides
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        baseDataFlow,
        searchQuery
    ) { bundle, query ->
        val summary = calculateReadiness(
            bundle.profile,
            bundle.foods,
            bundle.waters,
            bundle.checklist
        )
        val trimmed = query.trim()

        // Featured foods highlight highest-value shelf-stable calories first
        val featuredFoods = bundle.foods
            .sortedByDescending { it.totalCalories }
            .take(6)

        val favoriteFoods = bundle.foods.filter { it.isFavorite }

        val categoryCounts = FoodCategory.entries.associateWith { category ->
            bundle.foods.count { it.category == category }
        }

        val rotationQueue = bundle.foods
            .sortedBy { it.daysUntilExpiry() }
            .take(3)

        val matchingFoods = if (trimmed.isEmpty()) emptyList() else {
            bundle.foods.filter {
                it.name.contains(trimmed, ignoreCase = true) ||
                    it.category.label.contains(trimmed, ignoreCase = true) ||
                    it.location.label.contains(trimmed, ignoreCase = true) ||
                    it.notes.contains(trimmed, ignoreCase = true)
            }
        }

        val matchingCategories = if (trimmed.isEmpty()) emptyList() else {
            FoodCategory.entries.filter {
                it.label.contains(trimmed, ignoreCase = true)
            }
        }

        val matchingGuides = if (trimmed.isEmpty()) emptyList() else {
            bundle.guides.filter {
                it.title.contains(trimmed, ignoreCase = true) ||
                    it.summary.contains(trimmed, ignoreCase = true) ||
                    it.category.label.contains(trimmed, ignoreCase = true) ||
                    it.keySteps.any { step -> step.contains(trimmed, ignoreCase = true) }
            }
        }

        DashboardUiState(
            profile = bundle.profile,
            summary = summary,
            searchQuery = query,
            featuredFoods = featuredFoods,
            favoriteFoods = favoriteFoods,
            categoryCounts = categoryCounts,
            rotationQueue = rotationQueue,
            guidePreviews = bundle.guides.take(3),
            searchMatchingFoods = matchingFoods,
            searchMatchingCategories = matchingCategories,
            searchMatchingGuides = matchingGuides,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { repository.toggleFoodFavorite(id) }
    }

    fun adjustFoodQuantity(id: String, delta: Double) {
        viewModelScope.launch { repository.adjustFoodQuantity(id, delta) }
    }

    private data class DashboardBundle(
        val profile: com.foodprep.app.domain.model.HouseholdProfile,
        val foods: List<FoodItem>,
        val waters: List<com.foodprep.app.domain.model.WaterSupply>,
        val checklist: List<com.foodprep.app.domain.model.ChecklistItem>,
        val guides: List<EmergencyGuide>
    )

    companion object {
        fun factory(
            repository: FoodPrepRepository,
            calculateReadiness: CalculateReadinessUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(repository, calculateReadiness) as T
            }
        }
    }
}
