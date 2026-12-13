package com.example.sofrehyar.ui.recipe

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sofrehyar.core.network.ApiErrorDto
import com.example.sofrehyar.core.network.RecipeApiService
import com.example.sofrehyar.core.network.RecipeDto
import com.example.sofrehyar.core.network.SuggestionRequestDto
import com.example.sofrehyar.core.util.toFa
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

class RecipeViewModel(
    private val apiService: RecipeApiService
) : ViewModel() {

    private val _suggestionState = MutableStateFlow<SuggestionUiState>(SuggestionUiState.Loading)
    val suggestionState: StateFlow<SuggestionUiState> = _suggestionState.asStateFlow()

    private var suggestionJob: Job? = null
    private val gson = Gson()
    private val shownTitlesBySession = mutableMapOf<String, MutableList<String>>()

    fun fetchSuggestions(mealType: MealType, servings: Int, isRefresh: Boolean = false) {
        suggestionJob?.cancel()
        suggestionJob = viewModelScope.launch {
            val safeServings = servings.coerceAtLeast(1)
            val sessionKey = "${mealType.apiValue}:$safeServings"
            val history = shownTitlesBySession.getOrPut(sessionKey) { mutableListOf() }

            if (!isRefresh) {
                history.clear()
            } else {
                val currentRecipes = (_suggestionState.value as? SuggestionUiState.Success)?.recipes.orEmpty()
                for (recipe in currentRecipes) {
                    val title = recipe.title.trim()
                    if (title.isNotEmpty() && title !in history) {
                        history.add(title)
                    }
                }
                while (history.size > 24) {
                    history.removeAt(0)
                }
            }

            val excludeList = if (isRefresh) history.toList() else emptyList()

            _suggestionState.value = SuggestionUiState.Loading
            try {
                val response = apiService.getSuggestions(
                    SuggestionRequestDto(
                        mealType = mealType.apiValue,
                        servings = safeServings,
                        refresh = isRefresh,
                        excludeTitles = excludeList
                    )
                )

                if (response.isSuccessful && response.body() != null) {
                    val recipes = response.body()!!.map { it.toSuggestedRecipe() }
                    for (recipe in recipes) {
                        val title = recipe.title.trim()
                        if (title.isNotEmpty() && title !in history) {
                            history.add(title)
                        }
                    }
                    while (history.size > 24) {
                        history.removeAt(0)
                    }
                    _suggestionState.value = SuggestionUiState.Success(recipes)
                } else {
                    val errorDto = parseApiError(response.errorBody()?.string())
                    val message = mapSuggestionHttpError(response.code(), errorDto)
                    _suggestionState.value = SuggestionUiState.Error(message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException) {
                _suggestionState.value = SuggestionUiState.Error(
                    "عدم برقراری ارتباط با سرور. اتصال اینترنت خود را بررسی کنید و دوباره تلاش کنید."
                )
            } catch (e: Exception) {
                Log.e("RECIPE_API", "Error fetching suggestions", e)
                _suggestionState.value = SuggestionUiState.Error(
                    "خطایی در دریافت پیشنهاد غذا رخ داد. لطفاً دوباره امتحان کنید."
                )
            }
        }
    }

    fun cancelSuggestions() {
        suggestionJob?.cancel()
        suggestionJob = null
    }

    suspend fun fetchRecipeById(recipeId: Long): SuggestedRecipe? {
        return try {
            val response = apiService.getRecipeById(recipeId)
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.toSuggestedRecipe()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("RECIPE_API", "Error fetching recipe id=$recipeId", e)
            null
        }
    }

    private fun parseApiError(rawBody: String?): ApiErrorDto? {
        if (rawBody.isNullOrBlank()) return null
        return try {
            gson.fromJson(rawBody, ApiErrorDto::class.java)
        } catch (_: Exception) {
            null
        }
    }

    internal companion object {
        fun mapSuggestionHttpError(code: Int, errorDto: ApiErrorDto?): String {
            val detail = errorDto?.detail?.takeIf { it.isNotBlank() }
            return when (errorDto?.errorCode) {
                "EMPTY_PANTRY" -> detail ?: "انبار شما خالی است یا مواد موجود منقضی شده‌اند."
                "RATE_LIMIT_EXCEEDED" -> detail ?: "سقف مجاز درخواست‌های پیشنهاد غذا به پایان رسیده است. لطفاً کمی صبر کنید."
                "LLM_TIMEOUT" -> detail ?: "پاسخ سرویس هوش مصنوعی بیش از حد مجاز طول کشید. دوباره تلاش کنید."
                "LLM_PROVIDER_ERROR", "INVALID_LLM_RESPONSE" -> detail ?: "خطا در ارتباط با سرویس پیشنهاد غذا. دوباره امتحان کنید."
                else -> when (code) {
                    400 -> detail ?: "امکان پیشنهاد غذا با وضعیت فعلی انبار وجود ندارد."
                    401 -> "نشست کاربری شما منقضی شده است. لطفاً دوباره وارد شوید."
                    422 -> detail ?: "اطلاعات ارسالی نامعتبر است."
                    429 -> detail ?: "تعداد درخواست‌ها بیش از حد مجاز است. لطفاً کمی صبر کنید."
                    502, 504 -> detail ?: "سرویس هوشمند موقتاً در دسترس نیست. دوباره تلاش کنید."
                    else -> detail ?: "خطا در دریافت پیشنهادها (کد $code)"
                }
            }
        }

        fun localizeDifficulty(raw: String): String = when (raw.trim().lowercase(Locale.ROOT)) {
            "easy" -> "آسان"
            "medium" -> "متوسط"
            "hard" -> "سخت"
            else -> raw
        }

        fun localizeUnit(raw: String): String = when (raw.trim().lowercase(Locale.ROOT)) {
            "piece", "pieces", "pcs" -> "عدد"
            "g", "gram", "grams" -> "گرم"
            "kg", "kilogram", "kilograms" -> "کیلوگرم"
            "ml", "milliliter", "milliliters" -> "میلی‌لیتر"
            "l", "liter", "liters" -> "لیتر"
            "tbsp", "tablespoon", "tablespoons" -> "قاشق غذاخوری"
            "tsp", "teaspoon", "teaspoons" -> "قاشق چای‌خوری"
            "cup", "cups" -> "پیمانه"
            "pack", "packet", "package" -> "بسته"
            "pinch" -> "کمی"
            "slice", "slices" -> "برش"
            "clove", "cloves" -> "حبه"
            else -> raw
        }

        fun formatIngredientAmount(amount: Double, unit: String): String {
            val localizedUnit = localizeUnit(unit)
            return if (amount <= 0.0) {
                localizedUnit
            } else {
                "${amount.toFa()} $localizedUnit".trim()
            }
        }

        fun RecipeDto.toSuggestedRecipe(): SuggestedRecipe {
            val minutes = (timeMinutes ?: cookingTime).coerceAtLeast(1)
            return SuggestedRecipe(
                id = id.toString(),
                serverId = id,
                title = title,
                description = summary,
                preparationMinutes = minutes,
                difficulty = localizeDifficulty(difficulty),
                emoji = emoji.ifBlank { "🍽️" },
                servings = servings,
                ingredients = ingredients.map { ing ->
                    RecipeIngredientUi(
                        name = ing.name,
                        amount = formatIngredientAmount(ing.amount, ing.unit),
                        inPantry = ing.inPantry
                    )
                },
                uses = uses,
                missingIngredients = missing,
                steps = steps,
                nutrition = nutrition?.let { n ->
                    RecipeNutritionUi(
                        calories = n.calories,
                        proteinG = n.proteinG,
                        fatG = n.fatG,
                        carbsG = n.carbsG,
                        fiberG = n.fiberG
                    )
                }
            )
        }
    }
}
