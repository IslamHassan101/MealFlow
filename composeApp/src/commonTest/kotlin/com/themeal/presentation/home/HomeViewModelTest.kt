package com.themeal.presentation.home

import com.themeal.presentation.FakeMealRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initLoadsCategoriesAndDefaultChickenMeals() = runTest {
        val repository = FakeMealRepository()
        val viewModel = HomeViewModel(repository = repository, searchDebounceMs = 0L)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoadingCategories)
        assertFalse(state.isLoadingMeals)
        assertEquals("Chicken", state.selectedCategory)
        assertEquals(listOf("Chicken Curry"), state.meals.map { it.name })
        assertNull(state.errorMessage)
    }

    @Test
    fun selectingCategoryUpdatesMeals() = runTest {
        val repository = FakeMealRepository()
        val viewModel = HomeViewModel(repository = repository, searchDebounceMs = 0L)
        advanceUntilIdle()

        viewModel.onAction(HomeUiAction.CategorySelected("Seafood"))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Seafood", state.selectedCategory)
        assertEquals(listOf("Grilled Salmon"), state.meals.map { it.name })
    }

    @Test
    fun searchingAndClearingRestoresSelectedCategory() = runTest {
        val repository = FakeMealRepository()
        val viewModel = HomeViewModel(repository = repository, searchDebounceMs = 0L)
        advanceUntilIdle()

        viewModel.onAction(HomeUiAction.SearchQueryChanged("Pasta"))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSearching)
        assertEquals(listOf("Pasta Arrabiata"), viewModel.uiState.value.meals.map { it.name })

        viewModel.onAction(HomeUiAction.ClearSearch)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSearching)
        assertEquals(listOf("Chicken Curry"), viewModel.uiState.value.meals.map { it.name })
    }

    @Test
    fun countryReplacesTheCategoryAndSurvivesASearch() = runTest {
        val viewModel = HomeViewModel(repository = FakeMealRepository(), searchDebounceMs = 0L)
        advanceUntilIdle()

        viewModel.onAction(HomeUiAction.CountrySelected("Egypt"))
        advanceUntilIdle()

        assertEquals("Egypt", viewModel.uiState.value.selectedCountry)
        assertNull(viewModel.uiState.value.selectedCategory)
        assertEquals(listOf("Egypt Special"), viewModel.uiState.value.meals.map { it.name })

        viewModel.onAction(HomeUiAction.SearchQueryChanged("Pasta"))
        advanceUntilIdle()
        viewModel.onAction(HomeUiAction.ClearSearch)
        advanceUntilIdle()

        assertEquals(listOf("Egypt Special"), viewModel.uiState.value.meals.map { it.name })

        viewModel.onAction(HomeUiAction.CategorySelected("Seafood"))
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.selectedCountry)
        assertEquals(listOf("Grilled Salmon"), viewModel.uiState.value.meals.map { it.name })
    }

    @Test
    fun countriesLoadWhenThePickerOpensAndCanBeRetried() = runTest {
        val repository = FakeMealRepository(shouldFailCountries = true)
        val viewModel = HomeViewModel(repository = repository, searchDebounceMs = 0L)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.countries.isEmpty())

        viewModel.onAction(HomeUiAction.CountryPickerOpened)
        advanceUntilIdle()
        assertEquals("No internet connection.", viewModel.uiState.value.countriesErrorMessage)

        repository.shouldFailCountries = false
        viewModel.onAction(HomeUiAction.CountryPickerOpened)
        advanceUntilIdle()

        assertEquals(listOf("Egypt", "Italy"), viewModel.uiState.value.countries)
        assertNull(viewModel.uiState.value.countriesErrorMessage)
    }

    @Test
    fun failedCountryDoesNotKeepTheMealsOfThePreviousFilter() = runTest {
        val repository = FakeMealRepository(shouldFailCountryMeals = true)
        val viewModel = HomeViewModel(repository = repository, searchDebounceMs = 0L)
        advanceUntilIdle()

        viewModel.onAction(HomeUiAction.CountrySelected("Egypt"))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.meals.isEmpty())
        assertEquals("No internet connection.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun surpriseMeEmitsNavigationEvent() = runTest {
        val repository = FakeMealRepository()
        val viewModel = HomeViewModel(repository = repository, searchDebounceMs = 0L)
        advanceUntilIdle()

        viewModel.onAction(HomeUiAction.SurpriseMeClicked)
        advanceUntilIdle()

        val event = viewModel.events.first()
        assertEquals(HomeUiEvent.OpenMealDetail(mealId = "999", title = "Random Taco"), event)
    }

    @Test
    fun networkFailureSetsErrorAndRetryRecovers() = runTest {
        val repository = FakeMealRepository(shouldFailCategories = true)
        val viewModel = HomeViewModel(repository = repository, searchDebounceMs = 0L)
        advanceUntilIdle()

        assertEquals("No internet connection.", viewModel.uiState.value.errorMessage)

        repository.shouldFailCategories = false
        viewModel.onAction(HomeUiAction.Retry)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals("Chicken", viewModel.uiState.value.selectedCategory)
    }
}
