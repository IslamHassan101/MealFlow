package com.themeal.presentation.detail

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
class DetailViewModelTest {

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(repository: FakeMealRepository) = DetailViewModel(
        mealId = "10",
        initialTitle = "Chicken Curry",
        repository = repository,
    )

    @Test
    fun showsInitialTitleWhileLoadingThenTheMeal() = runTest {
        val viewModel = createViewModel(FakeMealRepository())

        assertTrue(viewModel.uiState.value.isLoading)
        assertEquals("Chicken Curry", viewModel.uiState.value.title)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("10", state.meal?.id)
        assertEquals("Sample Meal", state.title)
        assertNull(state.errorMessage)
    }

    @Test
    fun failureShowsErrorAndRetryRecovers() = runTest {
        val repository = FakeMealRepository(shouldFailDetail = true)
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.meal)
        assertEquals("No internet connection.", viewModel.uiState.value.errorMessage)

        repository.shouldFailDetail = false
        viewModel.onAction(DetailUiAction.Retry)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals("10", viewModel.uiState.value.meal?.id)
    }

    @Test
    fun favoriteClickSavesThenRemoves() = runTest {
        val repository = FakeMealRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isFavorite)

        viewModel.onAction(DetailUiAction.FavoriteClicked)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isFavorite)
        assertEquals(listOf("10"), repository.favorites.value.map { it.id })

        viewModel.onAction(DetailUiAction.FavoriteClicked)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isFavorite)
        assertTrue(repository.favorites.value.isEmpty())
    }

    @Test
    fun favoriteFailureKeepsStateAndShowsMessage() = runTest {
        val viewModel = createViewModel(FakeMealRepository(shouldFailFavorite = true))
        advanceUntilIdle()

        viewModel.onAction(DetailUiAction.FavoriteClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isFavorite)
        assertEquals(DetailUiEvent.ShowMessage("Could not save."), viewModel.events.first())
    }
}
