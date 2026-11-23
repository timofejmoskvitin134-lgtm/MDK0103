package com.example.pr01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pr01.ViewModel.LoginViewModel
import com.example.pr01.ViewModel.RecipesViewModel
import com.example.pr01.components.RecipeScreen
import com.example.pr01.screens.LoginScreen
import com.example.pr01.service.TokenManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)

        val recipesViewModel: RecipesViewModel by viewModels {
            viewModelFactory {
                initializer {
                    RecipesViewModel(tokenManager)
                }
            }
        }

        val loginViewModel: LoginViewModel by viewModels {
            viewModelFactory {
                initializer {
                    LoginViewModel(tokenManager, recipesViewModel)
                }
            }
        }

        setContent {
            var isLoggedIn by remember { mutableStateOf(false) }

            if (isLoggedIn) {
                RecipeScreen(viewModel = recipesViewModel)
            } else {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = { isLoggedIn = true }
                )
            }
        }
    }
}
