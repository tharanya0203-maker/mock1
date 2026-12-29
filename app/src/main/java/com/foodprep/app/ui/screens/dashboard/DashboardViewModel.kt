package com.foodprep.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.app.domain.repository.FoodPrepRepository
import com.foodprep.app.domain.usecase.CalculateReadinessUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(
    repository: FoodPrepRepository,
    calculateReadiness: CalculateReadinessUseCase
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.householdProfile,
        repository.foodItems,
        repository.waterSupplies,
        repository.checklistItems
    ) { profile, foods, waters, checklist ->
        val summary = calculateReadiness(profile, foods, waters, checklist)
        val rotationQueue = foods
            .sortedBy { it.daysUntilExpiry() }
            .take(4)

        DashboardUiState(
            profile = profile,
            summary = summary,
            rotationQueue = rotationQueue,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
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
