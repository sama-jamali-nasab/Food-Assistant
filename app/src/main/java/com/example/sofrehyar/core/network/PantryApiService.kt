package com.example.sofrehyar.core.network

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface PantryApiService {

    @GET("ingredients/search")
    suspend fun searchIngredients(
        @Query("q") query: String,
        @Query("limit") limit: Int = 10
    ): Response<List<IngredientDto>>

    @GET("pantry")
    suspend fun getPantry(
        @Query("sort") sort: String? = null
    ): Response<List<PantryResponseItemDto>>

    @POST("pantry")
    suspend fun addItem(
        @Body request: PantryRequestDto
    ): Response<PantryResponseItemDto>

    @PATCH("pantry/{item_id}")
    suspend fun updateItem(
        @Path("item_id") itemId: Long,
        @Body request: PantryPatchRequestDto
    ): Response<PantryResponseItemDto>

    @Multipart
    @POST("pantry/{item_id}/scan-expiry")
    suspend fun scanExpiry(
        @Path("item_id") itemId: Long,
        @Part image: MultipartBody.Part
    ): Response<ExpiryScanResponseDto>

    @DELETE("pantry/{item_id}")
    suspend fun deleteItem(
        @Path("item_id") itemId: Long
    ): Response<Unit>
}
