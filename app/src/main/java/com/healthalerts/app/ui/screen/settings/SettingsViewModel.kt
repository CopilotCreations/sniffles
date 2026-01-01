package com.healthalerts.app.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthalerts.app.domain.repository.AlertRepository
import com.healthalerts.app.domain.repository.EnvironmentalRepository
import com.healthalerts.app.domain.repository.HealthProfileRepository
import com.healthalerts.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val locationFuzzingEnabled: Boolean = true,
    val alertThreshold: Int = 1,
    val quietHoursEnabled: Boolean = true,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7,
    val refreshInterval: Int = 30,
    val themeMode: Int = 0,
    val appVersion: String = "1.0.0"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val healthProfileRepository: HealthProfileRepository,
    private val alertRepository: AlertRepository,
    private val environmentalRepository: EnvironmentalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                preferencesRepository.observeLocationFuzzing(),
                preferencesRepository.observeAlertThreshold(),
                preferencesRepository.observeQuietHoursEnabled(),
                preferencesRepository.observeQuietHoursStart(),
                preferencesRepository.observeQuietHoursEnd()
            ) { fuzzing, threshold, quietEnabled, quietStart, quietEnd ->
                _uiState.update {
                    it.copy(
                        locationFuzzingEnabled = fuzzing,
                        alertThreshold = threshold,
                        quietHoursEnabled = quietEnabled,
                        quietHoursStart = quietStart,
                        quietHoursEnd = quietEnd
                    )
                }
            }.collect()
        }

        viewModelScope.launch {
            combine(
                preferencesRepository.observeRefreshInterval(),
                preferencesRepository.observeThemeMode()
            ) { refresh, theme ->
                _uiState.update {
                    it.copy(
                        refreshInterval = refresh,
                        themeMode = theme
                    )
                }
            }.collect()
        }
    }

    fun setLocationFuzzing(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setLocationFuzzing(enabled)
        }
    }

    fun setAlertThreshold(level: Int) {
        viewModelScope.launch {
            preferencesRepository.setAlertThreshold(level)
        }
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setQuietHoursEnabled(enabled)
        }
    }

    fun setQuietHoursStart(hour: Int) {
        viewModelScope.launch {
            preferencesRepository.setQuietHoursStart(hour)
        }
    }

    fun setQuietHoursEnd(hour: Int) {
        viewModelScope.launch {
            preferencesRepository.setQuietHoursEnd(hour)
        }
    }

    fun setRefreshInterval(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setRefreshInterval(minutes)
        }
    }

    fun setThemeMode(mode: Int) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            healthProfileRepository.deleteAllData()
            alertRepository.deleteAllAlerts()
            environmentalRepository.clearCache()
            preferencesRepository.clearAll()
            onComplete()
        }
    }
}
