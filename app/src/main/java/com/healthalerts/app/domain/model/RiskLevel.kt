package com.healthalerts.app.domain.model

/**
 * Risk severity levels for health alerts.
 * Each level has associated color, urgency, and behavioral guidance.
 */
enum class RiskLevel {
    LOW,
    MODERATE,
    HIGH,
    SEVERE;

    fun getDisplayName(): String = when (this) {
        LOW -> "Low"
        MODERATE -> "Moderate"
        HIGH -> "High"
        SEVERE -> "Severe"
    }

    fun getDescription(): String = when (this) {
        LOW -> "Conditions are generally safe for outdoor activities."
        MODERATE -> "Some individuals may experience minor effects. Consider precautions."
        HIGH -> "Many individuals may experience effects. Limit prolonged outdoor exposure."
        SEVERE -> "Hazardous conditions. Avoid outdoor activities when possible."
    }
}
