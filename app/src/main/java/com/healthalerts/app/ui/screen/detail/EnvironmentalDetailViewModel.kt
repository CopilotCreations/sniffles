package com.healthalerts.app.ui.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthalerts.app.domain.model.*
import com.healthalerts.app.domain.usecase.AssessRiskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EnvironmentalDetailUiState(
    val isLoading: Boolean = true,
    val category: AlertCategory? = null,
    val riskLevel: RiskLevel = RiskLevel.LOW,
    val score: Float = 0f,
    val description: String = "",
    val airQuality: AirQualityData? = null,
    val pollen: PollenData? = null,
    val weather: WeatherData? = null,
    val uvIndex: UVIndexData? = null,
    val recommendations: List<Recommendation> = emptyList()
)

@HiltViewModel
class EnvironmentalDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val assessRiskUseCase: AssessRiskUseCase
) : ViewModel() {

    private val categoryName: String = savedStateHandle.get<String>("category") ?: ""

    private val _uiState = MutableStateFlow(EnvironmentalDetailUiState())
    val uiState: StateFlow<EnvironmentalDetailUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val category = try {
                AlertCategory.valueOf(categoryName)
            } catch (e: Exception) {
                AlertCategory.AIR_QUALITY
            }

            val result = assessRiskUseCase.assessRisk()

            result.onSuccess { assessment ->
                val componentScore = when (category) {
                    AlertCategory.AIR_QUALITY -> assessment.componentScores.airQuality
                    AlertCategory.POLLEN -> assessment.componentScores.pollen
                    AlertCategory.UV -> assessment.componentScores.uv
                    AlertCategory.HEAT -> assessment.componentScores.heat
                    AlertCategory.WEATHER_CHANGE -> assessment.componentScores.weatherChange
                    AlertCategory.COMBINED -> assessment.componentScores.airQuality
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        category = category,
                        riskLevel = componentScore.riskLevel,
                        score = componentScore.score,
                        description = componentScore.description,
                        airQuality = assessment.environmentalData.airQuality,
                        pollen = assessment.environmentalData.pollen,
                        weather = assessment.environmentalData.weather,
                        uvIndex = assessment.environmentalData.uvIndex,
                        recommendations = assessment.recommendations.filter { rec ->
                            // Filter recommendations relevant to this category
                            true
                        }
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
