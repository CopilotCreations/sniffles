package com.healthalerts.app.data.repository

import com.healthalerts.app.data.local.dao.EnvironmentalCacheDao
import com.healthalerts.app.data.local.entity.EnvironmentalCacheEntity
import com.healthalerts.app.data.remote.mock.MockEnvironmentalDataProvider
import com.healthalerts.app.domain.model.*
import com.healthalerts.app.domain.repository.EnvironmentalRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository implementation for environmental data.
 * Uses mock data provider for development; can be swapped with real APIs.
 */
@Singleton
class EnvironmentalRepositoryImpl @Inject constructor(
    private val cacheDao: EnvironmentalCacheDao
) : EnvironmentalRepository {

    override fun observeEnvironmentalData(location: UserLocation): Flow<EnvironmentalData> = flow {
        // First emit cached data if available
        val cached = getCachedEnvironmentalData(location)
        if (cached != null) {
            emit(cached)
        }

        // Then fetch fresh data
        val result = fetchEnvironmentalData(location)
        result.onSuccess { data ->
            emit(data)
        }
    }

    override suspend fun fetchEnvironmentalData(location: UserLocation): Result<EnvironmentalData> {
        return try {
            // Simulate network delay
            delay(300)

            // Use mock data provider (replace with real API calls in production)
            val data = MockEnvironmentalDataProvider.generateEnvironmentalData(location)

            // Cache the data
            cacheDao.insertCache(EnvironmentalCacheEntity.fromDomain(data))

            Result.success(data)
        } catch (e: Exception) {
            // Try to return cached data on error
            val cached = getCachedEnvironmentalData(location)
            if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun getCachedEnvironmentalData(location: UserLocation): EnvironmentalData? {
        return cacheDao.getCachedData()?.toDomain()
    }

    override suspend fun fetchAirQuality(location: UserLocation): Result<AirQualityData> {
        return try {
            delay(100)
            val data = MockEnvironmentalDataProvider.generateEnvironmentalData(location)
            data.airQuality?.let { Result.success(it) }
                ?: Result.failure(Exception("No air quality data available"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchPollenData(location: UserLocation): Result<PollenData> {
        return try {
            delay(100)
            val data = MockEnvironmentalDataProvider.generateEnvironmentalData(location)
            data.pollen?.let { Result.success(it) }
                ?: Result.failure(Exception("No pollen data available"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchWeatherData(location: UserLocation): Result<WeatherData> {
        return try {
            delay(100)
            val data = MockEnvironmentalDataProvider.generateEnvironmentalData(location)
            data.weather?.let { Result.success(it) }
                ?: Result.failure(Exception("No weather data available"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchUVIndexData(location: UserLocation): Result<UVIndexData> {
        return try {
            delay(100)
            val data = MockEnvironmentalDataProvider.generateEnvironmentalData(location)
            data.uvIndex?.let { Result.success(it) }
                ?: Result.failure(Exception("No UV index data available"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCache() {
        cacheDao.clearCache()
    }
}
