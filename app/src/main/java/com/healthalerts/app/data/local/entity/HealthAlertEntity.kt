package com.healthalerts.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.healthalerts.app.domain.model.*

@Entity(tableName = "health_alerts")
data class HealthAlertEntity(
    @PrimaryKey
    val id: String,
    val riskLevel: String,
    val title: String,
    val message: String,
    val explanation: String,
    val recommendationsJson: String,
    val category: String,
    val confidence: Float,
    val triggerFactorsJson: String,
    val timestamp: Long,
    val expiresAt: Long?,
    val status: String,
    val snoozedUntil: Long?
) {
    fun toDomain(): HealthAlert {
        val gson = Gson()
        val recommendations: List<Recommendation> = try {
            gson.fromJson(recommendationsJson, object : TypeToken<List<Recommendation>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }
        val triggerFactors: List<TriggerFactor> = try {
            gson.fromJson(triggerFactorsJson, object : TypeToken<List<TriggerFactor>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }

        return HealthAlert(
            id = id,
            riskLevel = RiskLevel.valueOf(riskLevel),
            title = title,
            message = message,
            explanation = explanation,
            recommendations = recommendations,
            category = AlertCategory.valueOf(category),
            confidence = confidence,
            triggerFactors = triggerFactors,
            timestamp = timestamp,
            expiresAt = expiresAt,
            status = AlertStatus.valueOf(status),
            snoozedUntil = snoozedUntil
        )
    }

    companion object {
        fun fromDomain(alert: HealthAlert): HealthAlertEntity {
            val gson = Gson()
            return HealthAlertEntity(
                id = alert.id,
                riskLevel = alert.riskLevel.name,
                title = alert.title,
                message = alert.message,
                explanation = alert.explanation,
                recommendationsJson = gson.toJson(alert.recommendations),
                category = alert.category.name,
                confidence = alert.confidence,
                triggerFactorsJson = gson.toJson(alert.triggerFactors),
                timestamp = alert.timestamp,
                expiresAt = alert.expiresAt,
                status = alert.status.name,
                snoozedUntil = alert.snoozedUntil
            )
        }
    }
}
