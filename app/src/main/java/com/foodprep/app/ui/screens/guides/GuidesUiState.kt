package com.foodprep.app.ui.screens.guides

import com.foodprep.app.domain.model.EmergencyGuide
import com.foodprep.app.domain.model.GuideCategory

data class GuidesUiState(
    val searchQuery: String = "",
    val selectedCategory: GuideCategory? = null,
    val guides: List<EmergencyGuide> = emptyList()
)
