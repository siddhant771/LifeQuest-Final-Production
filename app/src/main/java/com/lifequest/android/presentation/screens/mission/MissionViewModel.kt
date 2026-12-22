package com.lifequest.android.presentation.screens.mission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.android.data.remote.dto.MissionDto
import com.lifequest.android.data.repository.MissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import java.net.URI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
    private var loadJob: Job? = null
    private var loadVersion = 0
    private var activeGoalId: Long? = null

    fun load(goalId: Long) {
        val version = ++loadVersion
        loadJob?.cancel()
        if (activeGoalId != goalId) {
            activeGoalId = goalId
            _state.value = MissionUiState(loading = true)
        } else {
            _state.update { it.copy(loading = true, message = null) }
        }
        loadJob = viewModelScope.launch {
            try {
                val missions = repository.getMissions(goalId)
                if (version != loadVersion) return@launch
                _state.update { it.copy(missions = missions) }
                val progress = repository.getProgress()
                if (version == loadVersion) _state.update { it.copy(totalXp = progress.totalXp) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                if (version == loadVersion) {
                    _state.update { it.copy(message = e.message ?: "Could not refresh missions") }
                }
            } finally {
                if (version == loadVersion) _state.update { it.copy(loading = false) }
            }
        }
    }

    fun submitProof(goalId: Long, missionId: Long, proofText: String, proofUrl: String) {
        if (_state.value.loading || activeGoalId != goalId) return
        val validUrl = proofUrl.isBlank() || runCatching {
            val uri = URI(proofUrl)
            uri.scheme?.lowercase() in setOf("http", "https") && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
        if (proofText.isBlank() || proofText.length > 1000 || proofUrl.length > 500 || !validUrl) {
            _state.update { it.copy(message = "Enter proof text and a valid HTTP or HTTPS link if provided") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, message = null) }
            try {
                val submission = repository.submitProof(goalId, missionId, proofText, proofUrl)
                if (activeGoalId == goalId) {
                    _state.update {
                        it.copy(missions = it.missions.map { mission ->
                            if (mission.missionId == missionId) submission else mission
                        }, message = "Proof submitted for review")
                    }
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Proof submission failed") }
            } finally {
                if (activeGoalId == goalId) _state.update { it.copy(loading = false) }
            }
        }
    }
}
