package com.foodprep.app.ui.screens.calculator

import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.SupplyPlan

data class CalculatorUiState(
    val profile: HouseholdProfile = HouseholdProfile(),
    val plan: SupplyPlan? = null,
    val lastAddedMessage: String? = null
)
