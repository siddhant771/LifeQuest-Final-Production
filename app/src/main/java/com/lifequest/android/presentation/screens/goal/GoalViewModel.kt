package com.lifequest.android.presentation.screens.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.android.data.remote.dto.*
import com.lifequest.android.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class GoalUiState(
    val goals: List<GoalDto> = emptyList(),
    val selectedGoal: GoalDto? = null,
    val assessment: AssessmentRequest? = null,
    val roadmap: RoadmapDto? = null,
    val loading: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(GoalUiState())
    val state = _state.asStateFlow()
    private var selectionJob: Job? = null

    init { loadGoals() }

    fun loadGoals() {
        if (_state.value.loading) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, message = null) }
            try {
                val goals = repository.getMyGoals()
                _state.update { it.copy(goals = goals) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Could not load goals") }
            } finally { _state.update { it.copy(loading = false) } }
        }
    }

    fun createGoal(title: String, category: String, description: String, onCreated: () -> Unit) {
        if (_state.value.loading || title.isBlank() || title.length > 150) return
        _state.update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                val goal = repository.createGoal(GoalRequest(title.trim(), category, description.trim()))
                _state.update {
                    it.copy(goals = listOf(goal) + it.goals.filterNot { saved -> saved.id == goal.id })
                }
                selectGoal(goal)
                onCreated()
            } catch (e: CancellationException) { throw e
            } catch (e: HttpException) {
                if (e.code() == 409) {
                    try {
                        val goals = repository.getMyGoals()
                        val existing = goals.firstOrNull {
                            it.title.trim().equals(title.trim(), ignoreCase = true) &&
                                it.category.trim().equals(category.trim(), ignoreCase = true)
                        }
                        _state.update { it.copy(goals = goals) }
                        if (existing != null) {
                            selectGoal(existing)
                            _state.update { it.copy(message = "A matching goal already exists. Opened it.") }
                            onCreated()
                            return@launch
                        }
                    } catch (cancelled: CancellationException) { throw cancelled
                    } catch (_: Exception) { /* Keep the original conflict message. */ }
                }
                _state.update {
                    it.copy(loading = false, message = if (e.code() == 409)
                        "A matching goal may already exist. Refresh your goals."
                    else "Could not create goal (HTTP " + e.code() + ")")
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, message = e.message ?: "Could not create goal") }
            }
        }
    }

    fun selectGoal(goal: GoalDto) {
        selectionJob?.cancel()
        _state.update { it.copy(selectedGoal = goal, assessment = null, roadmap = null, loading = true, message = null) }
        selectionJob = viewModelScope.launch {
            try {
                val assessment = optional { repository.getAssessment(goal.id) }
                val roadmap = optional { repository.getRoadmap(goal.id) }
                _state.update { it.copy(assessment = assessment, roadmap = roadmap) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Could not load goal details") }
            } finally {
                if (_state.value.selectedGoal?.id == goal.id) _state.update { it.copy(loading = false) }
            }
        }
    }

    private suspend fun <T> optional(block: suspend () -> T): T? = try {
        block()
    } catch (e: HttpException) {
        if (e.code() == 404) null else throw e
    }

    fun submitAssessment(goalOutcome: String, availableDays: Int) {
        val goal = _state.value.selectedGoal ?: return
        if (_state.value.loading) return
        if (goalOutcome.isBlank() || goalOutcome.length > 500 || availableDays !in 1..365) {
            _state.update { it.copy(message = "Describe your goal and enter 1 to 365 days") }
            return
        }
        _state.update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                val assessment = AssessmentRequest(goalOutcome.trim(), availableDays)
                repository.saveAssessment(goal.id, assessment)
                if (_state.value.selectedGoal?.id == goal.id)
                    _state.update { it.copy(assessment = assessment, message = "Assessment saved") }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Assessment failed") }
            } finally { _state.update { it.copy(loading = false) } }
        }
    }

    fun generateRoadmap() = loadRoadmap(generate = true)
    fun openRoadmap() = loadRoadmap(generate = false)

    private fun loadRoadmap(generate: Boolean) {
        val goal = _state.value.selectedGoal ?: return
        if (_state.value.loading) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, message = null) }
            try {
                val roadmap = if (generate) repository.generateRoadmap(goal.id) else repository.getRoadmap(goal.id)
                if (_state.value.selectedGoal?.id == goal.id)
                    _state.update { it.copy(roadmap = roadmap, message = if (generate) "Roadmap ready" else null) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _state.update { it.copy(message = e.message ?: "Could not load roadmap") }
            } finally { _state.update { it.copy(loading = false) } }
        }
    }
}
