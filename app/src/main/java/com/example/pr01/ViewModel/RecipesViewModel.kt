package com.example.pr01.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pr01.data.Recipes
import com.example.pr01.service.RetrofitClient
import com.example.pr01.service.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecipesViewModel(val tokenManager: TokenManager) : ViewModel() {

    private val _recipesList = MutableStateFlow<List<Recipes>>(emptyList())
    val recipesList: StateFlow<List<Recipes>> = _recipesList

    private val _selectedRecipe = MutableStateFlow<Recipes?>(null)
    val selectedRecipe: StateFlow<Recipes?> = _selectedRecipe

    fun getRecipeAuth() {
        viewModelScope.launch {
            val token = tokenManager.tokenFlow() ?: return@launch
            try {
                val response = RetrofitClient.recipeServiceAuth.getRecipeAuth(token)
                if (response.isSuccessful) {
                    _recipesList.value = response.body()?.items ?: emptyList()
                } else {
                    Log.e("RecipesViewModel", "Error code: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("RecipesViewModel", "Error: ${e.message}")
            }
        }
    }

    fun getRecipeById(recipeId: String) {
        viewModelScope.launch {
            val token = tokenManager.tokenFlow() ?: return@launch
            try {
                val response = RetrofitClient.recipeServiceAuth.getRecipeById(token, recipeId)
                if (response.isSuccessful) {
                    _selectedRecipe.value = response.body()
                } else {
                    Log.e("RecipesViewModel", "Error loading recipe: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("RecipesViewModel", "Error loading recipe: ${e.message}")
            }
        }
    }

    fun updateRecipe(recipeId: String, difficulty: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val token = tokenManager.tokenFlow() ?: return@launch
            try {
                val response = RetrofitClient.recipeServiceAuth.updateRecipe(
                    token = token,
                    id = recipeId,
                    body = mapOf("difficulty" to difficulty)
                )
                if (response.isSuccessful) {
                    getRecipeAuth()
                    onSuccess()
                } else {
                    Log.e("RecipesViewModel", "Error updating recipe: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("RecipesViewModel", "Error updating recipe: ${e.message}")
            }
        }
    }
}
