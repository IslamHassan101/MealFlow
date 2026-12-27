package com.themeal.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.themeal.core.result.AppResult
import com.themeal.domain.repository.MealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val mealId: String,
    initialTitle: String,
    private val repository: MealRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DetailUiState(
            title = initialTitle,
            isLoading = true,
        ),
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadMeal()
    }

    fun onAction(action: DetailUiAction) {
        when (action) {
            DetailUiAction.Retry -> loadMeal()
        }
    }

    private fun loadMeal() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.getMealById(mealId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            title = result.data.name,
                            meal = result.data,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.message,
                        )
                    }
                }
            }
        }
    }
}
