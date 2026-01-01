package com.healthalerts.app.domain.repository

import com.healthalerts.app.domain.model.HealthProfile
import kotlinx.coroutines.flow.Flow

/**
 * Repository for user health profile data.
 * All data is stored locally with encryption.
 */
interface HealthProfileRepository {
    
    /**
     * Observe the current health profile.
     */
    fun observeHealthProfile(): Flow<HealthProfile>
    
    /**
     * Get the current health profile.
     */
    suspend fun getHealthProfile(): HealthProfile
    
    /**
     * Save or update the health profile.
     */
    suspend fun saveHealthProfile(profile: HealthProfile)
    
    /**
     * Check if user has completed onboarding.
     */
    suspend fun hasCompletedOnboarding(): Boolean
    
    /**
     * Mark onboarding as complete.
     */
    suspend fun setOnboardingComplete()
    
    /**
     * Delete all health profile data.
     */
    suspend fun deleteAllData()
}
