
package com.lifequest.android.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.android.data.remote.dto.ProfileDto
import com.lifequest.android.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object LoggedOut : AuthUiState
    data class LoggedIn(val profile: ProfileDto) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<AuthUiState>(AuthUiState.Loading)

    val uiState: StateFlow<AuthUiState> = _uiState

    init {
        checkSession()
    }

    fun checkSession() {
        if (!repository.hasToken()) {
            _uiState.value = AuthUiState.LoggedOut
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value =
                    AuthUiState.LoggedIn(repository.getProfile())
            } catch (exception: Exception) {
                repository.logout()
                _uiState.value = AuthUiState.LoggedOut
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.length < 8) {
            _uiState.value = AuthUiState.Error(
                "Enter your name, email and password (minimum 8 characters)"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val profile = repository.register(
                    name.trim(), email.trim(), password
                )
                _uiState.value = AuthUiState.LoggedIn(profile)
            } catch (exception: Exception) {
                _uiState.value = AuthUiState.Error(
                    exception.message ?: "Registration failed"
                )
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value =
                AuthUiState.Error("Enter your email and password")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val profile = repository.login(email.trim(), password)
                _uiState.value = AuthUiState.LoggedIn(profile)
            } catch (exception: Exception) {
                repository.logout()
                _uiState.value = AuthUiState.Error(
                    exception.message ?: "Login failed"
                )
            }
        }
    }

    fun updateProfile(name: String, bio: String) {
        if (name.isBlank()) {
            _uiState.value =
                AuthUiState.Error("Name cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val profile = repository.updateProfile(
                    name.trim(), bio.ifBlank { null }
                )
                _uiState.value = AuthUiState.LoggedIn(profile)
            } catch (exception: Exception) {
                _uiState.value = AuthUiState.Error(
                    exception.message ?: "Profile update failed"
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState.LoggedOut
    }
}
