
package com.lifequest.android.data.repository

import com.lifequest.android.data.local.TokenStorage
import com.lifequest.android.data.remote.AuthApi
import com.lifequest.android.data.remote.ProfileApi
import com.lifequest.android.data.remote.dto.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val profileApi: ProfileApi,
    private val tokenStorage: TokenStorage
) {
    suspend fun register(
        name: String,
        email: String,
        password: String
    ): ProfileDto {
        val response = authApi.register(
            RegisterRequest(name, email, password)
        )

        tokenStorage.saveToken(response.token)
        return profileApi.getMyProfile()
    }

    suspend fun login(
        email: String,
        password: String
    ): ProfileDto {
        val response = authApi.login(
            LoginRequest(email, password)
        )

        tokenStorage.saveToken(response.token)
        return profileApi.getMyProfile()
    }

    suspend fun getProfile(): ProfileDto =
        profileApi.getMyProfile()

    suspend fun updateProfile(
        name: String,
        bio: String?
    ): ProfileDto =
        profileApi.updateMyProfile(
            UpdateProfileRequest(name, bio)
        )

    fun logout() = tokenStorage.clearToken()

    fun hasToken(): Boolean = tokenStorage.getToken() != null
}
