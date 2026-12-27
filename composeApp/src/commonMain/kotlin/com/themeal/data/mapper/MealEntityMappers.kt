package com.themeal.data.mapper

import com.themeal.data.local.CategoryEntity
import com.themeal.data.local.CategoryMealEntity
import com.themeal.data.local.CountryMealEntity
import com.themeal.data.local.IngredientEntity
import com.themeal.data.local.MealEntity
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealIngredient
import com.themeal.domain.model.MealSummary

fun MealCategory.toEntity(position: Int): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    thumbnailUrl = thumbnailUrl,
    description = description,
    position = position,
)

fun CategoryEntity.toDomain(): MealCategory = MealCategory(
    id = id,
    name = name,
    thumbnailUrl = thumbnailUrl,
    description = description,
)

fun MealSummary.toCategoryMealEntity(categoryName: String, position: Int): CategoryMealEntity = CategoryMealEntity(
    categoryName = categoryName,
    mealId = id,
    name = name,
    thumbnailUrl = thumbnailUrl,
    area = area,
    position = position,
)

fun CategoryMealEntity.toSummary(): MealSummary = MealSummary(
    id = mealId,
    name = name,
    thumbnailUrl = thumbnailUrl,
    area = area,
)

fun MealSummary.toCountryMealEntity(countryName: String, position: Int): CountryMealEntity = CountryMealEntity(
    countryName = countryName,
    mealId = id,
    name = name,
    thumbnailUrl = thumbnailUrl,
    area = area,
    position = position,
)

fun CountryMealEntity.toSummary(): MealSummary = MealSummary(
    id = mealId,
    name = name,
    thumbnailUrl = thumbnailUrl,
    area = area,
)

fun MealDetail.toEntity(): MealEntity = MealEntity(
    id = id,
    name = name,
    category = category,
    area = area,
    instructions = instructions,
    steps = steps,
    thumbnailUrl = thumbnailUrl,
    tags = tags,
    youtubeUrl = youtubeUrl,
    sourceUrl = sourceUrl,
    ingredients = ingredients.map { IngredientEntity(name = it.name, measure = it.measure) },
)

fun MealEntity.toDetail(): MealDetail = MealDetail(
    id = id,
    name = name,
    category = category,
    area = area,
    instructions = instructions,
    steps = steps,
    thumbnailUrl = thumbnailUrl,
    tags = tags,
    youtubeUrl = youtubeUrl,
    sourceUrl = sourceUrl,
    ingredients = ingredients.map { MealIngredient(name = it.name, measure = it.measure) },
)

fun MealEntity.toSummary(): MealSummary = MealSummary(
    id = id,
    name = name,
    thumbnailUrl = thumbnailUrl,
    area = area,
)
