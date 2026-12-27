package com.themeal.presentation.favorites

import com.themeal.domain.model.MealSummary

data class FavoritesUiState(
    val meals: List<MealSummary> = emptyList(),
    val isLoading: Boolean = true,
)
