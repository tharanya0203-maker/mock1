package com.foodprep.app.ui.screens.checklist

import com.foodprep.app.domain.model.ChecklistCategory
import com.foodprep.app.domain.model.ChecklistItem

data class ChecklistUiState(
    val selectedCategory: ChecklistCategory? = null,
    val items: List<ChecklistItem> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0
) {
    val progressPercent: Int
        get() = if (totalCount == 0) 0 else ((completedCount * 100f) / totalCount).toInt()
}
