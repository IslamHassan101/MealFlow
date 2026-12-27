package com.themeal.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.themeal.core.result.AppResult
import com.themeal.domain.repository.MealRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class HomeViewModel(
    private val repository: MealRepository,
    private val searchDebounceMs: Long = 350L,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoadingCategories = true, isLoadingMeals = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = Channel<HomeUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var mealsJob: Job? = null

    init {
        loadInitialData()
        observeSearchQueries()
    }

    fun onAction(action: HomeUiAction) {
        when (action) {
            is HomeUiAction.CategorySelected -> selectCategory(action.categoryName)
            is HomeUiAction.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = action.query) }
                searchQueryFlow.value = action.query
            }
            HomeUiAction.ClearSearch -> {
                _uiState.update { it.copy(searchQuery = "") }
                searchQueryFlow.value = ""
            }
            HomeUiAction.Refresh -> refresh()
            HomeUiAction.Retry -> retry()
            HomeUiAction.SurpriseMeClicked -> openRandomMeal()
        }
    }

    private fun observeSearchQueries() {
        viewModelScope.launch {
            searchQueryFlow
                .drop(1)
                .debounce(searchDebounceMs)
                .distinctUntilChanged()
                .collect { query ->
                    val trimmed = query.trim()
                    if (trimmed.isNotEmpty()) {
                        searchMeals(trimmed)
                    } else {
                        val category = _uiState.value.selectedCategory
                        if (category != null) {
                            loadMealsForCategory(category)
                        }
                    }
                }
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCategories = true, isLoadingMeals = true, errorMessage = null) }

            when (val result = repository.getCategories()) {
                is AppResult.Success -> {
                    val categories = result.data
                    val defaultCategory = categories.firstOrNull { it.name == "Chicken" }?.name
                        ?: categories.firstOrNull()?.name

                    _uiState.update {
                        it.copy(
                            categories = categories,
                            selectedCategory = defaultCategory,
                            isLoadingCategories = false,
                        )
                    }

                    if (defaultCategory != null) {
                        loadMealsForCategory(defaultCategory)
                    } else {
                        _uiState.update { it.copy(isLoadingMeals = false, meals = emptyList()) }
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingCategories = false,
                            isLoadingMeals = false,
                            errorMessage = result.error.message,
                        )
                    }
                }
            }
        }
    }

    private fun selectCategory(categoryName: String) {
        if (_uiState.value.selectedCategory == categoryName && !_uiState.value.isSearching) return
        _uiState.update { it.copy(selectedCategory = categoryName, searchQuery = "") }
        searchQueryFlow.value = ""
        loadMealsForCategory(categoryName)
    }

    private fun loadMealsForCategory(categoryName: String, isRefresh: Boolean = false) {
        mealsJob?.cancel()
        mealsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMeals = !isRefresh,
                    isRefreshing = isRefresh,
                    errorMessage = null,
                )
            }

            when (val result = repository.getMealsByCategory(categoryName)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            meals = result.data,
                            isLoadingMeals = false,
                            isRefreshing = false,
                            errorMessage = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingMeals = false,
                            isRefreshing = false,
                            errorMessage = result.error.message,
                        )
                    }
                }
            }
        }
    }

    private fun searchMeals(query: String, isRefresh: Boolean = false) {
        mealsJob?.cancel()
        mealsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMeals = !isRefresh,
                    isRefreshing = isRefresh,
                    errorMessage = null,
                )
            }

            when (val result = repository.searchMeals(query)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            meals = result.data,
                            isLoadingMeals = false,
                            isRefreshing = false,
                            errorMessage = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingMeals = false,
                            isRefreshing = false,
                            errorMessage = result.error.message,
                        )
                    }
                }
            }
        }
    }

    private fun refresh() {
        val state = _uiState.value
        when {
            state.categories.isEmpty() -> loadInitialData()
            state.isSearching -> searchMeals(state.searchQuery.trim(), isRefresh = true)
            state.selectedCategory != null -> loadMealsForCategory(state.selectedCategory, isRefresh = true)
        }
    }

    private fun retry() {
        val state = _uiState.value
        when {
            state.categories.isEmpty() -> loadInitialData()
            state.isSearching -> searchMeals(state.searchQuery.trim())
            state.selectedCategory != null -> loadMealsForCategory(state.selectedCategory)
            else -> loadInitialData()
        }
    }

    private fun openRandomMeal() {
        if (_uiState.value.isPickingRandom) return
        viewModelScope.launch {
            _uiState.update { it.copy(isPickingRandom = true) }
            when (val result = repository.getRandomMeal()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isPickingRandom = false) }
                    _events.send(
                        HomeUiEvent.OpenMealDetail(
                            mealId = result.data.id,
                            title = result.data.name,
                        ),
                    )
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isPickingRandom = false) }
                    _events.send(HomeUiEvent.ShowMessage(result.error.message))
                }
            }
        }
    }
}
