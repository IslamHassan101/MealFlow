package com.themeal.data.repository

import com.themeal.core.network.createAppJson
import com.themeal.core.network.createHttpClient
import com.themeal.core.result.AppError
import com.themeal.core.result.AppResult
import com.themeal.data.remote.TheMealApi
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class MealRepositoryImplTest {

    private var isOnline = true
    private var requestCount = 0
    private var now = 0L
    private val dao = FakeMealDao()

    private val engine = MockEngine { request ->
        requestCount++
        if (!isOnline) throw IOException("offline")
        val id = request.url.parameters["i"].orEmpty()
        val body = when (request.url.encodedPath.substringAfterLast('/')) {
            "categories.php" ->
                """{"categories":[{"idCategory":"2","strCategory":"Beef"},{"idCategory":"1","strCategory":"Chicken"}]}"""
            "filter.php" -> when {
                request.url.parameters["a"] == "Egypt" ->
                    """{"meals":[{"idMeal":"8","strMeal":"Koshari"},{"idMeal":"3","strMeal":"Fatta"}]}"""
                request.url.parameters["c"] == "Beef" ->
                    """{"meals":[{"idMeal":"5","strMeal":"Kofta","strCountry":"Turkey"},{"idMeal":"6","strMeal":"Hawawshi","strCountry":"Egypt"}]}"""
                else ->
                    """{"meals":[{"idMeal":"9","strMeal":"Shawarma","strCountry":"Syria"},{"idMeal":"3","strMeal":"Fatta","strCountry":"Egypt"}]}"""
            }
            else ->
                """{"meals":[{"idMeal":"$id","strMeal":"Meal $id","strInstructions":"Chop\nCook","strTags":"Quick,Easy","strIngredient1":"Rice","strMeasure1":"1 cup"}]}"""
        }
        respond(
            content = body,
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }

    private val repository = MealRepositoryImpl(
        api = TheMealApi(createHttpClient(engine, createAppJson())),
        dao = dao,
        nowMillis = { now },
    )

    private fun <T> AppResult<T>.data(): T = assertIs<AppResult.Success<T>>(this).data

    @Test
    fun listsFallBackToTheSavedCopyInApiOrder() = runTest {
        repository.getCategories()
        repository.getMealsByCategory("Chicken")
        isOnline = false

        assertEquals(listOf("Beef", "Chicken"), repository.getCategories().data().map { it.name })
        assertEquals(listOf("Shawarma", "Fatta"), repository.getMealsByCategory("Chicken").data().map { it.name })
    }

    @Test
    fun countriesComeFromTheMealsOfEveryCategoryAndAreSaved() = runTest {
        val expected = listOf("Egypt", "Syria", "Turkey")

        assertEquals(expected, repository.getCountries().data())
        isOnline = false
        assertEquals(expected, repository.getCountries().data())
    }

    @Test
    fun mealsOfACountryAreSavedForThatCountryOnly() = runTest {
        assertEquals(listOf("Koshari", "Fatta"), repository.getMealsByCountry("Egypt").data().map { it.name })
        isOnline = false

        assertEquals(listOf("Koshari", "Fatta"), repository.getMealsByCountry("Egypt").data().map { it.name })
        assertIs<AppResult.Error>(repository.getMealsByCountry("Syria"))
    }

    @Test
    fun offlineWithNothingSavedReturnsNetworkError() = runTest {
        isOnline = false

        assertIs<AppError.Network>(assertIs<AppResult.Error>(repository.getCategories()).error)
        assertIs<AppError.Network>(assertIs<AppResult.Error>(repository.getMealById("7")).error)
    }

    @Test
    fun openedRecipeIsServedFromTheDatabaseNextTime() = runTest {
        val online = repository.getMealById("7").data()
        isOnline = false

        assertEquals(online, repository.getMealById("7").data())
        assertEquals(1, requestCount)
    }

    @Test
    fun favoritesAreSortedByNewestAndCanBeRemoved() = runTest {
        now = 1L
        val oldest = repository.getMealById("1").data()
        repository.setFavorite(oldest, isFavorite = true).data()
        now = 2L
        repository.setFavorite(repository.getMealById("2").data(), isFavorite = true).data()

        assertEquals(listOf("2", "1"), repository.observeFavorites().first().map { it.id })
        assertTrue(repository.observeIsFavorite("1").first())

        repository.setFavorite(oldest, isFavorite = false).data()

        assertEquals(listOf("2"), repository.observeFavorites().first().map { it.id })
        assertFalse(repository.observeIsFavorite("1").first())
    }

    @Test
    fun storageFailureOnlyBreaksFavorites() = runTest {
        dao.failWrites = true

        assertEquals(2, repository.getCategories().data().size)
        val meal = repository.getMealById("7").data()
        val result = repository.setFavorite(meal, isFavorite = true)
        assertIs<AppError.Storage>(assertIs<AppResult.Error>(result).error)
    }
}
