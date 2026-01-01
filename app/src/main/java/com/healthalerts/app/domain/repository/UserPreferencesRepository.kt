package com.healthalerts.app.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Repository for user preferences and settings.
 */
interface UserPreferencesRepository {
    
    /**
     * Location fuzzing enabled.
     */
    fun observeLocationFuzzing(): Flow<Boolean>
    suspend fun setLocationFuzzing(enabled: Boolean)
    suspend fun isLocationFuzzingEnabled(): Boolean
    
    /**
     * Alert threshold (minimum risk level to notify).
     */
    fun observeAlertThreshold(): Flow<Int>
    suspend fun setAlertThreshold(level: Int)
    suspend fun getAlertThreshold(): Int
    
    /**
     * Quiet hours settings.
     */
    fun observeQuietHoursEnabled(): Flow<Boolean>
    suspend fun setQuietHoursEnabled(enabled: Boolean)
    suspend fun isQuietHoursEnabled(): Boolean
    
    fun observeQuietHoursStart(): Flow<Int>
    suspend fun setQuietHoursStart(hour: Int)
    suspend fun getQuietHoursStart(): Int
    
    fun observeQuietHoursEnd(): Flow<Int>
    suspend fun setQuietHoursEnd(hour: Int)
    suspend fun getQuietHoursEnd(): Int
    
    /**
     * Data refresh interval in minutes.
     */
    fun observeRefreshInterval(): Flow<Int>
    suspend fun setRefreshInterval(minutes: Int)
    suspend fun getRefreshInterval(): Int
    
    /**
     * Last data sync timestamp.
     */
    suspend fun setLastSyncTime(timestamp: Long)
    suspend fun getLastSyncTime(): Long
    
    /**
     * Theme preference.
     */
    fun observeThemeMode(): Flow<Int>
    suspend fun setThemeMode(mode: Int)
    suspend fun getThemeMode(): Int
    
    /**
     * Clear all preferences.
     */
    suspend fun clearAll()
}
