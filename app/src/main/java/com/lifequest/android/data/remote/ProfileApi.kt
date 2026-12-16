
package com.lifequest.android.data.remote

import com.lifequest.android.data.remote.dto.ProfileDto
import com.lifequest.android.data.remote.dto.UpdateProfileRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface ProfileApi {

    @GET("api/v1/profile/me")
    suspend fun getMyProfile(): ProfileDto

    @PUT("api/v1/profile/me")
    suspend fun updateMyProfile(
        @Body request: UpdateProfileRequest
    ): ProfileDto
}
