
package com.lifequest.android.data.repository

import com.lifequest.android.data.remote.GoalApi
import com.lifequest.android.data.remote.dto.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepository @Inject constructor(
    private val api: GoalApi
) {
    suspend fun getAssessment(goalId: Long) = api.getAssessment(goalId)

    suspend fun createGoal(request: GoalRequest): GoalDto {
        return api.createGoal(request)
    }

    suspend fun getMyGoals(): List<GoalDto> {
        return api.getMyGoals()
    }

    suspend fun saveAssessment(
        goalId: Long,
        request: AssessmentRequest
    ) {
        val response = api.saveAssessment(goalId, request)

        if (!response.isSuccessful) {
            throw Exception("Assessment could not be saved")
        }
    }

    suspend fun generateRoadmap(goalId: Long): RoadmapDto {
        return api.generateRoadmap(goalId)
    }

    suspend fun getRoadmap(goalId: Long): RoadmapDto {
        return api.getRoadmap(goalId)
    }
}
