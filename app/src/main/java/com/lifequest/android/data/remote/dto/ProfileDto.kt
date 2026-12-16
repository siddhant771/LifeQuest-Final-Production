
package com.lifequest.android.data.remote.dto

data class ProfileDto(
    val userId: String,
    val name: String,
    val email: String,
    val bio: String?
)

data class UpdateProfileRequest(
    val name: String,
    val bio: String?
)
