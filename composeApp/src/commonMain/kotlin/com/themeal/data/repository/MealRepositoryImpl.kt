package com.themeal.data.repository

import com.themeal.core.result.AppError
import com.themeal.core.result.AppResult
import com.themeal.core.result.safeApiCall
import com.themeal.data.mapper.toDetail
import com.themeal.data.mapper.toDomain
import com.themeal.data.mapper.toSummary
import com.themeal.data.remote.TheMealApi
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealSummary
import com.themeal.domain.repository.MealRepository

class MealRepositoryImpl(
    private val api: TheMealApi,
) : MealRepository {

    override suspend fun getCategories(): AppResult<List<MealCategory>> = safeApiCall {
        api.getCategories().categories.map { it.toDomain() }
    }

    override suspend fun getMealsByCategory(category: String): AppResult<List<MealSummary>> =
        safeApiCall {
            api.filterByCategory(category).meals.orEmpty().map { it.toSummary() }
        }

    override suspend fun searchMeals(query: String): AppResult<List<MealSummary>> = safeApiCall {
        api.searchMeals(query.trim()).meals.orEmpty().map { it.toSummary() }
    }

    override suspend fun getMealById(id: String): AppResult<MealDetail> {
        return when (val result = safeApiCall { api.lookupMeal(id).meals?.firstOrNull()?.toDetail() }) {
            is AppResult.Success -> {
                val meal = result.data
                if (meal != null) AppResult.Success(meal) else AppResult.Error(AppError.NotFound())
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun getRandomMeal(): AppResult<MealDetail> {
        return when (val result = safeApiCall { api.getRandomMeal().meals?.firstOrNull()?.toDetail() }) {
            is AppResult.Success -> {
                val meal = result.data
                if (meal != null) AppResult.Success(meal) else AppResult.Error(AppError.NotFound())
            }
            is AppResult.Error -> result
        }
    }
}
