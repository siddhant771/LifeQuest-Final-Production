
package com.lifequest.android.data.remote

import com.lifequest.android.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface GoalApi {
    @GET("api/v1/goals/{goalId}/assessment")
    suspend fun getAssessment(@Path("goalId") goalId: Long): AssessmentRequest

    @POST("api/v1/goals")
    suspend fun createGoal(
        @Body request: GoalRequest
    ): GoalDto

    @GET("api/v1/goals/me")
    suspend fun getMyGoals(): List<GoalDto>

    @POST("api/v1/goals/{goalId}/assessment")
    suspend fun saveAssessment(
        @Path("goalId") goalId: Long,
        @Body request: AssessmentRequest
    ): Response<Unit>

    @POST("api/v1/goals/{goalId}/roadmap")
    suspend fun generateRoadmap(
        @Path("goalId") goalId: Long
    ): RoadmapDto

    @GET("api/v1/goals/{goalId}/roadmap")
    suspend fun getRoadmap(
        @Path("goalId") goalId: Long
    ): RoadmapDto
}
