package com.themeal.presentation

import com.themeal.core.result.AppError
import com.themeal.core.result.AppResult
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealIngredient
import com.themeal.domain.model.MealSummary
import com.themeal.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeMealRepository(
    var shouldFailCategories: Boolean = false,
    var shouldFailCountries: Boolean = false,
    var shouldFailCountryMeals: Boolean = false,
    var shouldFailDetail: Boolean = false,
    var shouldFailFavorite: Boolean = false,
) : MealRepository {

    val favorites = MutableStateFlow<List<MealDetail>>(emptyList())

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

    override suspend fun getCountries(): AppResult<List<String>> =
        if (shouldFailCountries) {
            AppResult.Error(AppError.Network("No internet connection."))
        } else {
            AppResult.Success(listOf("Egypt", "Italy"))
        }

    override suspend fun getMealsByCountry(country: String): AppResult<List<MealSummary>> =
        if (shouldFailCountryMeals) {
            AppResult.Error(AppError.Network("No internet connection."))
        } else {
            AppResult.Success(listOf(MealSummary("40", "$country Special", "", country)))
        }

    override suspend fun searchMeals(query: String): AppResult<List<MealSummary>> =
        AppResult.Success(listOf(MealSummary("30", "$query Arrabiata", "", "Italian")))

    override suspend fun getMealById(id: String): AppResult<MealDetail> =
        if (shouldFailDetail) {
            AppResult.Error(AppError.Network("No internet connection."))
        } else {
            AppResult.Success(sampleDetail(id, "Sample Meal"))
        }

    override suspend fun getRandomMeal(): AppResult<MealDetail> =
        AppResult.Success(sampleDetail("999", "Random Taco"))

    override fun observeFavorites(): Flow<List<MealSummary>> = favorites.map { meals ->
        meals.map { MealSummary(it.id, it.name, it.thumbnailUrl, it.area) }
    }

    override fun observeIsFavorite(mealId: String): Flow<Boolean> =
        favorites.map { meals -> meals.any { it.id == mealId } }

    override suspend fun setFavorite(meal: MealDetail, isFavorite: Boolean): AppResult<Unit> {
        if (shouldFailFavorite) return AppResult.Error(AppError.Storage("Could not save."))
        favorites.update { meals ->
            val others = meals.filterNot { it.id == meal.id }
            if (isFavorite) listOf(meal) + others else others
        }
        return AppResult.Success(Unit)
    }

    fun sampleDetail(id: String, name: String) = MealDetail(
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
