package com.healthalerts.app.data.local.dao

import androidx.room.*
import com.healthalerts.app.data.local.entity.HealthAlertEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthAlertDao {

    @Query("SELECT * FROM health_alerts ORDER BY timestamp DESC")
    fun observeAllAlerts(): Flow<List<HealthAlertEntity>>

    @Query("SELECT * FROM health_alerts WHERE status = 'ACTIVE' AND (expiresAt IS NULL OR expiresAt > :currentTime) AND (snoozedUntil IS NULL OR snoozedUntil < :currentTime) ORDER BY timestamp DESC")
    fun observeActiveAlerts(currentTime: Long = System.currentTimeMillis()): Flow<List<HealthAlertEntity>>

    @Query("SELECT * FROM health_alerts ORDER BY timestamp DESC")
    suspend fun getAllAlerts(): List<HealthAlertEntity>

    @Query("SELECT * FROM health_alerts WHERE id = :id")
    suspend fun getAlertById(id: String): HealthAlertEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: HealthAlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<HealthAlertEntity>)

    @Update
    suspend fun updateAlert(alert: HealthAlertEntity)

    @Query("UPDATE health_alerts SET status = 'DISMISSED' WHERE id = :id")
    suspend fun dismissAlert(id: String)

    @Query("UPDATE health_alerts SET status = 'SNOOZED', snoozedUntil = :snoozedUntil WHERE id = :id")
    suspend fun snoozeAlert(id: String, snoozedUntil: Long)

    @Query("SELECT COUNT(*) FROM health_alerts WHERE status = 'ACTIVE' AND (expiresAt IS NULL OR expiresAt > :currentTime) AND (snoozedUntil IS NULL OR snoozedUntil < :currentTime)")
    suspend fun getActiveAlertCount(currentTime: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM health_alerts WHERE expiresAt IS NOT NULL AND expiresAt < :currentTime")
    suspend fun clearExpiredAlerts(currentTime: Long = System.currentTimeMillis())

    @Query("DELETE FROM health_alerts")
    suspend fun deleteAll()

    @Query("DELETE FROM health_alerts WHERE timestamp < :olderThan")
    suspend fun deleteOlderThan(olderThan: Long)
}
