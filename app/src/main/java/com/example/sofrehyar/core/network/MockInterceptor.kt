package com.example.sofrehyar.core.network

import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockInterceptor : Interceptor {
    private val gson = Gson()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val method = request.method

        val jsonResponse = when {
            path.contains("auth/login") || path.contains("auth/register") -> {
                gson.toJson(AuthResponse(accessToken = "mock_jwt_token_12345", tokenType = "Bearer", message = "موفقیت‌آمیز"))
            }
            path.contains("auth/me") -> {
                gson.toJson(UserProfileResponse(id = 1, name = "کاربر سفره‌یار", email = "user@sofrehyar.com"))
            }
            path.contains("auth/forgot-password") || path.contains("auth/reset-password") -> {
                gson.toJson(MessageResponse(message = "عملیات با موفقیت انجام شد"))
            }
            path.contains("ingredients/search") -> {
                val list = listOf(
                    IngredientDto(1, "گوجه فرنگی", "سبزیجات", "عدد"),
                    IngredientDto(2, "پیاز", "سبزیجات", "عدد"),
                    IngredientDto(3, "سیب زمینی", "سبزیجات", "کیلوگرم"),
                    IngredientDto(4, "برنج", "غلات", "پیمانه"),
                    IngredientDto(5, "سینه مرغ", "پروتئین", "گرم"),
                    IngredientDto(6, "گوشت چرخ‌کرده", "پروتئین", "گرم"),
                    IngredientDto(7, "روغن مایع", "روغن‌ها", "قاشق غذاخوری")
                )
                gson.toJson(list)
            }
            path.contains("pantry") && method == "GET" -> {
                val list = listOf(
                    PantryResponseItemDto(
                        id = 1L,
                        ingredientId = 1,
                        ingredient = IngredientDto(1, "گوجه فرنگی", "سبزیجات", "عدد"),
                        name = "گوجه فرنگی",
                        quantity = 5.0,
                        unit = "عدد",
                        expiryDate = "1403/12/25",
                        daysLeft = 3
                    ),
                    PantryResponseItemDto(
                        id = 2L,
                        ingredientId = 4,
                        ingredient = IngredientDto(4, "برنج", "غلات", "پیمانه"),
                        name = "برنج",
                        quantity = 10.0,
                        unit = "پیمانه",
                        expiryDate = "1405/01/01",
                        daysLeft = 365
                    ),
                    PantryResponseItemDto(
                        id = 3L,
                        ingredientId = 5,
                        ingredient = IngredientDto(5, "سینه مرغ", "پروتئین", "گرم"),
                        name = "سینه مرغ",
                        quantity = 500.0,
                        unit = "گرم",
                        expiryDate = "1403/12/23",
                        daysLeft = 1
                    )
                )
                gson.toJson(list)
            }
            path.contains("pantry") && (method == "POST" || method == "PATCH") -> {
                PantryResponseItemDto(
                    id = 1L,
                    ingredientId = 1,
                    ingredient = IngredientDto(1, "گوجه فرنگی", "سبزیجات", "عدد"),
                    name = "گوجه فرنگی",
                    quantity = 5.0,
                    unit = "عدد",
                    expiryDate = "1403/12/25",
                    daysLeft = 3
                ).let { gson.toJson(it) }
            }
            path.contains("scan-expiry") -> {
                ExpiryScanResponseDto(
                    itemId = 1L,
                    ingredientName = "گوجه فرنگی",
                    recognizedText = "تاریخ انقضا: 1403/12/25",
                    expiryDate = "1403/12/25",
                    message = "تاریخ با موفقیت استخراج شد"
                ).let { gson.toJson(it) }
            }
            path.contains("suggestions") -> {
                val list = listOf(
                    RecipeDto(
                        id = 101L,
                        userId = 1L,
                        title = "استانبولی پلو",
                        summary = "یک غذای سنتی و لذیذ ایرانی با سیب‌زمینی و گوجه",
                        emoji = "🍲",
                        cookingTime = 45,
                        timeMinutes = 45,
                        difficulty = "آسان",
                        servings = 4,
                        ingredients = listOf(
                            RecipeIngredientDto("برنج", 3.0, "پیمانه", true),
                            RecipeIngredientDto("گوجه فرنگی", 4.0, "عدد", true),
                            RecipeIngredientDto("سیب زمینی", 2.0, "عدد", true)
                        ),
                        uses = listOf("برنج", "گوجه فرنگی", "سیب زمینی"),
                        missing = emptyList(),
                        steps = listOf("برنج را آبکش کنید.", "گوجه‌ها را رنده کنید.", "سیب‌زمینی را نگینی خرد کرده و سرخ کنید.", "همه را مخلوط کرده و دم بگذارید."),
                        nutrition = NutritionDto(450, 12.0, 4.0, 75.0, 10.0)
                    ),
                    RecipeDto(
                        id = 102L,
                        userId = 1L,
                        title = "مرغ زعفرانی با برنج",
                        summary = "خوراک مرغ خوشمزه و مجلسی",
                        emoji = "🍗",
                        cookingTime = 60,
                        timeMinutes = 60,
                        difficulty = "متوسط",
                        servings = 4,
                        ingredients = listOf(
                            RecipeIngredientDto("سینه مرغ", 500.0, "گرم", true),
                            RecipeIngredientDto("برنج", 4.0, "پیمانه", true),
                            RecipeIngredientDto("پیاز", 2.0, "عدد", true)
                        ),
                        uses = listOf("سینه مرغ", "برنج"),
                        missing = listOf("زعفران"),
                        steps = listOf("مرغ را با پیاز تفت دهید.", "زعفران اضافه کنید.", "با برنج سرو کنید."),
                        nutrition = NutritionDto(520, 35.0, 2.0, 60.0, 15.0)
                    )
                )
                gson.toJson(list)
            }
            path.contains("recipes/") && !path.contains("pdf") -> {
                RecipeDto(
                    id = 101L,
                    userId = 1L,
                    title = "استانبولی پلو",
                    summary = "یک غذای سنتی و لذیذ ایرانی با سیب‌زمینی و گوجه",
                    emoji = "🍲",
                    cookingTime = 45,
                    timeMinutes = 45,
                    difficulty = "آسان",
                    servings = 4,
                    ingredients = listOf(
                        RecipeIngredientDto("برنج", 3.0, "پیمانه", true),
                        RecipeIngredientDto("گوجه فرنگی", 4.0, "عدد", true),
                        RecipeIngredientDto("سیب زمینی", 2.0, "عدد", true)
                    ),
                    uses = listOf("برنج", "گوجه فرنگی", "سیب زمینی"),
                    missing = emptyList(),
                    steps = listOf("برنج را آبکش کنید.", "گوجه‌ها را رنده کنید.", "سیب‌زمینی را نگینی خرد کرده و سرخ کنید.", "همه را مخلوط کرده و دم بگذارید."),
                    nutrition = NutritionDto(450, 12.0, 4.0, 75.0, 10.0)
                ).let { gson.toJson(it) }
            }
            path.contains("shopping-list") && method == "GET" -> {
                val list = listOf(
                    ShoppingItemDto(
                        id = 1L,
                        name = "روغن مایع",
                        quantity = 1.0,
                        unit = "بطری",
                        isChecked = false
                    ),
                    ShoppingItemDto(
                        id = 2L,
                        name = "زعفران",
                        quantity = 1.0,
                        unit = "مثقال",
                        isChecked = true
                    )
                )
                gson.toJson(list)
            }
            path.contains("shopping-list") && (method == "POST" || method == "PATCH") -> {
                ShoppingItemDto(
                    id = 1L,
                    name = "آیتم خرید جدید",
                    quantity = 2.0,
                    unit = "عدد",
                    isChecked = false
                ).let { gson.toJson(it) }
            }
            path.contains("notifications") && method == "GET" -> {
                NotificationListResponseDto(
                    unreadCount = 2,
                    items = listOf(
                        NotificationDto(
                            id = 1L,
                            title = "انقضای نزدیک مواد غذایی",
                            message = "گوجه فرنگی تا ۳ روز دیگر منقضی می‌شود.",
                            notificationType = "expiry_warning",
                            referenceDate = "1403/12/25",
                            isRead = false,
                            createdAt = "امروز"
                        ),
                        NotificationDto(
                            id = 2L,
                            title = "پیشنهاد آشپزی",
                            message = "با مواد داخل یخچال می‌توانید استانبولی پلو درست کنید.",
                            notificationType = "recipe_suggestion",
                            referenceDate = "1403/12/22",
                            isRead = true,
                            createdAt = "دیروز"
                        )
                    )
                ).let { gson.toJson(it) }
            }
            else -> {
                gson.toJson(MessageResponse(message = "موفق (Mock)"))
            }
        }

        val responseBody = jsonResponse.toResponseBody("application/json; charset=utf-8".toMediaTypeOrNull())

        return Response.Builder()
            .code(200)
            .message("OK")
            .protocol(Protocol.HTTP_1_1)
            .request(request)
            .body(responseBody)
            .build()
    }
}
