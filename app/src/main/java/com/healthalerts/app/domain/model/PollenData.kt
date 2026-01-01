package com.healthalerts.app.domain.model

/**
 * Pollen data with levels for different allergen types.
 * Values are typically on a 0-12 scale (varies by data source).
 */
data class PollenData(
    val treePollen: Float,          // Tree pollen level (0-12)
    val grassPollen: Float,         // Grass pollen level (0-12)
    val weedPollen: Float,          // Weed pollen level (0-12)
    val moldSpores: Float? = null,  // Mold spore count (optional)
    val dominantPollen: String? = null, // Most prevalent pollen type
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getOverallLevel(): PollenLevel {
        val maxLevel = maxOf(treePollen, grassPollen, weedPollen)
        return when {
            maxLevel <= 2.4f -> PollenLevel.LOW
            maxLevel <= 4.8f -> PollenLevel.MODERATE
            maxLevel <= 7.2f -> PollenLevel.HIGH
            maxLevel <= 9.6f -> PollenLevel.VERY_HIGH
            else -> PollenLevel.EXTREME
        }
    }

    fun getTreeLevel(): PollenLevel = getPollenLevel(treePollen)
    fun getGrassLevel(): PollenLevel = getPollenLevel(grassPollen)
    fun getWeedLevel(): PollenLevel = getPollenLevel(weedPollen)

    private fun getPollenLevel(value: Float): PollenLevel = when {
        value <= 2.4f -> PollenLevel.LOW
        value <= 4.8f -> PollenLevel.MODERATE
        value <= 7.2f -> PollenLevel.HIGH
        value <= 9.6f -> PollenLevel.VERY_HIGH
        else -> PollenLevel.EXTREME
    }
}

enum class PollenLevel {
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
}
