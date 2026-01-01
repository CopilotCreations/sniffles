package com.healthalerts.app.data.repository

import com.healthalerts.app.data.local.datastore.UserPreferencesDataStore
import com.healthalerts.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : UserPreferencesRepository {

    override fun observeLocationFuzzing(): Flow<Boolean> =
        dataStore.observeLocationFuzzing()

    override suspend fun setLocationFuzzing(enabled: Boolean) =
        dataStore.setLocationFuzzing(enabled)

    override suspend fun isLocationFuzzingEnabled(): Boolean =
        dataStore.isLocationFuzzingEnabled()

    override fun observeAlertThreshold(): Flow<Int> =
        dataStore.observeAlertThreshold()

    override suspend fun setAlertThreshold(level: Int) =
        dataStore.setAlertThreshold(level)

    override suspend fun getAlertThreshold(): Int =
        dataStore.getAlertThreshold()

    override fun observeQuietHoursEnabled(): Flow<Boolean> =
        dataStore.observeQuietHoursEnabled()

    override suspend fun setQuietHoursEnabled(enabled: Boolean) =
        dataStore.setQuietHoursEnabled(enabled)

    override suspend fun isQuietHoursEnabled(): Boolean =
        dataStore.isQuietHoursEnabled()

    override fun observeQuietHoursStart(): Flow<Int> =
        dataStore.observeQuietHoursStart()

    override suspend fun setQuietHoursStart(hour: Int) =
        dataStore.setQuietHoursStart(hour)

    override suspend fun getQuietHoursStart(): Int =
        dataStore.getQuietHoursStart()

    override fun observeQuietHoursEnd(): Flow<Int> =
        dataStore.observeQuietHoursEnd()

    override suspend fun setQuietHoursEnd(hour: Int) =
        dataStore.setQuietHoursEnd(hour)

    override suspend fun getQuietHoursEnd(): Int =
        dataStore.getQuietHoursEnd()

    override fun observeRefreshInterval(): Flow<Int> =
        dataStore.observeRefreshInterval()

    override suspend fun setRefreshInterval(minutes: Int) =
        dataStore.setRefreshInterval(minutes)

    override suspend fun getRefreshInterval(): Int =
        dataStore.getRefreshInterval()

    override suspend fun setLastSyncTime(timestamp: Long) =
        dataStore.setLastSyncTime(timestamp)

    override suspend fun getLastSyncTime(): Long =
        dataStore.getLastSyncTime()

    override fun observeThemeMode(): Flow<Int> =
        dataStore.observeThemeMode()

    override suspend fun setThemeMode(mode: Int) =
        dataStore.setThemeMode(mode)

    override suspend fun getThemeMode(): Int =
        dataStore.getThemeMode()

    override suspend fun clearAll() =
        dataStore.clearAll()
}
