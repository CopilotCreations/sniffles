package com.healthalerts.app.domain.repository

import com.healthalerts.app.domain.model.AirQualityData
import com.healthalerts.app.domain.model.EnvironmentalData
import com.healthalerts.app.domain.model.PollenData
import com.healthalerts.app.domain.model.UVIndexData
import com.healthalerts.app.domain.model.UserLocation
import com.healthalerts.app.domain.model.WeatherData
import kotlinx.coroutines.flow.Flow

/**
 * Repository for environmental data from various APIs.
 * Abstracts all external data sources behind a unified interface.
 */
interface EnvironmentalRepository {
    
    /**
     * Observe aggregated environmental data for a location.
     * Emits cached data first, then updates from network.
     */
    fun observeEnvironmentalData(location: UserLocation): Flow<EnvironmentalData>
    
    /**
     * Fetch fresh environmental data from all sources.
     */
    suspend fun fetchEnvironmentalData(location: UserLocation): Result<EnvironmentalData>
    
    /**
     * Get cached environmental data if available.
     */
    suspend fun getCachedEnvironmentalData(location: UserLocation): EnvironmentalData?
    
    /**
     * Fetch air quality data.
     */
    suspend fun fetchAirQuality(location: UserLocation): Result<AirQualityData>
    
    /**
     * Fetch pollen data.
     */
    suspend fun fetchPollenData(location: UserLocation): Result<PollenData>
    
    /**
     * Fetch weather data.
     */
    suspend fun fetchWeatherData(location: UserLocation): Result<WeatherData>
    
    /**
     * Fetch UV index data.
     */
    suspend fun fetchUVIndexData(location: UserLocation): Result<UVIndexData>
    
    /**
     * Clear all cached data.
     */
    suspend fun clearCache()
}
