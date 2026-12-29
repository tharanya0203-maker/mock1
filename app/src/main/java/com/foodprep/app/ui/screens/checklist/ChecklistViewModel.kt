package com.foodprep.app.ui.screens.checklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.app.domain.model.ChecklistCategory
import com.foodprep.app.domain.model.ChecklistItem
import com.foodprep.app.domain.repository.FoodPrepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ChecklistViewModel(
    private val repository: FoodPrepRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<ChecklistCategory?>(null)

    val uiState: StateFlow<ChecklistUiState> = combine(
        selectedCategory,
        repository.checklistItems
    ) { category, allItems ->
        val visible = allItems.filter { category == null || it.category == category }
        ChecklistUiState(
            selectedCategory = category,
            items = visible,
            completedCount = allItems.count { it.isCompleted },
            totalCount = allItems.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChecklistUiState()
    )

    fun selectCategory(category: ChecklistCategory?) {
        selectedCategory.value = category
    }

    fun toggleItem(id: String) {
        viewModelScope.launch { repository.toggleChecklistItem(id) }
    }

    fun addCustomItem(title: String, detail: String, category: ChecklistCategory) {
        viewModelScope.launch {
            repository.addCustomChecklistItem(
                ChecklistItem(
                    id = UUID.randomUUID().toString(),
                    title = title.trim(),
                    detail = detail.trim(),
                    category = category,
                    isCompleted = false,
                    isCustom = true
                )
            )
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch { repository.deleteChecklistItem(id) }
    }

    fun resetDefaults() {
        viewModelScope.launch { repository.resetChecklist() }
    }

    companion object {
        fun factory(repository: FoodPrepRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ChecklistViewModel(repository) as T
                }
            }
    }
}
