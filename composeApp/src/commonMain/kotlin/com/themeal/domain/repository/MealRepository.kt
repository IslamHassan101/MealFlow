package com.themeal.domain.repository

import com.themeal.core.result.AppResult
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealSummary
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    suspend fun getCategories(): AppResult<List<MealCategory>>
    suspend fun getMealsByCategory(category: String): AppResult<List<MealSummary>>

    /** Names of the countries that have at least one recipe, sorted alphabetically. */
    suspend fun getCountries(): AppResult<List<String>>
    suspend fun getMealsByCountry(country: String): AppResult<List<MealSummary>>

    suspend fun searchMeals(query: String): AppResult<List<MealSummary>>
    suspend fun getMealById(id: String): AppResult<MealDetail>
    suspend fun getRandomMeal(): AppResult<MealDetail>

    /** Saved recipes, most recently saved first. Emits again on every change. */
    fun observeFavorites(): Flow<List<MealSummary>>
    fun observeIsFavorite(mealId: String): Flow<Boolean>
    suspend fun setFavorite(meal: MealDetail, isFavorite: Boolean): AppResult<Unit>
}
