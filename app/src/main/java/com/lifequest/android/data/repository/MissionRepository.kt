
package com.lifequest.android.data.repository

import com.lifequest.android.data.remote.MissionApi
import com.lifequest.android.data.remote.dto.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MissionRepository @Inject constructor(
    private val api: MissionApi
) {
    suspend fun getMissions(goalId: Long) =
        api.getMissions(goalId)

    suspend fun submitProof(
        goalId: Long,
        missionId: Long,
        proofText: String,
        proofUrl: String
    ) = api.submitProof(
        goalId,
        missionId,
        SubmitProofRequest(proofText, proofUrl.ifBlank { null })
    )

    suspend fun getProgress() = api.getProgress()
}
