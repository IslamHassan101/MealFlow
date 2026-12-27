package com.themeal.presentation.favorites

import com.themeal.presentation.FakeMealRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun listFollowsTheRepository() = runTest {
        val repository = FakeMealRepository()
        val viewModel = FavoritesViewModel(repository)
        assertTrue(viewModel.uiState.value.isLoading)

        // stateIn(WhileSubscribed) only runs while somebody is collecting
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        runCurrent()
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.meals.isEmpty())

        repository.setFavorite(repository.sampleDetail("1", "Koshari"), isFavorite = true)
        runCurrent()
        assertEquals(listOf("Koshari"), viewModel.uiState.value.meals.map { it.name })
    }
}
