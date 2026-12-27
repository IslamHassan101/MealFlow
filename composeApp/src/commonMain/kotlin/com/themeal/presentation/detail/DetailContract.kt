package com.themeal.presentation.detail

import com.themeal.domain.model.MealDetail

data class DetailUiState(
    val title: String = "",
    val meal: MealDetail? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isFavorite: Boolean = false,
)

sealed interface DetailUiAction {
    data object Retry : DetailUiAction
    data object FavoriteClicked : DetailUiAction
}

sealed interface DetailUiEvent {
    data class ShowMessage(val message: String) : DetailUiEvent
}
