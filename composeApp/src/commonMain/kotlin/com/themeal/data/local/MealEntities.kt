package com.themeal.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val thumbnailUrl: String,
    val description: String,
    /** Keeps the order returned by the API. */
    val position: Int,
)

/**
 * One row of a category listing. The same meal could be listed under more than one category,
 * so the key is the pair.
 */
@Entity(tableName = "category_meals", primaryKeys = ["categoryName", "mealId"])
data class CategoryMealEntity(
    val categoryName: String,
    val mealId: String,
    val name: String,
    val thumbnailUrl: String,
    val area: String?,
    val position: Int,
)

@Entity(tableName = "countries")
data class CountryEntity(
    @PrimaryKey val name: String,
)

/** One row of a country listing. */
@Entity(tableName = "country_meals", primaryKeys = ["countryName", "mealId"])
data class CountryMealEntity(
    val countryName: String,
    val mealId: String,
    val name: String,
    val thumbnailUrl: String,
    val area: String?,
    val position: Int,
)

/** Full recipe, saved the first time it is opened so it can be read again offline. */
@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String?,
    val area: String?,
    val instructions: String,
    val steps: List<String>,
    val thumbnailUrl: String,
    val tags: List<String>,
    val youtubeUrl: String?,
    val sourceUrl: String?,
    val ingredients: List<IngredientEntity>,
)

/** Stored as JSON inside [MealEntity]: ingredients are always read together with their meal. */
@Serializable
data class IngredientEntity(
    val name: String,
    val measure: String,
)

/**
 * Kept apart from [MealEntity] on purpose: re-saving a recipe from the network
 * can never wipe the user's favorite flag.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val mealId: String,
    val savedAtMillis: Long,
)
