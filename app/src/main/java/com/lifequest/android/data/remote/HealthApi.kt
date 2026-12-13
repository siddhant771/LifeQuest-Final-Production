package com.lifequest.android.data.remote

import retrofit2.http.GET

interface HealthApi {

    @GET("api/v1/health")
    suspend fun checkHealth(): HealthResponse
}