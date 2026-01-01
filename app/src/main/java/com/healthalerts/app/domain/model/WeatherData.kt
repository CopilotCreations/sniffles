package com.healthalerts.app.domain.model

/**
 * Weather stressor data relevant to health impacts.
 * Focuses on conditions that affect health rather than general weather.
 */
data class WeatherData(
    val temperature: Float,          // Temperature in Celsius
    val humidity: Float,             // Relative humidity (0-100%)
    val heatIndex: Float,            // Feels-like temperature in Celsius
    val pressure: Float,             // Atmospheric pressure in hPa
    val pressureChange: Float? = null, // Pressure change in last 3h (hPa)
    val windSpeed: Float? = null,    // Wind speed in m/s
    val visibility: Float? = null,   // Visibility in km
    val description: String? = null, // Weather description
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getHeatCategory(): HeatCategory = when {
        heatIndex < 27f -> HeatCategory.NORMAL
        heatIndex < 32f -> HeatCategory.CAUTION
        heatIndex < 39f -> HeatCategory.EXTREME_CAUTION
        heatIndex < 51f -> HeatCategory.DANGER
        else -> HeatCategory.EXTREME_DANGER
    }

    fun hasPressureChange(): Boolean = 
        pressureChange != null && kotlin.math.abs(pressureChange) > 3f

    fun isRapidPressureDrop(): Boolean =
        pressureChange != null && pressureChange < -6f
}

enum class HeatCategory {
    NORMAL,
    CAUTION,
    EXTREME_CAUTION,
    DANGER,
    EXTREME_DANGER;

    fun getDisplayName(): String = when (this) {
        NORMAL -> "Normal"
        CAUTION -> "Caution"
        EXTREME_CAUTION -> "Extreme Caution"
        DANGER -> "Danger"
        EXTREME_DANGER -> "Extreme Danger"
    }

    fun getGuidance(): String = when (this) {
        NORMAL -> "Normal activity is safe for most people."
        CAUTION -> "Fatigue possible with prolonged exposure. Take breaks."
        EXTREME_CAUTION -> "Heat cramps and exhaustion possible. Limit outdoor activity."
        DANGER -> "Heat cramps and exhaustion likely. Avoid prolonged outdoor exposure."
        EXTREME_DANGER -> "Heat stroke highly likely. Avoid all outdoor activity."
    }
}
