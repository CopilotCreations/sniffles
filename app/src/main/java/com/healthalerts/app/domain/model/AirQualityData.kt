package com.healthalerts.app.domain.model

/**
 * Air quality data with pollutant concentrations.
 * Values are in standard units (μg/m³ for particles, ppb for gases).
 */
data class AirQualityData(
    val aqi: Int,                    // Overall Air Quality Index (0-500)
    val pm25: Float,                 // PM2.5 in μg/m³
    val pm10: Float,                 // PM10 in μg/m³
    val ozone: Float,                // O3 in ppb
    val nitrogenDioxide: Float,      // NO2 in ppb
    val sulfurDioxide: Float? = null, // SO2 in ppb (optional)
    val carbonMonoxide: Float? = null, // CO in ppm (optional)
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getPm25Category(): AirQualityCategory = when {
        pm25 <= 12f -> AirQualityCategory.GOOD
        pm25 <= 35.4f -> AirQualityCategory.MODERATE
        pm25 <= 55.4f -> AirQualityCategory.UNHEALTHY_SENSITIVE
        pm25 <= 150.4f -> AirQualityCategory.UNHEALTHY
        pm25 <= 250.4f -> AirQualityCategory.VERY_UNHEALTHY
        else -> AirQualityCategory.HAZARDOUS
    }

    fun getOverallCategory(): AirQualityCategory = when {
        aqi <= 50 -> AirQualityCategory.GOOD
        aqi <= 100 -> AirQualityCategory.MODERATE
        aqi <= 150 -> AirQualityCategory.UNHEALTHY_SENSITIVE
        aqi <= 200 -> AirQualityCategory.UNHEALTHY
        aqi <= 300 -> AirQualityCategory.VERY_UNHEALTHY
        else -> AirQualityCategory.HAZARDOUS
    }
}

enum class AirQualityCategory {
    GOOD,
    MODERATE,
    UNHEALTHY_SENSITIVE,
    UNHEALTHY,
    VERY_UNHEALTHY,
    HAZARDOUS;

    fun getDisplayName(): String = when (this) {
        GOOD -> "Good"
        MODERATE -> "Moderate"
        UNHEALTHY_SENSITIVE -> "Unhealthy for Sensitive Groups"
        UNHEALTHY -> "Unhealthy"
        VERY_UNHEALTHY -> "Very Unhealthy"
        HAZARDOUS -> "Hazardous"
    }
}
