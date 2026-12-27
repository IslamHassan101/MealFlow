package com.themeal.data.mapper

import com.themeal.data.remote.dto.CategoryDto
import com.themeal.data.remote.dto.MealDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MealMappersTest {

    @Test
    fun categoryDtoMapsAndTrimsFields() {
        val dto = CategoryDto(
            idCategory = "2",
            strCategory = "  Chicken  ",
            strCategoryThumb = "https://example.com/chicken.png",
            strCategoryDescription = "  Tasty poultry  ",
        )

        val result = dto.toDomain()

        assertEquals("2", result.id)
        assertEquals("Chicken", result.name)
        assertEquals("https://example.com/chicken.png", result.thumbnailUrl)
        assertEquals("Tasty poultry", result.description)
    }

    @Test
    fun mealSummaryFallsBackToCountryWhenAreaIsNull() {
        val dto = MealDto(
            idMeal = "53483",
            strMeal = "Acaraje",
            strMealThumb = "https://example.com/acaraje.jpg",
            strArea = null,
            strCountry = "Brazil",
        )

        val summary = dto.toSummary()

        assertEquals("Brazil", summary.area)
    }

    @Test
    fun mealDetailExtractsOnlyNonBlankIngredientsAndValidSteps() {
        val dto = MealDto(
            idMeal = "52772",
            strMeal = "Teriyaki Chicken",
            strCategory = "Chicken",
            strArea = "Japanese",
            strTags = "Meat, Quick , ,Dinner",
            strYoutube = "https://www.youtube.com/watch?v=abc",
            strSource = "   ",
            strInstructions = "STEP 1\r\nMix the sauce.\r\n\r\nstep 2:\nBake for 30 mins.\n",
            strIngredient1 = "Chicken Breast",
            strMeasure1 = "2 pieces",
            strIngredient2 = "   ",
            strMeasure2 = "1 cup",
            strIngredient3 = "Soy Sauce",
            strMeasure3 = "3 tbsp",
            strIngredient4 = null,
            strMeasure4 = null,
        )

        val detail = dto.toDetail()

        assertEquals(2, detail.ingredients.size)
        assertEquals("Chicken Breast", detail.ingredients[0].name)
        assertEquals("2 pieces", detail.ingredients[0].measure)
        assertEquals("Soy Sauce", detail.ingredients[1].name)

        assertEquals(listOf("Mix the sauce.", "Bake for 30 mins."), detail.steps)
        assertEquals(listOf("Meat", "Quick", "Dinner"), detail.tags)
        assertEquals("https://www.youtube.com/watch?v=abc", detail.youtubeUrl)
        assertNull(detail.sourceUrl)
    }
}
