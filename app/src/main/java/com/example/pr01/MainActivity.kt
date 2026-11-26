package com.example.pr01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pr01.components.RecipeScreen
import com.example.pr01.service.TokenManager
import com.example.pr01.screens.EditRecipeScreen
import com.example.pr01.screens.LoginScreen
import com.example.pr01.ui.theme.Pr01Theme
import com.example.pr01.ViewModel.LoginViewModel
import com.example.pr01.viewmodels.RecipesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(this)

        val recipesViewModel: RecipesViewModel by viewModels {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return RecipesViewModel(tokenManager) as T
                }
            }
        }

        val loginViewModel: LoginViewModel by viewModels {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return LoginViewModel(tokenManager, recipesViewModel) as T
                }
            }
        }

        setContent {
            Pr01Theme {
                var isLoggedIn by remember { mutableStateOf(false) }
                var selectedRecipeId by remember { mutableStateOf<String?>(null) }

                when {
                    !isLoggedIn -> {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onLoginSuccess = { isLoggedIn = true }
                        )
                    }
                    selectedRecipeId != null -> {
                        EditRecipeScreen(
                            recipeId = selectedRecipeId!!,
                            viewModel = recipesViewModel,
                            onNavigateBack = { selectedRecipeId = null }
                        )
                    }
                    else -> {
                        RecipeScreen(
                            viewModel = recipesViewModel,
                            onRecipeClick = { id -> selectedRecipeId = id }
                        )
                    }
                }
            }
        }
    }
}
