package com.healthalerts.app.domain.engine

import com.healthalerts.app.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Personalized Exposure Risk Score (PERS) Engine.
 * 
 * Calculates personalized risk levels by combining:
 * - Environmental data (air quality, pollen, UV, weather)
 * - User health sensitivities
 * - Time of day and context
 * 
 * This is a rule-based engine that converts environmental measurements
 * into actionable health risk assessments.
 */
@Singleton
class RiskEngine @Inject constructor() {

    companion object {
        // Base thresholds for risk levels (before personalization)
        private const val LOW_THRESHOLD = 25f
        private const val MODERATE_THRESHOLD = 50f
        private const val HIGH_THRESHOLD = 75f
        
        // Sensitivity multipliers - how much user sensitivities increase risk
        private val SENSITIVITY_WEIGHTS = mapOf(
            HealthSensitivity.ASTHMA_RESPIRATORY to mapOf(
                AlertCategory.AIR_QUALITY to 1.8f,
                AlertCategory.POLLEN to 1.3f,
                AlertCategory.HEAT to 1.2f
            ),
            HealthSensitivity.SEASONAL_ALLERGIES to mapOf(
                AlertCategory.POLLEN to 2.0f,
                AlertCategory.AIR_QUALITY to 1.2f
            ),
            HealthSensitivity.MIGRAINES to mapOf(
                AlertCategory.WEATHER_CHANGE to 2.0f,
                AlertCategory.HEAT to 1.3f
            ),
            HealthSensitivity.HEAT_SENSITIVITY to mapOf(
                AlertCategory.HEAT to 1.8f,
                AlertCategory.UV to 1.4f
            ),
            HealthSensitivity.CARDIOVASCULAR to mapOf(
                AlertCategory.AIR_QUALITY to 1.5f,
                AlertCategory.HEAT to 1.6f
            ),
            HealthSensitivity.PREGNANCY to mapOf(
                AlertCategory.AIR_QUALITY to 1.4f,
                AlertCategory.POLLEN to 1.2f,
                AlertCategory.HEAT to 1.4f,
                AlertCategory.UV to 1.3f
            )
        )
    }

    /**
     * Perform a complete risk assessment.
     */
    fun assessRisk(
        environmentalData: EnvironmentalData,
        healthProfile: HealthProfile,
        userContext: UserContext? = null
    ): RiskAssessment {
        // Calculate component scores with personalization
        val airQualityScore = calculateAirQualityScore(
            environmentalData.airQuality,
            healthProfile,
            userContext
        )
        val pollenScore = calculatePollenScore(
            environmentalData.pollen,
            healthProfile,
            userContext
        )
        val uvScore = calculateUVScore(
            environmentalData.uvIndex,
            healthProfile,
            userContext
        )
        val heatScore = calculateHeatScore(
            environmentalData.weather,
            healthProfile,
            userContext
        )
        val weatherChangeScore = calculateWeatherChangeScore(
            environmentalData.weather,
            healthProfile,
            userContext
        )

        val componentScores = ComponentScores(
            airQuality = airQualityScore,
            pollen = pollenScore,
            uv = uvScore,
            heat = heatScore,
            weatherChange = weatherChangeScore
        )

        // Calculate overall risk (weighted average with max influence)
        val overallScore = calculateOverallScore(componentScores)
        val overallRisk = scoreToRiskLevel(overallScore)

        // Generate alerts for elevated risks
        val alerts = generateAlerts(componentScores, healthProfile, environmentalData)

        // Generate recommendations based on all factors
        val recommendations = generateRecommendations(componentScores, overallRisk, healthProfile)

        // Build explanation
        val explanation = buildExplanation(componentScores, healthProfile, overallRisk)

        return RiskAssessment(
            overallRisk = overallRisk,
            overallScore = overallScore,
            componentScores = componentScores,
            explanation = explanation,
            alerts = alerts,
            recommendations = recommendations,
            environmentalData = environmentalData,
            healthProfile = healthProfile
        )
    }

    /**
     * Calculate air quality risk score.
     */
    private fun calculateAirQualityScore(
        airQuality: AirQualityData?,
        profile: HealthProfile,
        context: UserContext?
    ): ComponentScore {
        if (airQuality == null) return ComponentScore.empty(AlertCategory.AIR_QUALITY)

        // Base score from AQI (normalized to 0-100)
        var score = (airQuality.aqi / 5f).coerceIn(0f, 100f)

        // Extra weight for PM2.5 if elevated
        if (airQuality.pm25 > 35f) {
            score = maxOf(score, (airQuality.pm25 / 1.5f).coerceIn(0f, 100f))
        }

        // Apply personalization multiplier
        val multiplier = getPersonalizedMultiplier(profile, AlertCategory.AIR_QUALITY)
        val personalizedScore = (score * multiplier).coerceIn(0f, 100f)

        // Indoor/outdoor adjustment
        val finalScore = if (context?.likelyIndoors == true) {
            personalizedScore * 0.6f  // Reduced risk if indoors
        } else {
            personalizedScore
        }

        return ComponentScore(
            category = AlertCategory.AIR_QUALITY,
            score = finalScore,
            riskLevel = scoreToRiskLevel(finalScore),
            rawValue = "AQI ${airQuality.aqi}, PM2.5 ${airQuality.pm25}μg/m³",
            personalizedMultiplier = multiplier,
            description = airQuality.getOverallCategory().getDisplayName()
        )
    }

    /**
     * Calculate pollen risk score.
     */
    private fun calculatePollenScore(
        pollen: PollenData?,
        profile: HealthProfile,
        context: UserContext?
    ): ComponentScore {
        if (pollen == null) return ComponentScore.empty(AlertCategory.POLLEN)

        // Base score from highest pollen level (normalized to 0-100)
        val maxPollen = maxOf(pollen.treePollen, pollen.grassPollen, pollen.weedPollen)
        var score = (maxPollen / 12f * 100f).coerceIn(0f, 100f)

        // Time of day adjustment (pollen usually higher in morning/evening)
        val timeMultiplier = when (context?.timeOfDay) {
            TimeOfDay.MORNING -> 1.2f
            TimeOfDay.EVENING -> 1.1f
            else -> 1.0f
        }
        score *= timeMultiplier

        // Apply personalization
        val multiplier = getPersonalizedMultiplier(profile, AlertCategory.POLLEN)
        val personalizedScore = (score * multiplier).coerceIn(0f, 100f)

        // Indoor adjustment
        val finalScore = if (context?.likelyIndoors == true) {
            personalizedScore * 0.3f  // Significant reduction indoors
        } else {
            personalizedScore
        }

        return ComponentScore(
            category = AlertCategory.POLLEN,
            score = finalScore,
            riskLevel = scoreToRiskLevel(finalScore),
            rawValue = "Tree: ${pollen.treePollen}, Grass: ${pollen.grassPollen}, Weed: ${pollen.weedPollen}",
            personalizedMultiplier = multiplier,
            description = pollen.getOverallLevel().getDisplayName()
        )
    }

    /**
     * Calculate UV risk score.
     */
    private fun calculateUVScore(
        uvIndex: UVIndexData?,
        profile: HealthProfile,
        context: UserContext?
    ): ComponentScore {
        if (uvIndex == null) return ComponentScore.empty(AlertCategory.UV)

        // Base score from UV index (normalized to 0-100)
        var score = (uvIndex.uvIndex / 11f * 100f).coerceIn(0f, 100f)

        // Time of day - UV highest at midday
        val timeMultiplier = when (context?.timeOfDay) {
            TimeOfDay.AFTERNOON -> 1.3f
            TimeOfDay.MORNING -> 1.1f
            TimeOfDay.EVENING -> 0.5f
            TimeOfDay.NIGHT -> 0.1f
            null -> 1.0f
        }
        score *= timeMultiplier

        // Apply personalization
        val multiplier = getPersonalizedMultiplier(profile, AlertCategory.UV)
        val personalizedScore = (score * multiplier).coerceIn(0f, 100f)

        // Indoor adjustment - UV nearly zero indoors
        val finalScore = if (context?.likelyIndoors == true) {
            personalizedScore * 0.1f
        } else {
            personalizedScore
        }

        return ComponentScore(
            category = AlertCategory.UV,
            score = finalScore,
            riskLevel = scoreToRiskLevel(finalScore),
            rawValue = "UV Index ${uvIndex.uvIndex}",
            personalizedMultiplier = multiplier,
            description = uvIndex.getCategory().getDisplayName()
        )
    }

    /**
     * Calculate heat risk score.
     */
    private fun calculateHeatScore(
        weather: WeatherData?,
        profile: HealthProfile,
        context: UserContext?
    ): ComponentScore {
        if (weather == null) return ComponentScore.empty(AlertCategory.HEAT)

        // Base score from heat index
        val heatCategory = weather.getHeatCategory()
        var score = when (heatCategory) {
            HeatCategory.NORMAL -> 0f
            HeatCategory.CAUTION -> 30f
            HeatCategory.EXTREME_CAUTION -> 55f
            HeatCategory.DANGER -> 80f
            HeatCategory.EXTREME_DANGER -> 100f
        }

        // Additional score for high humidity
        if (weather.humidity > 70f) {
            score += (weather.humidity - 70f) * 0.3f
        }

        // Activity level adjustment
        val activityMultiplier = when (context?.movementState) {
            MovementState.RUNNING -> 1.5f
            MovementState.CYCLING -> 1.3f
            MovementState.WALKING -> 1.1f
            else -> 1.0f
        }
        score *= activityMultiplier

        // Apply personalization
        val multiplier = getPersonalizedMultiplier(profile, AlertCategory.HEAT)
        val personalizedScore = (score * multiplier).coerceIn(0f, 100f)

        // Indoor adjustment
        val finalScore = if (context?.likelyIndoors == true) {
            personalizedScore * 0.4f
        } else {
            personalizedScore
        }

        return ComponentScore(
            category = AlertCategory.HEAT,
            score = finalScore,
            riskLevel = scoreToRiskLevel(finalScore),
            rawValue = "${weather.heatIndex}°C feels like",
            personalizedMultiplier = multiplier,
            description = heatCategory.getDisplayName()
        )
    }

    /**
     * Calculate weather change risk score (pressure changes for migraines).
     */
    private fun calculateWeatherChangeScore(
        weather: WeatherData?,
        profile: HealthProfile,
        context: UserContext?
    ): ComponentScore {
        if (weather == null) return ComponentScore.empty(AlertCategory.WEATHER_CHANGE)

        // Base score from pressure change
        val pressureChange = weather.pressureChange ?: 0f
        var score = (kotlin.math.abs(pressureChange) * 8f).coerceIn(0f, 100f)

        // Rapid drops are more significant
        if (weather.isRapidPressureDrop()) {
            score *= 1.5f
        }

        // Apply personalization
        val multiplier = getPersonalizedMultiplier(profile, AlertCategory.WEATHER_CHANGE)
        val personalizedScore = (score * multiplier).coerceIn(0f, 100f)

        val description = when {
            weather.isRapidPressureDrop() -> "Rapid pressure drop"
            weather.hasPressureChange() -> "Pressure changing"
            else -> "Stable"
        }

        return ComponentScore(
            category = AlertCategory.WEATHER_CHANGE,
            score = personalizedScore,
            riskLevel = scoreToRiskLevel(personalizedScore),
            rawValue = "${weather.pressure}hPa (${pressureChange:+.1f})",
            personalizedMultiplier = multiplier,
            description = description
        )
    }

    /**
     * Get personalized multiplier based on user sensitivities.
     */
    private fun getPersonalizedMultiplier(
        profile: HealthProfile,
        category: AlertCategory
    ): Float {
        var multiplier = 1.0f

        for (sensitivity in profile.sensitivities) {
            val weights = SENSITIVITY_WEIGHTS[sensitivity] ?: continue
            val weight = weights[category] ?: 1.0f
            multiplier = maxOf(multiplier, weight)
        }

        return multiplier
    }

    /**
     * Calculate overall score from component scores.
     */
    private fun calculateOverallScore(scores: ComponentScores): Float {
        val allScores = listOf(
            scores.airQuality.score,
            scores.pollen.score,
            scores.uv.score,
            scores.heat.score,
            scores.weatherChange.score
        )

        // Use combination of max and weighted average
        // Max has 60% influence, average has 40%
        val maxScore = allScores.maxOrNull() ?: 0f
        val avgScore = allScores.average().toFloat()

        return (maxScore * 0.6f + avgScore * 0.4f).coerceIn(0f, 100f)
    }

    /**
     * Convert numeric score to risk level.
     */
    private fun scoreToRiskLevel(score: Float): RiskLevel = when {
        score < LOW_THRESHOLD -> RiskLevel.LOW
        score < MODERATE_THRESHOLD -> RiskLevel.MODERATE
        score < HIGH_THRESHOLD -> RiskLevel.HIGH
        else -> RiskLevel.SEVERE
    }

    /**
     * Generate alerts for elevated risk components.
     */
    private fun generateAlerts(
        scores: ComponentScores,
        profile: HealthProfile,
        data: EnvironmentalData
    ): List<HealthAlert> {
        val alerts = mutableListOf<HealthAlert>()

        // Generate alert for each component above moderate threshold
        val componentList = listOf(
            scores.airQuality,
            scores.pollen,
            scores.uv,
            scores.heat,
            scores.weatherChange
        )

        for (component in componentList) {
            if (component.riskLevel >= RiskLevel.MODERATE) {
                alerts.add(createAlertForComponent(component, profile, data))
            }
        }

        return alerts.sortedByDescending { it.riskLevel.ordinal }
    }

    private fun createAlertForComponent(
        component: ComponentScore,
        profile: HealthProfile,
        data: EnvironmentalData
    ): HealthAlert {
        val title = when (component.category) {
            AlertCategory.AIR_QUALITY -> "Air Quality Alert"
            AlertCategory.POLLEN -> "Pollen Alert"
            AlertCategory.UV -> "UV Exposure Alert"
            AlertCategory.HEAT -> "Heat Alert"
            AlertCategory.WEATHER_CHANGE -> "Weather Change Alert"
            AlertCategory.COMBINED -> "Environmental Alert"
        }

        val message = when (component.category) {
            AlertCategory.AIR_QUALITY -> "Air quality is ${component.description.lowercase()}. ${component.rawValue}"
            AlertCategory.POLLEN -> "Pollen levels are ${component.description.lowercase()}. ${component.rawValue}"
            AlertCategory.UV -> "UV index is ${component.description.lowercase()}. ${component.rawValue}"
            AlertCategory.HEAT -> "Heat conditions: ${component.description}. ${component.rawValue}"
            AlertCategory.WEATHER_CHANGE -> "${component.description}. ${component.rawValue}"
            AlertCategory.COMBINED -> "Multiple environmental factors elevated"
        }

        val explanation = buildComponentExplanation(component, profile)
        val recommendations = getRecommendationsForCategory(component.category, component.riskLevel)

        val triggerFactors = listOf(
            TriggerFactor(
                name = component.category.getDisplayName(),
                currentValue = component.rawValue ?: "Unknown",
                threshold = "Personalized threshold",
                contribution = component.score / 100f
            )
        )

        return HealthAlert(
            riskLevel = component.riskLevel,
            title = title,
            message = message,
            explanation = explanation,
            recommendations = recommendations,
            category = component.category,
            confidence = 0.85f,
            triggerFactors = triggerFactors,
            expiresAt = System.currentTimeMillis() + 4 * 60 * 60 * 1000  // 4 hours
        )
    }

    private fun buildComponentExplanation(
        component: ComponentScore,
        profile: HealthProfile
    ): String {
        val sensitivity = profile.sensitivities.firstOrNull { sensitivity ->
            val weights = SENSITIVITY_WEIGHTS[sensitivity] ?: return@firstOrNull false
            (weights[component.category] ?: 1f) > 1f
        }

        return if (sensitivity != null && component.personalizedMultiplier > 1f) {
            "Based on your ${sensitivity.getDisplayName().lowercase()} sensitivity, " +
                    "this ${component.category.getDisplayName().lowercase()} level is elevated for you."
        } else {
            "Current ${component.category.getDisplayName().lowercase()} conditions " +
                    "are at a ${component.riskLevel.getDisplayName().lowercase()} level."
        }
    }

    /**
     * Generate recommendations based on risk assessment.
     */
    private fun generateRecommendations(
        scores: ComponentScores,
        overallRisk: RiskLevel,
        profile: HealthProfile
    ): List<Recommendation> {
        val recommendations = mutableSetOf<Recommendation>()

        // Add recommendations based on each elevated component
        if (scores.airQuality.riskLevel >= RiskLevel.MODERATE) {
            recommendations.addAll(
                getRecommendationsForCategory(AlertCategory.AIR_QUALITY, scores.airQuality.riskLevel)
            )
        }
        if (scores.pollen.riskLevel >= RiskLevel.MODERATE) {
            recommendations.addAll(
                getRecommendationsForCategory(AlertCategory.POLLEN, scores.pollen.riskLevel)
            )
        }
        if (scores.uv.riskLevel >= RiskLevel.MODERATE) {
            recommendations.addAll(
                getRecommendationsForCategory(AlertCategory.UV, scores.uv.riskLevel)
            )
        }
        if (scores.heat.riskLevel >= RiskLevel.MODERATE) {
            recommendations.addAll(
                getRecommendationsForCategory(AlertCategory.HEAT, scores.heat.riskLevel)
            )
        }

        // Add medication reminder if user has relevant sensitivities
        if (overallRisk >= RiskLevel.MODERATE) {
            if (profile.hasSensitivity(HealthSensitivity.ASTHMA_RESPIRATORY) ||
                profile.hasSensitivity(HealthSensitivity.SEASONAL_ALLERGIES)
            ) {
                recommendations.add(Recommendation.TAKE_MEDICATION)
            }
        }

        return recommendations.sortedBy { it.priority }
    }

    private fun getRecommendationsForCategory(
        category: AlertCategory,
        riskLevel: RiskLevel
    ): List<Recommendation> {
        return when (category) {
            AlertCategory.AIR_QUALITY -> when (riskLevel) {
                RiskLevel.MODERATE -> listOf(Recommendation.LIMIT_EXERTION)
                RiskLevel.HIGH -> listOf(
                    Recommendation.LIMIT_EXERTION,
                    Recommendation.CLOSE_WINDOWS
                )
                RiskLevel.SEVERE -> listOf(
                    Recommendation.DELAY_OUTDOOR,
                    Recommendation.WEAR_MASK,
                    Recommendation.CLOSE_WINDOWS
                )
                else -> emptyList()
            }
            AlertCategory.POLLEN -> when (riskLevel) {
                RiskLevel.MODERATE -> listOf(Recommendation.CLOSE_WINDOWS)
                RiskLevel.HIGH -> listOf(
                    Recommendation.CLOSE_WINDOWS,
                    Recommendation.LIMIT_EXERTION
                )
                RiskLevel.SEVERE -> listOf(
                    Recommendation.DELAY_OUTDOOR,
                    Recommendation.CLOSE_WINDOWS,
                    Recommendation.WEAR_MASK
                )
                else -> emptyList()
            }
            AlertCategory.UV -> when (riskLevel) {
                RiskLevel.MODERATE -> listOf(Recommendation.APPLY_SUNSCREEN)
                RiskLevel.HIGH -> listOf(
                    Recommendation.APPLY_SUNSCREEN,
                    Recommendation.SEEK_SHADE
                )
                RiskLevel.SEVERE -> listOf(
                    Recommendation.DELAY_OUTDOOR,
                    Recommendation.APPLY_SUNSCREEN,
                    Recommendation.SEEK_SHADE
                )
                else -> emptyList()
            }
            AlertCategory.HEAT -> when (riskLevel) {
                RiskLevel.MODERATE -> listOf(Recommendation.STAY_HYDRATED)
                RiskLevel.HIGH -> listOf(
                    Recommendation.STAY_HYDRATED,
                    Recommendation.LIMIT_EXERTION,
                    Recommendation.SEEK_SHADE
                )
                RiskLevel.SEVERE -> listOf(
                    Recommendation.DELAY_OUTDOOR,
                    Recommendation.STAY_HYDRATED,
                    Recommendation.SEEK_SHADE
                )
                else -> emptyList()
            }
            AlertCategory.WEATHER_CHANGE -> when (riskLevel) {
                RiskLevel.MODERATE, RiskLevel.HIGH, RiskLevel.SEVERE -> listOf(
                    Recommendation.MONITOR_SYMPTOMS
                )
                else -> emptyList()
            }
            AlertCategory.COMBINED -> listOf(
                Recommendation.MONITOR_SYMPTOMS,
                Recommendation.LIMIT_EXERTION
            )
        }
    }

    /**
     * Build a human-readable explanation of the risk assessment.
     */
    private fun buildExplanation(
        scores: ComponentScores,
        profile: HealthProfile,
        overallRisk: RiskLevel
    ): String {
        val topContributors = scores.getTopContributors(2)

        if (topContributors.isEmpty()) {
            return "Environmental conditions are generally favorable."
        }

        val contributorText = topContributors.joinToString(" and ") { 
            it.category.getDisplayName().lowercase()
        }

        val baseExplanation = "Your risk is ${overallRisk.getDisplayName().lowercase()} " +
                "primarily due to $contributorText."

        val sensitivityNote = if (profile.sensitivities.isNotEmpty()) {
            val affected = profile.sensitivities.filter { sensitivity ->
                topContributors.any { component ->
                    (SENSITIVITY_WEIGHTS[sensitivity]?.get(component.category) ?: 1f) > 1f
                }
            }
            if (affected.isNotEmpty()) {
                " Your ${affected.first().getDisplayName().lowercase()} sensitivity increases your risk."
            } else ""
        } else ""

        return baseExplanation + sensitivityNote
    }
}
