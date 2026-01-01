package com.healthalerts.app.data.remote.api

import com.healthalerts.app.data.remote.dto.AirQualityResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Air Quality API.
 * This is an abstraction - actual implementation can be swapped with any provider.
 */
interface AirQualityApi {

    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double
    ): AirQualityResponse
}
