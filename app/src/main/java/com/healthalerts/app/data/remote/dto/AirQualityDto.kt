package com.healthalerts.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.healthalerts.app.domain.model.AirQualityData

/**
 * DTO for air quality API response.
 * This structure is based on common air quality APIs like OpenAQ, IQAir, etc.
 */
data class AirQualityDto(
    @SerializedName("aqi")
    val aqi: Int,
    
    @SerializedName("pm25")
    val pm25: Float,
    
    @SerializedName("pm10")
    val pm10: Float,
    
    @SerializedName("o3")
    val ozone: Float,
    
    @SerializedName("no2")
    val nitrogenDioxide: Float,
    
    @SerializedName("so2")
    val sulfurDioxide: Float? = null,
    
    @SerializedName("co")
    val carbonMonoxide: Float? = null,
    
    @SerializedName("timestamp")
    val timestamp: Long? = null
) {
    fun toDomain(): AirQualityData = AirQualityData(
        aqi = aqi,
        pm25 = pm25,
        pm10 = pm10,
        ozone = ozone,
        nitrogenDioxide = nitrogenDioxide,
        sulfurDioxide = sulfurDioxide,
        carbonMonoxide = carbonMonoxide,
        timestamp = timestamp ?: System.currentTimeMillis()
    )
}

data class AirQualityResponse(
    @SerializedName("status")
    val status: String,
    
    @SerializedName("data")
    val data: AirQualityDto?
)
