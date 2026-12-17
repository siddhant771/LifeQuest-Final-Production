
package com.lifequest.android.data.remote.dto

data class MissionDto(
    val missionId: Long,
    val dayNumber: Int,
    val title: String,
    val description: String,
    val status: String,
    val proofText: String?,
    val proofUrl: String?,
    val reviewerNote: String?,
    val xpReward: Int
)
