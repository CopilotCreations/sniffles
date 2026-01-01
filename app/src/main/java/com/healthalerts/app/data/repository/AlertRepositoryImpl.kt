package com.healthalerts.app.data.repository

import com.healthalerts.app.data.local.dao.HealthAlertDao
import com.healthalerts.app.data.local.entity.HealthAlertEntity
import com.healthalerts.app.domain.model.AlertStatus
import com.healthalerts.app.domain.model.HealthAlert
import com.healthalerts.app.domain.repository.AlertRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertRepositoryImpl @Inject constructor(
    private val alertDao: HealthAlertDao
) : AlertRepository {

    override fun observeAlerts(): Flow<List<HealthAlert>> {
        return alertDao.observeAllAlerts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeActiveAlerts(): Flow<List<HealthAlert>> {
        return alertDao.observeActiveAlerts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAlerts(): List<HealthAlert> {
        return alertDao.getAllAlerts().map { it.toDomain() }
    }

    override suspend fun getAlertById(id: String): HealthAlert? {
        return alertDao.getAlertById(id)?.toDomain()
    }

    override suspend fun saveAlert(alert: HealthAlert) {
        alertDao.insertAlert(HealthAlertEntity.fromDomain(alert))
    }

    override suspend fun saveAlerts(alerts: List<HealthAlert>) {
        alertDao.insertAlerts(alerts.map { HealthAlertEntity.fromDomain(it) })
    }

    override suspend fun dismissAlert(alertId: String) {
        alertDao.dismissAlert(alertId)
    }

    override suspend fun snoozeAlert(alertId: String, durationMinutes: Int) {
        val snoozedUntil = System.currentTimeMillis() + (durationMinutes * 60 * 1000L)
        alertDao.snoozeAlert(alertId, snoozedUntil)
    }

    override suspend fun getActiveAlertCount(): Int {
        return alertDao.getActiveAlertCount()
    }

    override suspend fun clearExpiredAlerts() {
        alertDao.clearExpiredAlerts()
    }

    override suspend fun deleteAllAlerts() {
        alertDao.deleteAll()
    }
}
