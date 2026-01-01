package com.healthalerts.app.domain.usecase

import com.healthalerts.app.domain.model.HealthProfile
import com.healthalerts.app.domain.model.HealthSensitivity
import com.healthalerts.app.domain.repository.HealthProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use cases for managing user health profile.
 */
class ManageProfileUseCase @Inject constructor(
    private val healthProfileRepository: HealthProfileRepository
) {

    /**
     * Observe the user's health profile.
     */
    fun observeProfile(): Flow<HealthProfile> =
        healthProfileRepository.observeHealthProfile()

    /**
     * Get the current health profile.
     */
    suspend fun getProfile(): HealthProfile =
        healthProfileRepository.getHealthProfile()

    /**
     * Save health profile.
     */
    suspend fun saveProfile(profile: HealthProfile) {
        healthProfileRepository.saveHealthProfile(profile)
    }

    /**
     * Update sensitivities.
     */
    suspend fun updateSensitivities(sensitivities: Set<HealthSensitivity>) {
        val profile = healthProfileRepository.getHealthProfile()
        val updated = profile.copy(
            sensitivities = sensitivities,
            updatedAt = System.currentTimeMillis()
        )
        healthProfileRepository.saveHealthProfile(updated)
    }

    /**
     * Add a custom trigger.
     */
    suspend fun addCustomTrigger(trigger: String) {
        val profile = healthProfileRepository.getHealthProfile()
        healthProfileRepository.saveHealthProfile(profile.withCustomTrigger(trigger))
    }

    /**
     * Remove a custom trigger.
     */
    suspend fun removeCustomTrigger(trigger: String) {
        val profile = healthProfileRepository.getHealthProfile()
        healthProfileRepository.saveHealthProfile(profile.removeCustomTrigger(trigger))
    }

    /**
     * Record user consent.
     */
    suspend fun recordConsent() {
        val profile = healthProfileRepository.getHealthProfile()
        healthProfileRepository.saveHealthProfile(profile.withConsent())
    }

    /**
     * Check if user has consented.
     */
    suspend fun hasConsented(): Boolean =
        healthProfileRepository.getHealthProfile().hasConsented

    /**
     * Check if onboarding is complete.
     */
    suspend fun hasCompletedOnboarding(): Boolean =
        healthProfileRepository.hasCompletedOnboarding()

    /**
     * Mark onboarding as complete.
     */
    suspend fun completeOnboarding() {
        healthProfileRepository.setOnboardingComplete()
    }

    /**
     * Delete all profile data.
     */
    suspend fun deleteAllData() {
        healthProfileRepository.deleteAllData()
    }
}
