package com.themeal.data.mapper

import com.themeal.data.remote.dto.CategoryDto
import com.themeal.data.remote.dto.MealDto
import com.themeal.domain.model.MealCategory
import com.themeal.domain.model.MealDetail
import com.themeal.domain.model.MealIngredient
import com.themeal.domain.model.MealSummary

fun CategoryDto.toDomain(): MealCategory = MealCategory(
    id = idCategory,
    name = strCategory.trim(),
    thumbnailUrl = strCategoryThumb,
    description = strCategoryDescription.trim(),
)

fun MealDto.toSummary(): MealSummary = MealSummary(
    id = idMeal,
    name = strMeal.trim(),
    thumbnailUrl = strMealThumb,
    area = strArea?.trim()?.takeIf { it.isNotEmpty() }
        ?: strCountry?.trim()?.takeIf { it.isNotEmpty() },
)

fun MealDto.toDetail(): MealDetail {
    val cleanInstructions = strInstructions.orEmpty().trim()
    val parsedSteps = parseInstructionSteps(cleanInstructions)

    return MealDetail(
        id = idMeal,
        name = strMeal.trim(),
        category = strCategory?.trim()?.takeIf { it.isNotEmpty() },
        area = strArea?.trim()?.takeIf { it.isNotEmpty() }
            ?: strCountry?.trim()?.takeIf { it.isNotEmpty() },
        instructions = cleanInstructions,
        steps = parsedSteps,
        thumbnailUrl = strMealThumb,
        tags = strTags
            .orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        youtubeUrl = strYoutube?.trim()?.takeIf { it.startsWith("http") },
        sourceUrl = strSource?.trim()?.takeIf { it.startsWith("http") },
        ingredients = extractIngredients(),
    )
}

internal fun MealDto.extractIngredients(): List<MealIngredient> {
    val rawPairs = listOf(
        strIngredient1 to strMeasure1,
        strIngredient2 to strMeasure2,
        strIngredient3 to strMeasure3,
        strIngredient4 to strMeasure4,
        strIngredient5 to strMeasure5,
        strIngredient6 to strMeasure6,
        strIngredient7 to strMeasure7,
        strIngredient8 to strMeasure8,
        strIngredient9 to strMeasure9,
        strIngredient10 to strMeasure10,
        strIngredient11 to strMeasure11,
        strIngredient12 to strMeasure12,
        strIngredient13 to strMeasure13,
        strIngredient14 to strMeasure14,
        strIngredient15 to strMeasure15,
        strIngredient16 to strMeasure16,
        strIngredient17 to strMeasure17,
        strIngredient18 to strMeasure18,
        strIngredient19 to strMeasure19,
        strIngredient20 to strMeasure20,
    )

    return rawPairs.mapNotNull { (ingredient, measure) ->
        val cleanName = ingredient?.trim().orEmpty()
        if (cleanName.isEmpty()) {
            null
        } else {
            MealIngredient(
                name = cleanName,
                measure = measure?.trim().orEmpty(),
            )
        }
    }
}

internal fun parseInstructionSteps(instructions: String): List<String> =
    instructions
        .split(Regex("""\r?\n+"""))
        .map { it.trim() }
        .filter { line ->
            line.isNotEmpty() && !line.matches(Regex("""^(?i)step\s+\d+[:.]?$"""))
        }
