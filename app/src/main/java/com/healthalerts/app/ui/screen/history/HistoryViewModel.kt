package com.healthalerts.app.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthalerts.app.domain.model.HealthAlert
import com.healthalerts.app.domain.usecase.ManageAlertsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val isLoading: Boolean = true,
    val alerts: List<HealthAlert> = emptyList()
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val manageAlertsUseCase: ManageAlertsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        observeAlerts()
    }

    private fun observeAlerts() {
        viewModelScope.launch {
            manageAlertsUseCase.observeAllAlerts().collect { alerts ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        alerts = alerts.sortedByDescending { alert -> alert.timestamp }
                    )
                }
            }
        }
    }

    fun dismissAlert(alertId: String) {
        viewModelScope.launch {
            manageAlertsUseCase.dismissAlert(alertId)
        }
    }
}
