
package com.lifequest.android.presentation.screens.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.android.data.remote.dto.*
import com.lifequest.android.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GoalUiState(
    val goals: List<GoalDto> = emptyList(),
    val selectedGoal: GoalDto? = null,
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

    init {
        loadGoals()
    }

    fun loadGoals() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(loading = true)
                val goals = repository.getMyGoals()
                _state.value = _state.value.copy(
                    goals = goals,
                    loading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    message = e.message ?: "Could not load goals"
                )
            }
        }
    }

    fun createGoal(
        title: String,
        category: String,
        description: String
    ) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(
                    loading = true,
                    message = null
                )

                val goal = repository.createGoal(
                    GoalRequest(title, category, description)
                )

                _state.value = _state.value.copy(
                    goals = listOf(goal) + _state.value.goals,
                    selectedGoal = goal,
                    loading = false,
                    message = "Goal created"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    message = e.message ?: "Could not create goal"
                )
            }
        }
    }

    fun selectGoal(goal: GoalDto) {
        _state.value = _state.value.copy(
            selectedGoal = goal,
            roadmap = null,
            message = null
        )
    }

    fun submitAssessment(level: String, minutes: Int) {
        val goal = _state.value.selectedGoal ?: return

        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(
                    loading = true,
                    message = null
                )

                repository.saveAssessment(
                    goal.id,
                    AssessmentRequest(level, minutes)
                )

                _state.value = _state.value.copy(
                    loading = false,
                    message = "Assessment saved"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    message = e.message ?: "Assessment failed"
                )
            }
        }
    }

    fun generateRoadmap() {
        val goal = _state.value.selectedGoal ?: return

        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(
                    loading = true,
                    message = null
                )

                val roadmap = repository.generateRoadmap(goal.id)

                _state.value = _state.value.copy(
                    roadmap = roadmap,
                    loading = false,
                    message = "Roadmap generated"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    message = e.message ?: "Roadmap generation failed"
                )
            }
        }
    }

    fun openRoadmap() {
        val goal = _state.value.selectedGoal ?: return

        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(loading = true)

                val roadmap = repository.getRoadmap(goal.id)

                _state.value = _state.value.copy(
                    roadmap = roadmap,
                    loading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    message = e.message ?: "Could not load roadmap"
                )
            }
        }
    }
}
