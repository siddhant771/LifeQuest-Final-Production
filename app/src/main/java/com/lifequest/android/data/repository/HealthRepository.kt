package com.lifequest.android.data.repository

import com.lifequest.android.data.remote.HealthApi
import com.lifequest.android.data.remote.HealthResponse
import javax.inject.Inject

class HealthRepository @Inject constructor(
    private val healthApi: HealthApi
) {
    suspend fun checkHealth(): HealthResponse {
        return healthApi.checkHealth()
    }
}