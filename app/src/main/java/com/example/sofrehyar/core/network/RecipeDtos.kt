package com.example.sofrehyar.core.network

import com.google.gson.annotations.SerializedName

data class SuggestionRequestDto(
    @SerializedName("meal_type") val mealType: String,
    @SerializedName("servings") val servings: Int,
    @SerializedName("refresh") val refresh: Boolean = false,
    @SerializedName("exclude_titles") val excludeTitles: List<String> = emptyList()
)

data class RecipeIngredientDto(
    @SerializedName("name") val name: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("unit") val unit: String,
    @SerializedName("in_pantry") val inPantry: Boolean
)

data class NutritionDto(
    @SerializedName("calories") val calories: Int,
    @SerializedName("protein_g") val proteinG: Double,
    @SerializedName("fiber_g") val fiberG: Double,
    @SerializedName("carbs_g") val carbsG: Double,
    @SerializedName("fat_g") val fatG: Double
)

data class RecipeDto(
    @SerializedName("id") val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("title") val title: String,
    @SerializedName("summary") val summary: String,
    @SerializedName("emoji") val emoji: String,
    @SerializedName("cooking_time") val cookingTime: Int,
    @SerializedName("time_minutes") val timeMinutes: Int? = null,
    @SerializedName("difficulty") val difficulty: String,
    @SerializedName("servings") val servings: Int,
    @SerializedName("ingredients") val ingredients: List<RecipeIngredientDto> = emptyList(),
    @SerializedName("uses") val uses: List<String> = emptyList(),
    @SerializedName("missing") val missing: List<String> = emptyList(),
    @SerializedName("steps") val steps: List<String> = emptyList(),
    @SerializedName("nutrition") val nutrition: NutritionDto? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiErrorDto(
    @SerializedName("detail") val detail: String? = null,
    @SerializedName("error_code") val errorCode: String? = null
)
