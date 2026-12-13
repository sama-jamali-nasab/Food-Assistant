package com.example.sofrehyar

import com.example.sofrehyar.core.network.ApiErrorDto
import com.example.sofrehyar.core.network.AuthInterceptor
import com.example.sofrehyar.core.network.ForgotPasswordRequest
import com.example.sofrehyar.core.network.ForgotPasswordResponse
import com.example.sofrehyar.core.network.RecipeDto
import com.example.sofrehyar.core.network.SuggestionRequestDto
import com.example.sofrehyar.ui.recipe.RecipeViewModel
import com.example.sofrehyar.ui.recipe.RecipeViewModel.Companion.toSuggestedRecipe
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeContractTest {

    private val gson = Gson()

    @Test
    fun testSuggestionRequestDtoSerialization() {
        val request = SuggestionRequestDto(mealType = "lunch", servings = 2)
        val json = gson.toJson(request)
        assertTrue(json.contains("\"meal_type\":\"lunch\""))
        assertTrue(json.contains("\"servings\":2"))
    }

    @Test
    fun testRecipeDtoDeserializationAndUiMapping() {
        val serverJson = """
            [
              {
                "id": 12,
                "user_id": 1,
                "title": "املت گوجه‌فرنگی قهوه‌خانه‌ای",
                "summary": "یک املت اصیل و لذیذ ایرانی با گوجه‌فرنگی پخته و تخم‌مرغ تازه.",
                "emoji": "🍳",
                "cooking_time": 15,
                "time_minutes": 15,
                "difficulty": "easy",
                "servings": 2,
                "ingredients": [
                  {
                    "name": "تخم‌مرغ",
                    "amount": 4.0,
                    "unit": "piece",
                    "in_pantry": true
                  },
                  {
                    "name": "روغن مایع",
                    "amount": 20.0,
                    "unit": "ml",
                    "in_pantry": false
                  }
                ],
                "uses": ["تخم‌مرغ"],
                "missing": ["روغن مایع"],
                "steps": [
                  "گوجه‌ها را خرد کرده و تفت دهید.",
                  "تخم‌مرغ‌ها را اضافه کنید."
                ],
                "nutrition": {
                  "calories": 210,
                  "protein_g": 13.0,
                  "fiber_g": 2.0,
                  "carbs_g": 6.0,
                  "fat_g": 15.0
                },
                "created_at": "2026-11-19T14:30:00"
              }
            ]
        """.trimIndent()

        val recipes = gson.fromJson(serverJson, Array<RecipeDto>::class.java)
        assertEquals(1, recipes.size)

        val dto = recipes[0]
        assertEquals(12L, dto.id)
        assertEquals(15, dto.cookingTime)
        assertEquals("easy", dto.difficulty)
        assertEquals(2, dto.ingredients.size)
        assertNotNull(dto.nutrition)
        assertEquals(210, dto.nutrition?.calories)

        val ui = dto.toSuggestedRecipe()
        assertEquals("12", ui.id)
        assertEquals(12L, ui.serverId)
        assertEquals("آسان", ui.difficulty)
        assertEquals(15, ui.preparationMinutes)
        assertEquals(2, ui.ingredients.size)
        assertEquals("۴ عدد", ui.ingredients[0].amount)
        assertTrue(ui.ingredients[0].inPantry)
        assertEquals("۲۰ میلی‌لیتر", ui.ingredients[1].amount)
        assertFalse(ui.ingredients[1].inPantry)
        assertEquals(listOf("روغن مایع"), ui.missingIngredients)
        assertEquals(2, ui.steps.size)
        assertEquals(210, ui.nutrition?.calories)
    }

    @Test
    fun testApiErrorDtoAndErrorMapping() {
        val errorJson = """
            {
              "detail": "انبار شما خالی است. لطفاً ابتدا موادی به انبار خود اضافه کنید.",
              "error_code": "EMPTY_PANTRY"
            }
        """.trimIndent()

        val errorDto = gson.fromJson(errorJson, ApiErrorDto::class.java)
        assertEquals("EMPTY_PANTRY", errorDto.errorCode)
        assertEquals(
            "انبار شما خالی است. لطفاً ابتدا موادی به انبار خود اضافه کنید.",
            RecipeViewModel.mapSuggestionHttpError(400, errorDto)
        )

        assertTrue(
            RecipeViewModel.mapSuggestionHttpError(401, null).contains("منقضی")
        )
        assertTrue(
            RecipeViewModel.mapSuggestionHttpError(
                429,
                ApiErrorDto(errorCode = "RATE_LIMIT_EXCEEDED")
            ).contains("سقف")
        )
        assertTrue(
            RecipeViewModel.mapSuggestionHttpError(
                504,
                ApiErrorDto(errorCode = "LLM_TIMEOUT")
            ).contains("طول کشید")
        )
    }

    @Test
    fun testPublicAuthPathDetectionFor401Safety() {
        assertTrue(AuthInterceptor.isPublicAuthPath("/auth/login"))
        assertTrue(AuthInterceptor.isPublicAuthPath("/auth/register"))
        assertTrue(AuthInterceptor.isPublicAuthPath("/auth/forgot-password"))
        assertTrue(AuthInterceptor.isPublicAuthPath("/auth/reset-password"))

        assertFalse(AuthInterceptor.isPublicAuthPath("/auth/me"))
        assertFalse(AuthInterceptor.isPublicAuthPath("/pantry"))
        assertFalse(AuthInterceptor.isPublicAuthPath("/suggestions"))
        assertFalse(AuthInterceptor.isPublicAuthPath("/recipes/12"))
    }

    @Test
    fun testForgotPasswordContractSerialization() {
        val reqJson = gson.toJson(ForgotPasswordRequest(email = "ali@example.com"))
        assertTrue(reqJson.contains("\"email\":\"ali@example.com\""))

        val respJson = """
            {
              "message": "If this email is registered, password reset instructions have been sent.",
              "reset_token": null
            }
        """.trimIndent()
        val resp = gson.fromJson(respJson, ForgotPasswordResponse::class.java)
        assertTrue(resp.message.isNotBlank())
        assertEquals(null, resp.resetToken)
    }
}
