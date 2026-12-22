
package com.lifequest.android.data.remote

import com.lifequest.android.data.remote.dto.*
import retrofit2.http.*

interface MissionApi {

    @GET("api/v1/goals/{goalId}/missions")
    suspend fun getMissions(
        @Path("goalId") goalId: Long,
        @Query("proofMissionId") proofMissionId: Long? = null
    ): List<MissionDto>

    @POST("api/v1/goals/{goalId}/missions/{missionId}/proof")
    suspend fun submitProof(
        @Path("goalId") goalId: Long,
        @Path("missionId") missionId: Long,
        @Body request: SubmitProofRequest
    ): MissionDto

    @GET("api/v1/progress/me")
    suspend fun getProgress(): ProgressDto
}
