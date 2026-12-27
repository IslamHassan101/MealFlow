package com.themeal.data.repository

import com.themeal.data.local.CategoryEntity
import com.themeal.data.local.CategoryMealEntity
import com.themeal.data.local.FavoriteEntity
import com.themeal.data.local.MealDao
import com.themeal.data.local.MealEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory stand-in, so repository tests run on any target without SQLite. */
class FakeMealDao(
    var failWrites: Boolean = false,
) : MealDao {
    private var categories = emptyList<CategoryEntity>()
    private var categoryMeals = emptyList<CategoryMealEntity>()
    private val meals = MutableStateFlow<Map<String, MealEntity>>(emptyMap())
    private val favorites = MutableStateFlow<Map<String, FavoriteEntity>>(emptyMap())

    override suspend fun getCategories() = categories.sortedBy { it.position }

    override suspend fun upsertCategories(categories: List<CategoryEntity>) = write {
        this.categories += categories
    }

    override suspend fun deleteCategories() = write { categories = emptyList() }

    override suspend fun getCategoryMeals(categoryName: String) =
        categoryMeals.filter { it.categoryName == categoryName }.sortedBy { it.position }

    override suspend fun upsertCategoryMeals(meals: List<CategoryMealEntity>) = write { categoryMeals += meals }

    override suspend fun deleteCategoryMeals(categoryName: String) = write {
        categoryMeals = categoryMeals.filterNot { it.categoryName == categoryName }
    }

    override suspend fun getMeal(id: String) = meals.value[id]

    override suspend fun upsertMeal(meal: MealEntity) = write { meals.update { it + (meal.id to meal) } }

    override fun observeFavoriteMeals(): Flow<List<MealEntity>> = combine(meals, favorites) { meals, favorites ->
        favorites.values.sortedByDescending { it.savedAtMillis }.mapNotNull { meals[it.mealId] }
    }

    override fun observeIsFavorite(mealId: String): Flow<Boolean> = favorites.map { mealId in it }

    override suspend fun upsertFavorite(favorite: FavoriteEntity) = write {
        favorites.update { it + (favorite.mealId to favorite) }
    }

    override suspend fun deleteFavorite(mealId: String) = write { favorites.update { it - mealId } }

    private fun write(block: () -> Unit) {
        if (failWrites) throw IllegalStateException("disk full")
        block()
    }
}
