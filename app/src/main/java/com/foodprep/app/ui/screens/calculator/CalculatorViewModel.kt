package com.foodprep.app.ui.screens.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.StorageLocation
import com.foodprep.app.domain.model.SupplyRecommendation
import com.foodprep.app.domain.repository.FoodPrepRepository
import com.foodprep.app.domain.usecase.CalculateSupplyPlanUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class CalculatorViewModel(
    private val repository: FoodPrepRepository,
    private val calculateSupplyPlan: CalculateSupplyPlanUseCase
) : ViewModel() {

    private val feedbackMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CalculatorUiState> = combine(
        repository.householdProfile,
        feedbackMessage
    ) { profile, feedback ->
        CalculatorUiState(
            profile = profile,
            plan = calculateSupplyPlan(profile),
            lastAddedMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalculatorUiState(plan = calculateSupplyPlan(HouseholdProfile()))
    )

    fun updateProfile(transform: (HouseholdProfile) -> HouseholdProfile) {
        viewModelScope.launch {
            val updated = transform(uiState.value.profile)
            repository.updateHouseholdProfile(updated)
        }
    }

    fun addRecommendationToPantry(rec: SupplyRecommendation) {
        viewModelScope.launch {
            val item = FoodItem(
                id = UUID.randomUUID().toString(),
                name = rec.name,
                category = rec.category,
                quantity = rec.quantity,
                unit = rec.unit,
                caloriesPerUnit = rec.caloriesPerUnit,
                expiryDateIso = LocalDate.now().plusMonths(12).toString(),
                location = StorageLocation.COOL_PANTRY,
                notes = rec.storageTip
            )
            repository.upsertFoodItem(item)
            feedbackMessage.value = "Added ${rec.name} to Pantry"
        }
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }

    companion object {
        fun factory(
            repository: FoodPrepRepository,
            calculateSupplyPlan: CalculateSupplyPlanUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalculatorViewModel(repository, calculateSupplyPlan) as T
            }
        }
    }
}
