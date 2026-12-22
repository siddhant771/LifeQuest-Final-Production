
package com.lifequest.android.presentation.screens.mission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.android.data.remote.dto.MissionDto
import com.lifequest.android.data.repository.MissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MissionUiState(
    val missions: List<MissionDto> = emptyList(),
    val totalXp: Int = 0,
    val loading: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class MissionViewModel @Inject constructor(
    private val repository: MissionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MissionUiState())
    val state = _state.asStateFlow()

    fun load(goalId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                message = null
            )

            try {
                val missions = repository.getMissions(goalId)
                val progress = repository.getProgress()

                _state.value = _state.value.copy(
                    missions = missions,
                    totalXp = progress.totalXp,
                    loading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    message = e.message ?: "Could not load missions"
                )
            }
        }
    }

    fun submitProof(
        goalId: Long,
        missionId: Long,
        proofText: String,
        proofUrl: String
    ) {
        if (proofText.isBlank()) {
            _state.value = _state.value.copy(
                message = "Enter your proof before submitting"
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                message = null
            )

            try {
                repository.submitProof(
                    goalId,
                    missionId,
                    proofText,
                    proofUrl
                )

                val missions = repository.getMissions(goalId)
                val progress = repository.getProgress()

                _state.value = _state.value.copy(
                    missions = missions,
                    totalXp = progress.totalXp,
                    loading = false,
                    message = "Proof submitted for review"
                )

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    message = e.message ?: "Proof submission failed"
                )
            }
        }
    }
}
