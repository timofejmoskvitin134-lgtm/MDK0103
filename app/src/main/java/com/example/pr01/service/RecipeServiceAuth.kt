package com.example.pr01.service

import com.example.pr01.data.Recipes
import com.example.pr01.data.RecipesResponse
import retrofit2.Response
import retrofit2.http.*

interface RecipeServiceAuth {
    @GET("recipes/records")
    suspend fun getRecipeAuth(
        @Header("Authorization") token: String
    ): Response<RecipesResponse>

    @GET("recipes/records/{id}")
    suspend fun getRecipeById(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Recipes>

    @PATCH("recipes/records/{id}")
    suspend fun updateRecipe(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Response<Recipes>
}
