package com.healthalerts.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.healthalerts.app.domain.model.WeatherData

/**
 * DTO for weather API response.
 */
data class WeatherDto(
    @SerializedName("temperature")
    val temperature: Float,
    
    @SerializedName("humidity")
    val humidity: Float,
    
    @SerializedName("feels_like")
    val heatIndex: Float,
    
    @SerializedName("pressure")
    val pressure: Float,
    
    @SerializedName("pressure_change")
    val pressureChange: Float? = null,
    
    @SerializedName("wind_speed")
    val windSpeed: Float? = null,
    
    @SerializedName("visibility")
    val visibility: Float? = null,
    
    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("timestamp")
    val timestamp: Long? = null
) {
    fun toDomain(): WeatherData = WeatherData(
        temperature = temperature,
        humidity = humidity,
        heatIndex = heatIndex,
        pressure = pressure,
        pressureChange = pressureChange,
        windSpeed = windSpeed,
        visibility = visibility,
        description = description,
        timestamp = timestamp ?: System.currentTimeMillis()
    )
}

data class WeatherResponse(
    @SerializedName("status")
    val status: String,
    
    @SerializedName("data")
    val data: WeatherDto?
)
