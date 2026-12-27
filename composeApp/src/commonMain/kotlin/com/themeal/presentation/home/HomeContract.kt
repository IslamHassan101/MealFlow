package com.themeal.presentation.home

import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealSummary

/** What the grid lists when there is no search. The API filters by one of them at a time. */
sealed interface MealFilter {
    val name: String

    data class Category(override val name: String) : MealFilter
    data class Country(override val name: String) : MealFilter
}

data class HomeUiState(
    val categories: List<MealCategory> = emptyList(),
    val countries: List<String> = emptyList(),
    val selectedFilter: MealFilter? = null,
    val meals: List<MealSummary> = emptyList(),
    val searchQuery: String = "",
    val isLoadingCategories: Boolean = false,
    val isLoadingCountries: Boolean = false,
    val isLoadingMeals: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPickingRandom: Boolean = false,
    val errorMessage: String? = null,
    val countriesErrorMessage: String? = null,
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()
    val selectedCategory: String? get() = (selectedFilter as? MealFilter.Category)?.name
    val selectedCountry: String? get() = (selectedFilter as? MealFilter.Country)?.name
}

sealed interface HomeUiAction {
    data class CategorySelected(val categoryName: String) : HomeUiAction
    data object CountryPickerOpened : HomeUiAction
    data class CountrySelected(val countryName: String) : HomeUiAction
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
