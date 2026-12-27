package com.themeal.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    // Categories

    @Query("SELECT * FROM categories ORDER BY position")
    suspend fun getCategories(): List<CategoryEntity>

    @Upsert
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories")
    suspend fun deleteCategories()

    @Transaction
    suspend fun replaceCategories(categories: List<CategoryEntity>) {
        deleteCategories()
        upsertCategories(categories)
    }

    // Meals listed under a category

    @Query("SELECT * FROM category_meals WHERE categoryName = :categoryName ORDER BY position")
    suspend fun getCategoryMeals(categoryName: String): List<CategoryMealEntity>

    @Upsert
    suspend fun upsertCategoryMeals(meals: List<CategoryMealEntity>)

    @Query("DELETE FROM category_meals WHERE categoryName = :categoryName")
    suspend fun deleteCategoryMeals(categoryName: String)

    @Transaction
    suspend fun replaceCategoryMeals(categoryName: String, meals: List<CategoryMealEntity>) {
        deleteCategoryMeals(categoryName)
        upsertCategoryMeals(meals)
    }

    // Countries

    @Query("SELECT * FROM countries ORDER BY name")
    suspend fun getCountries(): List<CountryEntity>

    @Upsert
    suspend fun upsertCountries(countries: List<CountryEntity>)

    @Query("DELETE FROM countries")
    suspend fun deleteCountries()

    @Transaction
    suspend fun replaceCountries(countries: List<CountryEntity>) {
        deleteCountries()
        upsertCountries(countries)
    }

    // Meals listed under a country

    @Query("SELECT * FROM country_meals WHERE countryName = :countryName ORDER BY position")
    suspend fun getCountryMeals(countryName: String): List<CountryMealEntity>

    @Upsert
    suspend fun upsertCountryMeals(meals: List<CountryMealEntity>)

    @Query("DELETE FROM country_meals WHERE countryName = :countryName")
    suspend fun deleteCountryMeals(countryName: String)

    @Transaction
    suspend fun replaceCountryMeals(countryName: String, meals: List<CountryMealEntity>) {
        deleteCountryMeals(countryName)
        upsertCountryMeals(meals)
    }

    // Full recipes

    @Query("SELECT * FROM meals WHERE id = :id")
    suspend fun getMeal(id: String): MealEntity?

    @Upsert
    suspend fun upsertMeal(meal: MealEntity)

    // Favorites

    @Query(
        """
        SELECT meals.* FROM meals
        INNER JOIN favorites ON favorites.mealId = meals.id
        ORDER BY favorites.savedAtMillis DESC
        """,
    )
    fun observeFavoriteMeals(): Flow<List<MealEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE mealId = :mealId)")
    fun observeIsFavorite(mealId: String): Flow<Boolean>

    @Upsert
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE mealId = :mealId")
    suspend fun deleteFavorite(mealId: String)

    /** Saves the recipe with the flag, so every favorite is guaranteed to open offline. */
    @Transaction
    suspend fun saveFavorite(meal: MealEntity, favorite: FavoriteEntity) {
        upsertMeal(meal)
        upsertFavorite(favorite)
    }
}
