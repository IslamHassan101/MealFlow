package com.themeal.data.remote

import com.themeal.data.remote.dto.CategoriesResponseDto
import com.themeal.data.remote.dto.MealsResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class TheMealApi(
    private val client: HttpClient,
) {
    suspend fun getCategories(): CategoriesResponseDto =
        client.get("categories.php").body()

    suspend fun filterByCategory(category: String): MealsResponseDto =
        client.get("filter.php") {
            parameter("c", category)
        }.body()

    /** `a` accepts the country ("Egypt"). The cuisine name ("Egyptian") returns nothing for many of them. */
    suspend fun filterByCountry(country: String): MealsResponseDto =
        client.get("filter.php") {
            parameter("a", country)
        }.body()

    suspend fun searchMeals(query: String): MealsResponseDto =
        client.get("search.php") {
            parameter("s", query)
        }.body()

    suspend fun lookupMeal(id: String): MealsResponseDto =
        client.get("lookup.php") {
            parameter("i", id)
        }.body()

    suspend fun getRandomMeal(): MealsResponseDto =
        client.get("random.php").body()
}
