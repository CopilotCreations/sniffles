package com.healthalerts.app.domain.model

/**
 * Result of the risk engine assessment.
 * Contains overall risk level, component scores, and generated alerts.
 */
data class RiskAssessment(
    val overallRisk: RiskLevel,
    val overallScore: Float,           // 0-100 normalized score
    val componentScores: ComponentScores,
    val explanation: String,
    val alerts: List<HealthAlert>,
    val recommendations: List<Recommendation>,
    val environmentalData: EnvironmentalData,
    val healthProfile: HealthProfile,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun hasAlerts(): Boolean = alerts.isNotEmpty()
    
    fun getActiveAlerts(): List<HealthAlert> = 
        alerts.filter { it.shouldShow() }
}

/**
 * Individual risk scores for each environmental category.
 */
data class ComponentScores(
    val airQuality: ComponentScore,
    val pollen: ComponentScore,
    val uv: ComponentScore,
    val heat: ComponentScore,
    val weatherChange: ComponentScore
) {
    fun getHighestScore(): ComponentScore =
        listOf(airQuality, pollen, uv, heat, weatherChange).maxByOrNull { it.score } ?: airQuality

    fun getTopContributors(count: Int = 3): List<ComponentScore> =
        listOf(airQuality, pollen, uv, heat, weatherChange)
            .filter { it.score > 0 }
            .sortedByDescending { it.score }
            .take(count)
}

/**
 * Score for a single environmental component.
 */
data class ComponentScore(
    val category: AlertCategory,
    val score: Float,                  // 0-100 normalized
    val riskLevel: RiskLevel,
    val rawValue: String?,             // Original measurement value
    val personalizedMultiplier: Float, // Adjustment from user sensitivities
    val description: String
) {
    companion object {
        fun empty(category: AlertCategory): ComponentScore = ComponentScore(
            category = category,
            score = 0f,
            riskLevel = RiskLevel.LOW,
            rawValue = null,
            personalizedMultiplier = 1f,
            description = "No data available"
        )
    }
}
