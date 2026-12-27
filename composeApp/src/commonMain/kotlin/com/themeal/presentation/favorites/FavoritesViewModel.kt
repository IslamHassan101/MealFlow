package com.themeal.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.themeal.domain.repository.MealRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FavoritesViewModel(
    repository: MealRepository,
) : ViewModel() {

    /** The database is the source of truth, so the list updates by itself after every change. */
    val uiState: StateFlow<FavoritesUiState> = repository.observeFavorites()
        .map { meals -> FavoritesUiState(meals = meals, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = FavoritesUiState(),
        )
}
