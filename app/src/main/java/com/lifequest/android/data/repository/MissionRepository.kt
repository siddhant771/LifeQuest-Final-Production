package com.lifequest.android.data.repository

import com.lifequest.android.data.remote.MissionApi
import com.lifequest.android.data.remote.dto.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MissionRepository @Inject constructor(private val api: MissionApi) {
    suspend fun getMissions(goalId: Long) = api.getMissions(goalId)

    suspend fun getProof(goalId: Long, missionId: Long) =
        api.getMissions(goalId, missionId).firstOrNull()

    suspend fun submitProof(goalId: Long, missionId: Long, text: String, file: ProofAttachment) =
        api.submitProof(
            goalId, missionId,
            SubmitProofRequest(text.trim(), fileName = file.fileName,
                fileType = file.fileType, fileBase64 = file.fileBase64)
        )

    suspend fun getProgress() = api.getProgress()
}
