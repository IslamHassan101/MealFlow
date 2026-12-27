package com.themeal.data.repository

import com.themeal.core.result.AppError
import com.themeal.core.result.AppResult
import com.themeal.core.result.safeApiCall
import com.themeal.data.local.CountryEntity
import com.themeal.data.local.FavoriteEntity
import com.themeal.data.local.MealDao
import com.themeal.data.mapper.toCategoryMealEntity
import com.themeal.data.mapper.toCountryMealEntity
import com.themeal.data.mapper.toDetail
import com.themeal.data.mapper.toDomain
import com.themeal.data.mapper.toEntity
import com.themeal.data.mapper.toSummary
import com.themeal.data.remote.TheMealApi
import com.themeal.data.remote.dto.MealsResponseDto
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealSummary
import com.themeal.domain.repository.MealRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

/**
 * How each kind of data uses the local database:
 * - Lists (categories, countries, and the meals of each): network first, last saved copy when the request fails.
 * - Recipe details: database first, because a published recipe rarely changes.
 * - Favorites: database only, it is the single source of truth.
 * - Search: network only.
 */
class MealRepositoryImpl(
    private val api: TheMealApi,
    private val dao: MealDao,
    private val nowMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : MealRepository {

    override suspend fun getCategories(): AppResult<List<MealCategory>> = networkFirst(
        fetch = { api.getCategories().categories.map { it.toDomain() } },
        save = { categories ->
            dao.replaceCategories(categories.mapIndexed { index, item -> item.toEntity(position = index) })
        },
        readSaved = { dao.getCategories().map { it.toDomain() } },
    )

    override suspend fun getMealsByCategory(category: String): AppResult<List<MealSummary>> = networkFirst(
        fetch = { api.filterByCategory(category).meals.orEmpty().map { it.toSummary() } },
        save = { meals ->
            dao.replaceCategoryMeals(
                categoryName = category,
                meals = meals.mapIndexed { index, item -> item.toCategoryMealEntity(category, position = index) },
            )
        },
        readSaved = { dao.getCategoryMeals(category).map { it.toSummary() } },
    )

    override suspend fun getCountries(): AppResult<List<String>> = networkFirst(
        fetch = { fetchCountriesWithMeals() },
        save = { countries -> dao.replaceCountries(countries.map { CountryEntity(it) }) },
        readSaved = { dao.getCountries().map { it.name } },
    )

    override suspend fun getMealsByCountry(country: String): AppResult<List<MealSummary>> = networkFirst(
        fetch = { api.filterByCountry(country).meals.orEmpty().map { it.toSummary() } },
        save = { meals ->
            dao.replaceCountryMeals(
                countryName = country,
                meals = meals.mapIndexed { index, item -> item.toCountryMealEntity(country, position = index) },
            )
        },
        readSaved = { dao.getCountryMeals(country).map { it.toSummary() } },
    )

    override suspend fun searchMeals(query: String): AppResult<List<MealSummary>> = safeApiCall {
        api.searchMeals(query.trim()).meals.orEmpty().map { it.toSummary() }
    }

    override suspend fun getMealById(id: String): AppResult<MealDetail> {
        val saved = ignoringStorageErrors { dao.getMeal(id)?.toDetail() }
        return if (saved != null) AppResult.Success(saved) else fetchDetail { api.lookupMeal(id) }
    }

    override suspend fun getRandomMeal(): AppResult<MealDetail> = fetchDetail { api.getRandomMeal() }

    override fun observeFavorites(): Flow<List<MealSummary>> =
        dao.observeFavoriteMeals().map { meals -> meals.map { it.toSummary() } }

    override fun observeIsFavorite(mealId: String): Flow<Boolean> = dao.observeIsFavorite(mealId)

    override suspend fun setFavorite(meal: MealDetail, isFavorite: Boolean): AppResult<Unit> {
        val done = ignoringStorageErrors {
            if (isFavorite) {
                dao.saveFavorite(meal.toEntity(), FavoriteEntity(mealId = meal.id, savedAtMillis = nowMillis()))
            } else {
                dao.deleteFavorite(meal.id)
            }
            true
        }
        return if (done == true) AppResult.Success(Unit) else AppResult.Error(AppError.Storage())
    }

    /**
     * `list.php?a=list` names every country in the world, and most of them have no recipes.
     * Category listings carry the country of each meal, so they only give countries worth showing.
     */
    private suspend fun fetchCountriesWithMeals(): List<String> = coroutineScope {
        api.getCategories().categories
            .map { category -> async { api.filterByCategory(category.strCategory).meals.orEmpty() } }
            .awaitAll()
            .flatten()
            .mapNotNull { meal -> meal.strCountry?.trim()?.takeIf { it.isNotEmpty() } }
            .distinct()
            .sorted()
    }

    private suspend fun fetchDetail(request: suspend () -> MealsResponseDto): AppResult<MealDetail> =
        when (val result = safeApiCall { request().meals?.firstOrNull()?.toDetail() }) {
            is AppResult.Success -> {
                val meal = result.data
                if (meal != null) {
                    ignoringStorageErrors { dao.upsertMeal(meal.toEntity()) }
                    AppResult.Success(meal)
                } else {
                    AppResult.Error(AppError.NotFound())
                }
            }
            is AppResult.Error -> result
        }

    private suspend fun <T> networkFirst(
        fetch: suspend () -> List<T>,
        save: suspend (List<T>) -> Unit,
        readSaved: suspend () -> List<T>,
    ): AppResult<List<T>> = when (val result = safeApiCall { fetch() }) {
        is AppResult.Success -> {
            ignoringStorageErrors { save(result.data) }
            result
        }
        is AppResult.Error -> {
            val saved = ignoringStorageErrors { readSaved() }.orEmpty()
            if (saved.isNotEmpty()) AppResult.Success(saved) else result
        }
    }

    /** A broken cache must not break a screen that already has its data from the network. */
    private suspend fun <T> ignoringStorageErrors(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
