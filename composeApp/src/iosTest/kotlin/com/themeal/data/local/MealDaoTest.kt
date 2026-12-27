package com.themeal.data.local

import androidx.room3.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Runs the real generated SQL. It lives in iosTest because the bundled SQLite driver of the
 * Android artifact only ships device binaries, so it cannot be loaded by testAndroidHostTest.
 */
class MealDaoTest {

    private val database = buildAppDatabase(Room.inMemoryDatabaseBuilder<AppDatabase>())
    private val dao = database.mealDao()

    @AfterTest
    fun tearDown() {
        database.close()
    }

    private fun meal(id: String) = MealEntity(
        id = id,
        name = "Meal $id",
        category = "Beef",
        area = null,
        instructions = "Chop\nCook",
        steps = listOf("Chop", "Cook"),
        thumbnailUrl = "",
        tags = listOf("Quick, \"easy\""),
        youtubeUrl = null,
        sourceUrl = null,
        ingredients = listOf(IngredientEntity("Rice", "1 cup")),
    )

    @Test
    fun mealSurvivesARoundTripWithItsLists() = runTest {
        dao.upsertMeal(meal("1"))

        assertEquals(meal("1"), dao.getMeal("1"))
    }

    @Test
    fun replacingACategoryOnlyTouchesThatCategory() = runTest {
        fun row(category: String, id: String, position: Int) =
            CategoryMealEntity(category, id, "Meal $id", "", null, position)

        dao.replaceCategoryMeals("Beef", listOf(row("Beef", "1", 0)))
        dao.replaceCategoryMeals("Lamb", listOf(row("Lamb", "5", 0)))
        dao.replaceCategoryMeals("Beef", listOf(row("Beef", "3", 0), row("Beef", "2", 1)))

        assertEquals(listOf("3", "2"), dao.getCategoryMeals("Beef").map { it.mealId })
        assertEquals(listOf("5"), dao.getCategoryMeals("Lamb").map { it.mealId })
    }

    @Test
    fun replacingACountryOnlyTouchesThatCountry() = runTest {
        fun row(country: String, id: String, position: Int) =
            CountryMealEntity(country, id, "Meal $id", "", null, position)

        dao.replaceCountryMeals("Egypt", listOf(row("Egypt", "1", 0)))
        dao.replaceCountryMeals("Italy", listOf(row("Italy", "5", 0)))
        dao.replaceCountryMeals("Egypt", listOf(row("Egypt", "3", 0), row("Egypt", "2", 1)))

        assertEquals(listOf("3", "2"), dao.getCountryMeals("Egypt").map { it.mealId })
        assertEquals(listOf("5"), dao.getCountryMeals("Italy").map { it.mealId })
    }

    @Test
    fun countriesAreReplacedAndSortedByName() = runTest {
        dao.replaceCountries(listOf(CountryEntity("Syria")))
        dao.replaceCountries(listOf(CountryEntity("Italy"), CountryEntity("Egypt")))

        assertEquals(listOf("Egypt", "Italy"), dao.getCountries().map { it.name })
    }

    @Test
    fun favoritesAreNewestFirstAndSurviveARecipeUpdate() = runTest {
        dao.saveFavorite(meal("1"), FavoriteEntity("1", savedAtMillis = 1))
        dao.saveFavorite(meal("2"), FavoriteEntity("2", savedAtMillis = 2))
        dao.upsertMeal(meal("1").copy(name = "Updated"))

        assertEquals(listOf("Meal 2", "Updated"), dao.observeFavoriteMeals().first().map { it.name })
        assertTrue(dao.observeIsFavorite("1").first())

        dao.deleteFavorite("1")
        assertFalse(dao.observeIsFavorite("1").first())
    }
}
