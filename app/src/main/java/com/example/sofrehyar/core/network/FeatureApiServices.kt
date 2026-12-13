package com.example.sofrehyar.core.network

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ShoppingApiService {
    @GET("shopping-list")
    suspend fun getItems(@Query("include_checked") includeChecked: Boolean = true): Response<List<ShoppingItemDto>>

    @POST("shopping-list")
    suspend fun addItem(@Body request: ShoppingItemCreateDto): Response<ShoppingItemDto>

    @PATCH("shopping-list/{item_id}")
    suspend fun updateItem(
        @Path("item_id") itemId: Long,
        @Body request: ShoppingItemUpdateDto
    ): Response<ShoppingItemDto>

    @DELETE("shopping-list/{item_id}")
    suspend fun deleteItem(@Path("item_id") itemId: Long): Response<Unit>

    @DELETE("shopping-list/checked")
    suspend fun deleteChecked(): Response<DeleteCheckedResponseDto>

    @POST("shopping-list/from-recipe")
    suspend fun addFromRecipe(@Body request: ShoppingFromRecipeRequestDto): Response<ShoppingFromRecipeResponseDto>
}

interface NotificationApiService {
    @GET("notifications")
    suspend fun getNotifications(@Query("unread_only") unreadOnly: Boolean = false): Response<NotificationListResponseDto>

    @PATCH("notifications/{notification_id}/read")
    suspend fun markRead(@Path("notification_id") notificationId: Long): Response<NotificationDto>

    @POST("notifications/read-all")
    suspend fun markAllRead(): Response<NotificationReadAllResponseDto>
}

interface RecipeDocumentApiService {
    @Streaming
    @GET("recipes/{recipe_id}/pdf")
    suspend fun downloadRecipePdf(@Path("recipe_id") recipeId: Long): Response<ResponseBody>
}
