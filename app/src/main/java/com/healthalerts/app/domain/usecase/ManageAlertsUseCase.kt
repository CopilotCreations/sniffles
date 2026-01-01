package com.healthalerts.app.domain.usecase

import com.healthalerts.app.domain.model.HealthAlert
import com.healthalerts.app.domain.repository.AlertRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use cases for managing health alerts.
 */
class ManageAlertsUseCase @Inject constructor(
    private val alertRepository: AlertRepository
) {

    /**
     * Observe all active alerts.
     */
    fun observeActiveAlerts(): Flow<List<HealthAlert>> =
        alertRepository.observeActiveAlerts()

    /**
     * Observe all alerts including dismissed.
     */
    fun observeAllAlerts(): Flow<List<HealthAlert>> =
        alertRepository.observeAlerts()

    /**
     * Get all alerts.
     */
    suspend fun getAlerts(): List<HealthAlert> =
        alertRepository.getAlerts()

    /**
     * Save new alerts from risk assessment.
     */
    suspend fun saveAlerts(alerts: List<HealthAlert>) {
        alertRepository.saveAlerts(alerts)
    }

    /**
     * Dismiss an alert.
     */
    suspend fun dismissAlert(alertId: String) {
        alertRepository.dismissAlert(alertId)
    }

    /**
     * Snooze an alert.
     */
    suspend fun snoozeAlert(alertId: String, durationMinutes: Int = 60) {
        alertRepository.snoozeAlert(alertId, durationMinutes)
    }

    /**
     * Get count of active alerts.
     */
    suspend fun getActiveAlertCount(): Int =
        alertRepository.getActiveAlertCount()

    /**
     * Clear old/expired alerts.
     */
    suspend fun cleanupAlerts() {
        alertRepository.clearExpiredAlerts()
    }
}
