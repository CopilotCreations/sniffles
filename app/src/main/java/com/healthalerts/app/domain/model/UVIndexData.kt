package com.healthalerts.app.domain.model

/**
 * UV Index data with sun safety recommendations.
 */
data class UVIndexData(
    val uvIndex: Float,              // UV Index (0-11+)
    val uvIndexMax: Float? = null,   // Forecasted max UV for the day
    val sunriseTime: Long? = null,   // Sunrise timestamp
    val sunsetTime: Long? = null,    // Sunset timestamp
    val peakUVTime: Long? = null,    // Time of peak UV
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getCategory(): UVCategory = when {
        uvIndex < 3f -> UVCategory.LOW
        uvIndex < 6f -> UVCategory.MODERATE
        uvIndex < 8f -> UVCategory.HIGH
        uvIndex < 11f -> UVCategory.VERY_HIGH
        else -> UVCategory.EXTREME
    }

    fun getMinutesToBurn(skinType: SkinType): Int {
        if (uvIndex <= 0) return Int.MAX_VALUE
        val baseTime = skinType.burnTimeMinutes
        return (baseTime / uvIndex).toInt().coerceAtLeast(1)
    }
}

enum class UVCategory {
    LOW,
    MODERATE,
    HIGH,
    VERY_HIGH,
    EXTREME;

    fun getDisplayName(): String = when (this) {
        LOW -> "Low"
        MODERATE -> "Moderate"
        HIGH -> "High"
        VERY_HIGH -> "Very High"
        EXTREME -> "Extreme"
    }

    fun getGuidance(): String = when (this) {
        LOW -> "Minimal sun protection needed."
        MODERATE -> "Stay in shade near midday. Wear sunscreen."
        HIGH -> "Reduce sun exposure 10am-4pm. Seek shade, cover up, use sunscreen."
        VERY_HIGH -> "Minimize sun exposure 10am-4pm. Protective measures essential."
        EXTREME -> "Avoid sun exposure. If outdoors, seek shade and wear protective clothing."
    }
}

enum class SkinType(val burnTimeMinutes: Float) {
    TYPE_1(67f),   // Very fair, always burns
    TYPE_2(100f),  // Fair, usually burns
    TYPE_3(200f),  // Medium, sometimes burns
    TYPE_4(300f),  // Olive, rarely burns
    TYPE_5(400f),  // Brown, very rarely burns
    TYPE_6(500f)   // Dark, never burns
}
