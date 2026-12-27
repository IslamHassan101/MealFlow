package com.themeal.domain.repository

import com.themeal.core.result.AppResult
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealSummary

interface MealRepository {
    suspend fun getCategories(): AppResult<List<MealCategory>>
    suspend fun getMealsByCategory(category: String): AppResult<List<MealSummary>>
    suspend fun searchMeals(query: String): AppResult<List<MealSummary>>
    suspend fun getMealById(id: String): AppResult<MealDetail>
    suspend fun getRandomMeal(): AppResult<MealDetail>
}
