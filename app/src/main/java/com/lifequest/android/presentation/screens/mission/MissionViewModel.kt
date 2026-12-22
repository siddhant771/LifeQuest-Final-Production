package com.lifequest.android.presentation.screens.mission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.android.data.remote.dto.MissionDto
import com.lifequest.android.data.remote.dto.ProofAttachment
import com.lifequest.android.data.repository.MissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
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
    val message: String? = null,
    val preview: MissionDto? = null
)

@HiltViewModel
class MissionViewModel @Inject constructor(
    private val repository: MissionRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MissionUiState())
    val state = _state.asStateFlow()
    private var loadJob: Job? = null
    private var loadVersion = 0
    private var mutationVersion = 0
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

    fun submitProof(goalId: Long, missionId: Long, text: String, file: ProofAttachment) {
        if (_state.value.loading || activeGoalId != goalId) return
        if (text.length > 1000 || file.fileBase64.isBlank()) {
            _state.update { it.copy(message = "Choose a proof file first") }
            return
        }
        mutationVersion++
        _state.update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                val submission = repository.submitProof(goalId, missionId, text, file)
                if (activeGoalId == goalId) {
                    _state.update {
                        it.copy(missions = it.missions.map { mission ->
                            if (mission.missionId == missionId) submission else mission
                        }, message = "Proof submitted for review")
                    }
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                if (activeGoalId == goalId) _state.update { it.copy(message = e.message ?: "Proof submission failed") }
            } finally {
                if (activeGoalId == goalId) _state.update { it.copy(loading = false) }
            }
        }
    }

    fun previewProof(goalId: Long, missionId: Long) {
        if (_state.value.loading) return
        _state.update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                val mission = repository.getProof(goalId, missionId)
                if (activeGoalId == goalId) {
                    if (mission?.proofFileBase64 != null) _state.update { it.copy(preview = mission) }
                    else _state.update { it.copy(message = "No attachment found") }
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                if (activeGoalId == goalId) _state.update { it.copy(message = e.message ?: "Could not load proof") }
            } finally {
                if (activeGoalId == goalId) _state.update { it.copy(loading = false) }
            }
        }
    }

    suspend fun refreshPending(goalId: Long) {
        val version = mutationVersion
        if (activeGoalId != goalId || _state.value.loading) return
        try {
            val missions = repository.getMissions(goalId)
            val progress = repository.getProgress()
            if (activeGoalId == goalId && version == mutationVersion && !_state.value.loading) {
                _state.update { it.copy(missions = missions, totalXp = progress.totalXp) }
            }
        } catch (e: CancellationException) { throw e
        } catch (_: Exception) {
            // The manual refresh button remains available.
        }
    }

    fun closePreview() { _state.update { it.copy(preview = null) } }
}
