package com.themeal.data.local

import androidx.room3.ColumnTypeConverter
import kotlinx.serialization.json.Json

/** SQLite has no list type, so lists are stored as JSON text. */
object MealConverters {

    @ColumnTypeConverter
    fun stringsToJson(value: List<String>): String = Json.encodeToString(value)

    @ColumnTypeConverter
    fun jsonToStrings(value: String): List<String> = Json.decodeFromString(value)

    @ColumnTypeConverter
    fun ingredientsToJson(value: List<IngredientEntity>): String = Json.encodeToString(value)

    @ColumnTypeConverter
    fun jsonToIngredients(value: String): List<IngredientEntity> = Json.decodeFromString(value)
}
