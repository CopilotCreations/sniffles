package com.healthalerts.app.data.remote.api

import com.healthalerts.app.data.remote.dto.UVIndexResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for UV Index API.
 */
interface UVIndexApi {

    @GET("v1/uv-index")
    suspend fun getUVIndex(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double
    ): UVIndexResponse
}
