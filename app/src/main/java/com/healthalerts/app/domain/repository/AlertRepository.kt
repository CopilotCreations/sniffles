package com.healthalerts.app.domain.repository

import com.healthalerts.app.domain.model.HealthAlert
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing health alerts.
 */
interface AlertRepository {
    
    /**
     * Observe all alerts.
     */
    fun observeAlerts(): Flow<List<HealthAlert>>
    
    /**
     * Observe active (non-dismissed, non-expired) alerts.
     */
    fun observeActiveAlerts(): Flow<List<HealthAlert>>
    
    /**
     * Get all alerts.
     */
    suspend fun getAlerts(): List<HealthAlert>
    
    /**
     * Get an alert by ID.
     */
    suspend fun getAlertById(id: String): HealthAlert?
    
    /**
     * Save a new alert.
     */
    suspend fun saveAlert(alert: HealthAlert)
    
    /**
     * Save multiple alerts.
     */
    suspend fun saveAlerts(alerts: List<HealthAlert>)
    
    /**
     * Dismiss an alert.
     */
    suspend fun dismissAlert(alertId: String)
    
    /**
     * Snooze an alert for specified duration.
     */
    suspend fun snoozeAlert(alertId: String, durationMinutes: Int)
    
    /**
     * Get the count of unread/active alerts.
     */
    suspend fun getActiveAlertCount(): Int
    
    /**
     * Clear expired alerts.
     */
    suspend fun clearExpiredAlerts()
    
    /**
     * Delete all alerts.
     */
    suspend fun deleteAllAlerts()
}
