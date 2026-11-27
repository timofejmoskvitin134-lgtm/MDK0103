package com.example.pr01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pr01.ViewModel.LoginViewModel
import com.example.pr01.screens.LoginScreen
import com.example.pr01.screens.ProfileScreen
import com.example.pr01.service.TokenManager
import com.example.pr01.ui.theme.Pr01Theme
import com.example.pr01.viewmodels.RecipesViewModel

import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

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

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )
        setContent {
            Pr01Theme {
                var isLoggedIn by rememberSaveable { mutableStateOf(false) }
                val userProfile by loginViewModel.userProfile.collectAsStateWithLifecycle()

                if (!isLoggedIn) {
                    LoginScreen(
                        viewModel = loginViewModel,
                        onLoginSuccess = { isLoggedIn = true }
                    )
                } else {
                    ProfileScreen(
                        profile = userProfile,
                        onLogoutClick = {
                            loginViewModel.logout()
                            isLoggedIn = false
                        }
                    )
                }
            }
        }
    }
}
