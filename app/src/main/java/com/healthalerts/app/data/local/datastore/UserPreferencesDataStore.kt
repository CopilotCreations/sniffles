package com.healthalerts.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "health_alerts_preferences"
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        // Onboarding
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")

        // Privacy settings
        val LOCATION_FUZZING_ENABLED = booleanPreferencesKey("location_fuzzing_enabled")

        // Alert settings
        val ALERT_THRESHOLD = intPreferencesKey("alert_threshold")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START = intPreferencesKey("quiet_hours_start")
        val QUIET_HOURS_END = intPreferencesKey("quiet_hours_end")

        // Sync settings
        val REFRESH_INTERVAL_MINUTES = intPreferencesKey("refresh_interval_minutes")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")

        // Theme
        val THEME_MODE = intPreferencesKey("theme_mode")

        // Defaults
        const val DEFAULT_LOCATION_FUZZING = true
        const val DEFAULT_ALERT_THRESHOLD = 1  // MODERATE
        const val DEFAULT_QUIET_HOURS_ENABLED = true
        const val DEFAULT_QUIET_HOURS_START = 22  // 10 PM
        const val DEFAULT_QUIET_HOURS_END = 7     // 7 AM
        const val DEFAULT_REFRESH_INTERVAL = 30   // minutes
        const val DEFAULT_THEME_MODE = 0          // System default
    }

    // Onboarding
    fun observeOnboardingComplete(): Flow<Boolean> = observe(ONBOARDING_COMPLETE, false)
    suspend fun isOnboardingComplete(): Boolean = get(ONBOARDING_COMPLETE) ?: false
    suspend fun setOnboardingComplete(complete: Boolean) = set(ONBOARDING_COMPLETE, complete)

    // Location fuzzing
    fun observeLocationFuzzing(): Flow<Boolean> = observe(LOCATION_FUZZING_ENABLED, DEFAULT_LOCATION_FUZZING)
    suspend fun isLocationFuzzingEnabled(): Boolean = get(LOCATION_FUZZING_ENABLED) ?: DEFAULT_LOCATION_FUZZING
    suspend fun setLocationFuzzing(enabled: Boolean) = set(LOCATION_FUZZING_ENABLED, enabled)

    // Alert threshold
    fun observeAlertThreshold(): Flow<Int> = observe(ALERT_THRESHOLD, DEFAULT_ALERT_THRESHOLD)
    suspend fun getAlertThreshold(): Int = get(ALERT_THRESHOLD) ?: DEFAULT_ALERT_THRESHOLD
    suspend fun setAlertThreshold(level: Int) = set(ALERT_THRESHOLD, level)

    // Quiet hours
    fun observeQuietHoursEnabled(): Flow<Boolean> = observe(QUIET_HOURS_ENABLED, DEFAULT_QUIET_HOURS_ENABLED)
    suspend fun isQuietHoursEnabled(): Boolean = get(QUIET_HOURS_ENABLED) ?: DEFAULT_QUIET_HOURS_ENABLED
    suspend fun setQuietHoursEnabled(enabled: Boolean) = set(QUIET_HOURS_ENABLED, enabled)

    fun observeQuietHoursStart(): Flow<Int> = observe(QUIET_HOURS_START, DEFAULT_QUIET_HOURS_START)
    suspend fun getQuietHoursStart(): Int = get(QUIET_HOURS_START) ?: DEFAULT_QUIET_HOURS_START
    suspend fun setQuietHoursStart(hour: Int) = set(QUIET_HOURS_START, hour)

    fun observeQuietHoursEnd(): Flow<Int> = observe(QUIET_HOURS_END, DEFAULT_QUIET_HOURS_END)
    suspend fun getQuietHoursEnd(): Int = get(QUIET_HOURS_END) ?: DEFAULT_QUIET_HOURS_END
    suspend fun setQuietHoursEnd(hour: Int) = set(QUIET_HOURS_END, hour)

    // Refresh interval
    fun observeRefreshInterval(): Flow<Int> = observe(REFRESH_INTERVAL_MINUTES, DEFAULT_REFRESH_INTERVAL)
    suspend fun getRefreshInterval(): Int = get(REFRESH_INTERVAL_MINUTES) ?: DEFAULT_REFRESH_INTERVAL
    suspend fun setRefreshInterval(minutes: Int) = set(REFRESH_INTERVAL_MINUTES, minutes)

    // Last sync time
    suspend fun getLastSyncTime(): Long = get(LAST_SYNC_TIME) ?: 0L
    suspend fun setLastSyncTime(timestamp: Long) = set(LAST_SYNC_TIME, timestamp)

    // Theme
    fun observeThemeMode(): Flow<Int> = observe(THEME_MODE, DEFAULT_THEME_MODE)
    suspend fun getThemeMode(): Int = get(THEME_MODE) ?: DEFAULT_THEME_MODE
    suspend fun setThemeMode(mode: Int) = set(THEME_MODE, mode)

    // Clear all
    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }

    // Helper functions
    private fun <T> observe(key: Preferences.Key<T>, defaultValue: T): Flow<T> {
        return dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { preferences -> preferences[key] ?: defaultValue }
    }

    private suspend fun <T> get(key: Preferences.Key<T>): T? {
        return try {
            dataStore.data.first()[key]
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        dataStore.edit { preferences ->
            preferences[key] = value
        }
    }
}
