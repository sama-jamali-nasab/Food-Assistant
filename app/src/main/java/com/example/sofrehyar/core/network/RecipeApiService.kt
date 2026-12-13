package com.example.sofrehyar.core.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface RecipeApiService {

    @POST("suggestions")
    suspend fun getSuggestions(
        @Body request: SuggestionRequestDto
    ): Response<List<RecipeDto>>

    @GET("recipes/{recipe_id}")
    suspend fun getRecipeById(
        @Path("recipe_id") recipeId: Long
    ): Response<RecipeDto>
}
