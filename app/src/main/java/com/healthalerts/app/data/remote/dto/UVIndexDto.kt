package com.healthalerts.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.healthalerts.app.domain.model.UVIndexData

/**
 * DTO for UV Index API response.
 */
data class UVIndexDto(
    @SerializedName("uv_index")
    val uvIndex: Float,
    
    @SerializedName("uv_max")
    val uvIndexMax: Float? = null,
    
    @SerializedName("sunrise")
    val sunriseTime: Long? = null,
    
    @SerializedName("sunset")
    val sunsetTime: Long? = null,
    
    @SerializedName("uv_peak_time")
    val peakUVTime: Long? = null,
    
    @SerializedName("timestamp")
    val timestamp: Long? = null
) {
    fun toDomain(): UVIndexData = UVIndexData(
        uvIndex = uvIndex,
        uvIndexMax = uvIndexMax,
        sunriseTime = sunriseTime,
        sunsetTime = sunsetTime,
        peakUVTime = peakUVTime,
        timestamp = timestamp ?: System.currentTimeMillis()
    )
}

data class UVIndexResponse(
    @SerializedName("status")
    val status: String,
    
    @SerializedName("data")
    val data: UVIndexDto?
)
