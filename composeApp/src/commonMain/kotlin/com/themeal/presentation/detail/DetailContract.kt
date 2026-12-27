package com.themeal.presentation.detail

import com.themeal.domain.model.MealDetail

data class DetailUiState(
    val title: String = "",
    val meal: MealDetail? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

sealed interface DetailUiAction {
    data object Retry : DetailUiAction
}
