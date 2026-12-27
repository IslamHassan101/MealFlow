package com.themeal.presentation.home

import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealSummary

data class HomeUiState(
    val categories: List<MealCategory> = emptyList(),
    val selectedCategory: String? = null,
    val meals: List<MealSummary> = emptyList(),
    val searchQuery: String = "",
    val isLoadingCategories: Boolean = false,
    val isLoadingMeals: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPickingRandom: Boolean = false,
    val errorMessage: String? = null,
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()
}

sealed interface HomeUiAction {
    data class CategorySelected(val categoryName: String) : HomeUiAction
    data class SearchQueryChanged(val query: String) : HomeUiAction
    data object ClearSearch : HomeUiAction
    data object Refresh : HomeUiAction
    data object Retry : HomeUiAction
    data object SurpriseMeClicked : HomeUiAction
}

sealed interface HomeUiEvent {
    data class OpenMealDetail(val mealId: String, val title: String) : HomeUiEvent
    data class ShowMessage(val message: String) : HomeUiEvent
}
