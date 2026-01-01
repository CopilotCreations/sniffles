package com.healthalerts.app.domain.model

/**
 * User health sensitivity categories.
 * These flags adjust risk scoring weights for environmental factors.
 */
enum class HealthSensitivity {
    ASTHMA_RESPIRATORY,
    SEASONAL_ALLERGIES,
    MIGRAINES,
    HEAT_SENSITIVITY,
    CARDIOVASCULAR,
    PREGNANCY;

    fun getDisplayName(): String = when (this) {
        ASTHMA_RESPIRATORY -> "Asthma / Respiratory"
        SEASONAL_ALLERGIES -> "Seasonal Allergies"
        MIGRAINES -> "Migraines"
        HEAT_SENSITIVITY -> "Heat Sensitivity"
        CARDIOVASCULAR -> "Cardiovascular Sensitivity"
        PREGNANCY -> "Pregnancy"
    }

    fun getDescription(): String = when (this) {
        ASTHMA_RESPIRATORY -> "Increases sensitivity to air quality factors like PM2.5, PM10, and ozone"
        SEASONAL_ALLERGIES -> "Increases sensitivity to pollen levels (tree, grass, weed)"
        MIGRAINES -> "Increases sensitivity to atmospheric pressure changes and weather shifts"
        HEAT_SENSITIVITY -> "Increases sensitivity to heat index and temperature extremes"
        CARDIOVASCULAR -> "Increases sensitivity to air quality and heat stress"
        PREGNANCY -> "Moderate increase across all environmental factors"
    }
}

/**
 * User's complete health profile stored locally on device.
 * Contains sensitivity flags and custom triggers for personalized alerts.
 */
data class HealthProfile(
    val id: String = "default",
    val sensitivities: Set<HealthSensitivity> = emptySet(),
    val customTriggers: List<String> = emptyList(),
    val hasConsented: Boolean = false,
    val consentTimestamp: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun hasSensitivity(sensitivity: HealthSensitivity): Boolean =
        sensitivities.contains(sensitivity)

    fun withSensitivity(sensitivity: HealthSensitivity): HealthProfile =
        copy(
            sensitivities = sensitivities + sensitivity,
            updatedAt = System.currentTimeMillis()
        )

    fun withoutSensitivity(sensitivity: HealthSensitivity): HealthProfile =
        copy(
            sensitivities = sensitivities - sensitivity,
            updatedAt = System.currentTimeMillis()
        )

    fun withCustomTrigger(trigger: String): HealthProfile =
        copy(
            customTriggers = customTriggers + trigger,
            updatedAt = System.currentTimeMillis()
        )

    fun removeCustomTrigger(trigger: String): HealthProfile =
        copy(
            customTriggers = customTriggers - trigger,
            updatedAt = System.currentTimeMillis()
        )

    fun withConsent(): HealthProfile =
        copy(
            hasConsented = true,
            consentTimestamp = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
}
