package com.healthalerts.app.data.remote.api

import com.healthalerts.app.data.remote.dto.PollenResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Pollen API.
 */
interface PollenApi {

    @GET("v1/pollen")
    suspend fun getPollenData(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double
    ): PollenResponse
}
