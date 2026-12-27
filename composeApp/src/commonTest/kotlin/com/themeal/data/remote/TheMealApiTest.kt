package com.themeal.data.remote

import com.themeal.core.network.createAppJson
import com.themeal.core.network.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TheMealApiTest {

    @Test
    fun getCategoriesParsesResponse() = runTest {
        val mockEngine = MockEngine { request ->
            assertEquals("categories.php", request.url.encodedPath.trimStart('/').substringAfterLast('/'))
            respond(
                content = """
                    {
                      "categories": [
                        {
                          "idCategory": "1",
                          "strCategory": "Beef",
                          "strCategoryThumb": "https://www.themealdb.com/images/category/beef.png",
                          "strCategoryDescription": "Beef dishes"
                        }
                      ]
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val api = TheMealApi(createHttpClient(mockEngine, createAppJson()))
        val response = api.getCategories()

        assertEquals(1, response.categories.size)
        assertEquals("Beef", response.categories.first().strCategory)
    }

    @Test
    fun searchMealsHandlesNullMealsList() = runTest {
        val mockEngine = MockEngine { request ->
            assertEquals("zzzz", request.url.parameters["s"])
            respond(
                content = """{"meals": null}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val api = TheMealApi(createHttpClient(mockEngine, createAppJson()))
        val response = api.searchMeals("zzzz")

        assertNull(response.meals)
    }
}
