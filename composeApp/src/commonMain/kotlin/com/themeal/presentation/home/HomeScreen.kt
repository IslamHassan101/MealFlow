package com.themeal.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.themeal.core.util.platformName
import com.themeal.domain.model.MealCategory
import com.themeal.presentation.components.EmptyState
import com.themeal.presentation.components.ErrorState
import com.themeal.presentation.components.LoadingMealGrid
import com.themeal.presentation.components.MealCard
import org.jetbrains.compose.resources.painterResource
import themeal.composeapp.generated.resources.Res
import themeal.composeapp.generated.resources.ic_close
import themeal.composeapp.generated.resources.ic_favorite
import themeal.composeapp.generated.resources.ic_public
import themeal.composeapp.generated.resources.ic_search
import themeal.composeapp.generated.resources.ic_shuffle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onMealClick: (mealId: String, title: String) -> Unit,
    onFavoritesClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    var isCountryPickerOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeUiEvent.OpenMealDetail -> onMealClick(event.mealId, event.title)
                is HomeUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    if (isCountryPickerOpen) {
        // Also runs when the sheet is restored after the app was killed in the background.
        LaunchedEffect(Unit) { viewModel.onAction(HomeUiAction.CountryPickerOpened) }
        CountryPickerSheet(
            countries = uiState.countries,
            selectedCountry = uiState.selectedCountry,
            errorMessage = uiState.countriesErrorMessage,
            onCountryClick = { country ->
                isCountryPickerOpen = false
                viewModel.onAction(HomeUiAction.CountrySelected(country))
            },
            onRetry = { viewModel.onAction(HomeUiAction.CountryPickerOpened) },
            onDismiss = { isCountryPickerOpen = false },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            HomeHeader(
                isPickingRandom = uiState.isPickingRandom,
                onFavoritesClick = onFavoritesClick,
                onSurpriseMe = { viewModel.onAction(HomeUiAction.SurpriseMeClicked) },
            )

            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.onAction(HomeUiAction.SearchQueryChanged(it)) },
                onClear = {
                    focusManager.clearFocus()
                    viewModel.onAction(HomeUiAction.ClearSearch)
                },
                onSearchDone = { focusManager.clearFocus() },
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(visible = uiState.categories.isNotEmpty() && !uiState.isSearching) {
                FilterChipsRow(
                    categories = uiState.categories,
                    selectedCategory = uiState.selectedCategory,
                    selectedCountry = uiState.selectedCountry,
                    onCountryClick = {
                        focusManager.clearFocus()
                        isCountryPickerOpen = true
                    },
                    onCategoryClick = { category ->
                        focusManager.clearFocus()
                        viewModel.onAction(HomeUiAction.CategorySelected(category))
                    },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.onAction(HomeUiAction.Refresh) },
                modifier = Modifier.weight(1f),
            ) {
                when {
                    uiState.isLoadingMeals -> LoadingMealGrid()

                    uiState.errorMessage != null && uiState.meals.isEmpty() -> ErrorState(
                        message = uiState.errorMessage.orEmpty(),
                        onRetry = { viewModel.onAction(HomeUiAction.Retry) },
                    )

                    uiState.meals.isEmpty() -> EmptyState(
                        title = "No recipes found",
                        subtitle = if (uiState.isSearching) {
                            "Try another dish name like Pasta, Curry, or Cake."
                        } else {
                            "Pull down to refresh or pick another category or country."
                        },
                    )

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 24.dp,
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item(span = { GridItemSpan(2) }) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (uiState.isSearching) {
                                            "Results for \"${uiState.searchQuery.trim()}\""
                                        } else {
                                            uiState.selectedFilter?.name.orEmpty()
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = "${uiState.meals.size} recipes",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            items(
                                items = uiState.meals,
                                key = { it.id },
                            ) { meal ->
                                MealCard(
                                    meal = meal,
                                    onClick = { onMealClick(meal.id, meal.name) },
                                )
                            }

                            item(span = { GridItemSpan(2) }) {
                                Text(
                                    text = "Powered by TheMealDB • KMP ($platformName)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    isPickingRandom: Boolean,
    onFavoritesClick: () -> Unit,
    onSurpriseMe: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "TheMeal",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Simple recipes from around the world",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        IconButton(onClick = onFavoritesClick) {
            Icon(
                painter = painterResource(Res.drawable.ic_favorite),
                contentDescription = "Favorites",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        FilledTonalButton(
            onClick = onSurpriseMe,
            enabled = !isPickingRandom,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        ) {
            if (isPickingRandom) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.ic_shuffle),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Surprise", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSearchDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Search recipes (e.g. Teriyaki, Pasta)...",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = "Clear search",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(50),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchDone() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}

@Composable
private fun FilterChipsRow(
    categories: List<MealCategory>,
    selectedCategory: String?,
    selectedCountry: String?,
    onCountryClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "country") {
            CountryChip(selectedCountry = selectedCountry, onClick = onCountryClick)
        }
        items(
            items = categories,
            key = { it.id },
        ) { category ->
            val isSelected = category.name == selectedCategory
            FilterChip(isSelected = isSelected, onClick = { onCategoryClick(category.name) }) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AsyncImage(
                        model = category.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CountryChip(
    selectedCountry: String?,
    onClick: () -> Unit,
) {
    val isSelected = selectedCountry != null
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    FilterChip(isSelected = isSelected, onClick = onClick) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 6.dp).height(28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_public),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = selectedCountry ?: "Country",
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun FilterChip(
    isSelected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(
                width = 1.dp,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = RoundedCornerShape(50),
            )
            .clickable(onClick = onClick),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        shape = RoundedCornerShape(50),
        content = content,
    )
}
