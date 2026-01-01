package com.healthalerts.app.data.remote.api

import com.healthalerts.app.data.remote.dto.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Weather API.
 */
interface WeatherApi {

    @GET("v1/weather")
    suspend fun getWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double
    ): WeatherResponse
}
