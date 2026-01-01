package com.healthalerts.app.domain.repository

import com.healthalerts.app.domain.model.UserContext
import com.healthalerts.app.domain.model.UserLocation
import kotlinx.coroutines.flow.Flow

/**
 * Repository for location services.
 */
interface LocationRepository {
    
    /**
     * Observe current location updates.
     */
    fun observeLocation(): Flow<UserLocation>
    
    /**
     * Get current location once.
     */
    suspend fun getCurrentLocation(): Result<UserLocation>
    
    /**
     * Get last known location (faster, may be stale).
     */
    suspend fun getLastKnownLocation(): UserLocation?
    
    /**
     * Get user context including movement state.
     */
    suspend fun getUserContext(): UserContext
    
    /**
     * Check if location permission is granted.
     */
    fun hasLocationPermission(): Boolean
    
    /**
     * Check if background location permission is granted.
     */
    fun hasBackgroundLocationPermission(): Boolean
}
