package com.healthalerts.app.domain.usecase

import com.healthalerts.app.domain.engine.RiskEngine
import com.healthalerts.app.domain.model.RiskAssessment
import com.healthalerts.app.domain.model.UserContext
import com.healthalerts.app.domain.model.UserLocation
import com.healthalerts.app.domain.repository.EnvironmentalRepository
import com.healthalerts.app.domain.repository.HealthProfileRepository
import com.healthalerts.app.domain.repository.LocationRepository
import com.healthalerts.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Use case for performing risk assessment.
 * Coordinates data from multiple sources and runs the risk engine.
 */
class AssessRiskUseCase @Inject constructor(
    private val environmentalRepository: EnvironmentalRepository,
    private val healthProfileRepository: HealthProfileRepository,
    private val locationRepository: LocationRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val riskEngine: RiskEngine
) {

    /**
     * Observe continuous risk assessments for current location.
     */
    fun observeRiskAssessment(): Flow<RiskAssessment> {
        return combine(
            locationRepository.observeLocation(),
            healthProfileRepository.observeHealthProfile()
        ) { location, profile ->
            Pair(location, profile)
        }.map { (location, profile) ->
            val fuzzingEnabled = preferencesRepository.isLocationFuzzingEnabled()
            val effectiveLocation = if (fuzzingEnabled) {
                UserLocation.fuzz(location)
            } else {
                location
            }

            val environmentalData = environmentalRepository.fetchEnvironmentalData(effectiveLocation)
                .getOrNull() ?: environmentalRepository.getCachedEnvironmentalData(effectiveLocation)
                ?: throw IllegalStateException("No environmental data available")

            val userContext = locationRepository.getUserContext()

            riskEngine.assessRisk(
                environmentalData = environmentalData,
                healthProfile = profile,
                userContext = userContext
            )
        }
    }

    /**
     * Perform a one-time risk assessment.
     */
    suspend fun assessRisk(): Result<RiskAssessment> {
        return try {
            val location = locationRepository.getCurrentLocation().getOrThrow()
            val fuzzingEnabled = preferencesRepository.isLocationFuzzingEnabled()
            val effectiveLocation = if (fuzzingEnabled) {
                UserLocation.fuzz(location)
            } else {
                location
            }

            val profile = healthProfileRepository.getHealthProfile()
            val environmentalData = environmentalRepository.fetchEnvironmentalData(effectiveLocation)
                .getOrElse {
                    environmentalRepository.getCachedEnvironmentalData(effectiveLocation)
                        ?: return Result.failure(it)
                }
            val userContext = locationRepository.getUserContext()

            val assessment = riskEngine.assessRisk(
                environmentalData = environmentalData,
                healthProfile = profile,
                userContext = userContext
            )

            Result.success(assessment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Assess risk for a specific location.
     */
    suspend fun assessRiskForLocation(location: UserLocation): Result<RiskAssessment> {
        return try {
            val profile = healthProfileRepository.getHealthProfile()
            val environmentalData = environmentalRepository.fetchEnvironmentalData(location)
                .getOrThrow()

            val assessment = riskEngine.assessRisk(
                environmentalData = environmentalData,
                healthProfile = profile,
                userContext = null
            )

            Result.success(assessment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
