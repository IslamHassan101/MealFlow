package com.themeal.domain.model

/**
 * Pure domain models with zero network or framework annotations.
 */
data class MealCategory(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val description: String,
)

data class MealSummary(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val area: String?,
)

data class MealIngredient(
    val name: String,
    val measure: String,
)

data class MealDetail(
    val id: String,
    val name: String,
    val category: String?,
    val area: String?,
    val instructions: String,
    val steps: List<String>,
    val thumbnailUrl: String,
    val tags: List<String>,
    val youtubeUrl: String?,
    val sourceUrl: String?,
    val ingredients: List<MealIngredient>,
)
