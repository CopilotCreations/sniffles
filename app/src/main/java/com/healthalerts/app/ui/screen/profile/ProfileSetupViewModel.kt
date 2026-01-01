package com.healthalerts.app.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthalerts.app.domain.model.HealthProfile
import com.healthalerts.app.domain.model.HealthSensitivity
import com.healthalerts.app.domain.usecase.ManageProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileSetupUiState(
    val sensitivities: Set<HealthSensitivity> = emptySet(),
    val customTriggers: List<String> = emptyList(),
    val hasConsented: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false
)

@HiltViewModel
class ProfileSetupViewModel @Inject constructor(
    private val manageProfileUseCase: ManageProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val profile = manageProfileUseCase.getProfile()
            _uiState.update {
                it.copy(
                    sensitivities = profile.sensitivities,
                    customTriggers = profile.customTriggers,
                    hasConsented = profile.hasConsented,
                    isLoading = false
                )
            }
        }
    }

    fun toggleSensitivity(sensitivity: HealthSensitivity) {
        _uiState.update { state ->
            val newSet = if (state.sensitivities.contains(sensitivity)) {
                state.sensitivities - sensitivity
            } else {
                state.sensitivities + sensitivity
            }
            state.copy(sensitivities = newSet)
        }
    }

    fun addCustomTrigger(trigger: String) {
        if (trigger.isNotBlank()) {
            _uiState.update { state ->
                state.copy(customTriggers = state.customTriggers + trigger.trim())
            }
        }
    }

    fun removeCustomTrigger(trigger: String) {
        _uiState.update { state ->
            state.copy(customTriggers = state.customTriggers - trigger)
        }
    }

    fun grantConsent() {
        _uiState.update { it.copy(hasConsented = true) }
    }

    fun saveProfile(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val currentState = _uiState.value
            val profile = HealthProfile(
                sensitivities = currentState.sensitivities,
                customTriggers = currentState.customTriggers,
                hasConsented = currentState.hasConsented,
                consentTimestamp = if (currentState.hasConsented) System.currentTimeMillis() else null
            )

            manageProfileUseCase.saveProfile(profile)
            manageProfileUseCase.completeOnboarding()

            _uiState.update { it.copy(isLoading = false, isSaved = true) }
            onComplete()
        }
    }
}
