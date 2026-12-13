package com.lifequest.android.presentation.navigation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.android.data.remote.HealthResponse
import com.lifequest.android.data.repository.HealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HealthUiState {
    data object Loading : HealthUiState
    data class Success(val response: HealthResponse) : HealthUiState
    data class Error(val message: String) : HealthUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<HealthUiState>(HealthUiState.Loading)

    val uiState: StateFlow<HealthUiState> = _uiState

    init {
        loadHealth()
    }

    fun loadHealth() {
        viewModelScope.launch {
            _uiState.value = HealthUiState.Loading

            try {
                val response = repository.checkHealth()
                _uiState.value = HealthUiState.Success(response)
            } catch (exception: Exception) {
                _uiState.value = HealthUiState.Error(
                    exception.message ?: "Unable to connect to backend"
                )
            }
        }
    }
}