package com.example.pr01.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pr01.data.AuthRequest
import com.example.pr01.data.Profile
import com.example.pr01.service.RetrofitClient
import com.example.pr01.service.TokenManager
import com.example.pr01.viewmodels.RecipesViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    val tokenManager: TokenManager,
    val recipesViewModel: RecipesViewModel
) : ViewModel() {

    private val _isAuthorized = MutableStateFlow(false)
    val isAuthorized: StateFlow<Boolean> = _isAuthorized

    private val _userProfile = MutableStateFlow<Profile?>(null)
    val userProfile: StateFlow<Profile?> = _userProfile

    fun login(authRequest: AuthRequest) {
        viewModelScope.launch {
            try {
                val authResponse = RetrofitClient.authService.authPassword(authRequest)
                authResponse.token?.let { token ->
                    tokenManager.saveToken(token)

                    val userId = authResponse.record.id
                    if (userId != null) {
                        loadProfileFromServer(token, userId)
                    } else {
                        _userProfile.value = authResponse.record
                    }

                    recipesViewModel.getRecipeAuth()
                    _isAuthorized.value = true
                }
            } catch (e: Exception) {
                Log.e("LoginViewModel", e.message.toString())
            }
        }
    }

    private fun loadProfileFromServer(token: String, userId: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.authService.getProfile(token, userId)
                if (response.isSuccessful) {
                    _userProfile.value = response.body()
                } else {
                    Log.e("LoginViewModel", "Ошибка загрузки профиля: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Ошибка сети при загрузке профиля: ${e.message}")
            }
        }
    }

    fun logout() {
        _isAuthorized.value = false
        _userProfile.value = null
    }
}
