package com.themeal.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe Navigation Compose routes powered by Kotlinx Serialization.
 */
@Serializable
data object HomeRoute

@Serializable
data object FavoritesRoute

@Serializable
data class MealDetailRoute(
    val mealId: String,
    val initialTitle: String = "",
)
