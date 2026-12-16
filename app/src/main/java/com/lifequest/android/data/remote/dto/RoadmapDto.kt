
package com.lifequest.android.data.remote.dto

data class RoadmapDto(
    val goalId: Long,
    val title: String,
    val items: List<RoadmapItemDto>
)

data class RoadmapItemDto(
    val id: Long,
    val dayNumber: Int,
    val title: String,
    val description: String,
    val completed: Boolean
)
