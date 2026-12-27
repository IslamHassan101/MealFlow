package com.themeal.presentation.home

import com.themeal.core.result.AppError
import com.themeal.core.result.AppResult
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealIngredient
import com.themeal.domain.model.MealSummary
import com.themeal.domain.repository.MealRepository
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

private class FakeMealRepository(
    var shouldFailCategories: Boolean = false,
) : MealRepository {

    override suspend fun getCategories(): AppResult<List<MealCategory>> {
        if (shouldFailCategories) {
            return AppResult.Error(AppError.Network("No internet connection."))
        }
        return AppResult.Success(
            listOf(
                MealCategory("1", "Beef", "", ""),
                MealCategory("2", "Chicken", "", ""),
                MealCategory("3", "Seafood", "", ""),
            ),
        )
    }

    override suspend fun getMealsByCategory(category: String): AppResult<List<MealSummary>> {
        val items = when (category) {
            "Chicken" -> listOf(MealSummary("10", "Chicken Curry", "", "Indian"))
            "Seafood" -> listOf(MealSummary("20", "Grilled Salmon", "", "Norwegian"))
            else -> emptyList()
        }
        return AppResult.Success(items)
    }

    override suspend fun searchMeals(query: String): AppResult<List<MealSummary>> =
        AppResult.Success(listOf(MealSummary("30", "$query Arrabiata", "", "Italian")))

    override suspend fun getMealById(id: String): AppResult<MealDetail> =
        AppResult.Success(sampleDetail(id, "Sample Meal"))

    override suspend fun getRandomMeal(): AppResult<MealDetail> =
        AppResult.Success(sampleDetail("999", "Random Taco"))

    private fun sampleDetail(id: String, name: String) = MealDetail(
        id = id,
        name = name,
        category = "Dinner",
        area = "Mexican",
        instructions = "Cook well.",
        steps = listOf("Cook well."),
        thumbnailUrl = "",
        tags = emptyList(),
        youtubeUrl = null,
        sourceUrl = null,
        ingredients = listOf(MealIngredient("Tortilla", "2")),
    )
}
