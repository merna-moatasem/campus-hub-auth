
package com.example.campushub.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.local.TokenManager
import com.example.campushub.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = AuthRepository()
    private val tokenManager = TokenManager(application)

    private val _token = MutableStateFlow(tokenManager.getToken())
    val token: StateFlow<String?> = _token

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.login(email, password)

            result.onSuccess { data ->
                val receivedToken = data.first

                tokenManager.saveToken(receivedToken)
                _token.value = receivedToken
            }

            result.onFailure { exception ->
                _error.value = exception.message ?: "Login failed"
            }

            _isLoading.value = false
        }
    }

    fun logout() {
        tokenManager.clearToken()
        _token.value = null
    }
}
