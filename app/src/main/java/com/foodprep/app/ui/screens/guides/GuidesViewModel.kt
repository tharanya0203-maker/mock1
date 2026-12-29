package com.foodprep.app.ui.screens.guides

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.app.domain.model.GuideCategory
import com.foodprep.app.domain.repository.FoodPrepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class GuidesViewModel(
    repository: FoodPrepRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<GuideCategory?>(null)

    val uiState: StateFlow<GuidesUiState> = combine(
        searchQuery,
        selectedCategory,
        repository.emergencyGuides
    ) { query, category, guides ->
        val filtered = guides
            .filter { category == null || it.category == category }
            .filter {
                query.isBlank() ||
                    it.title.contains(query, ignoreCase = true) ||
                    it.summary.contains(query, ignoreCase = true) ||
                    it.keySteps.any { step -> step.contains(query, ignoreCase = true) }
            }
        GuidesUiState(
            searchQuery = query,
            selectedCategory = category,
            guides = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GuidesUiState()
    )

    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: GuideCategory?) {
        selectedCategory.value = category
    }

    companion object {
        fun factory(repository: FoodPrepRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GuidesViewModel(repository) as T
                }
            }
    }
}
