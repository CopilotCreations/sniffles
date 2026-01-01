package com.healthalerts.app.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthalerts.app.domain.model.*
import com.healthalerts.app.domain.usecase.AssessRiskUseCase
import com.healthalerts.app.domain.usecase.ManageAlertsUseCase
import com.healthalerts.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val riskAssessment: RiskAssessment? = null,
    val activeAlerts: List<HealthAlert> = emptyList(),
    val lastUpdated: Long? = null,
    val isOffline: Boolean = false
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val assessRiskUseCase: AssessRiskUseCase,
    private val manageAlertsUseCase: ManageAlertsUseCase,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
        observeAlerts()
    }

    private fun observeAlerts() {
        viewModelScope.launch {
            manageAlertsUseCase.observeActiveAlerts().collect { alerts ->
                _uiState.update { it.copy(activeAlerts = alerts) }
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = assessRiskUseCase.assessRisk()

            result.onSuccess { assessment ->
                // Save any generated alerts
                if (assessment.alerts.isNotEmpty()) {
                    manageAlertsUseCase.saveAlerts(assessment.alerts)
                }

                preferencesRepository.setLastSyncTime(System.currentTimeMillis())

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        riskAssessment = assessment,
                        lastUpdated = System.currentTimeMillis(),
                        isOffline = assessment.environmentalData.isFromCache
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load data"
                    )
                }
            }
        }
    }

    fun refresh() {
        loadData()
    }

    fun dismissAlert(alertId: String) {
        viewModelScope.launch {
            manageAlertsUseCase.dismissAlert(alertId)
        }
    }

    fun snoozeAlert(alertId: String) {
        viewModelScope.launch {
            manageAlertsUseCase.snoozeAlert(alertId, 60)
        }
    }
}
