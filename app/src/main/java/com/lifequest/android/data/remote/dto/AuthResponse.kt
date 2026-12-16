
package com.lifequest.android.data.remote.dto

data class AuthResponse(
    val userId: String,
    val name: String,
    val email: String,
    val token: String,
    val tokenType: String
)
