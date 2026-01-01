package com.healthalerts.app.ui.screen.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.healthalerts.app.domain.model.AlertCategory
import com.healthalerts.app.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnvironmentalDetailScreen(
    category: String,
    onBack: () -> Unit,
    viewModel: EnvironmentalDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(uiState.category?.getDisplayName() ?: "Details") 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.padding(padding))
        } else {
            DetailContent(
                uiState = uiState,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun DetailContent(
    uiState: EnvironmentalDetailUiState,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Risk level header
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = uiState.riskLevel.toBackgroundColor()
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    RiskLevelChip(riskLevel = uiState.riskLevel)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.description,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    RiskLevelBar(
                        riskLevel = uiState.riskLevel,
                        score = uiState.score
                    )
                }
            }
        }

        // Category-specific details
        when (uiState.category) {
            AlertCategory.AIR_QUALITY -> {
                uiState.airQuality?.let { aq ->
                    item {
                        DetailSection(title = "Air Quality Metrics") {
                            EnvironmentalMetricRow("AQI", "${aq.aqi}")
                            HorizontalDivider()
                            EnvironmentalMetricRow("PM2.5", "${aq.pm25}", "μg/m³")
                            HorizontalDivider()
                            EnvironmentalMetricRow("PM10", "${aq.pm10}", "μg/m³")
                            HorizontalDivider()
                            EnvironmentalMetricRow("Ozone (O₃)", "${aq.ozone}", "ppb")
                            HorizontalDivider()
                            EnvironmentalMetricRow("NO₂", "${aq.nitrogenDioxide}", "ppb")
                        }
                    }
                }
            }

            AlertCategory.POLLEN -> {
                uiState.pollen?.let { pollen ->
                    item {
                        DetailSection(title = "Pollen Levels") {
                            EnvironmentalMetricRow(
                                "Tree Pollen",
                                pollen.getTreeLevel().getDisplayName()
                            )
                            HorizontalDivider()
                            EnvironmentalMetricRow(
                                "Grass Pollen",
                                pollen.getGrassLevel().getDisplayName()
                            )
                            HorizontalDivider()
                            EnvironmentalMetricRow(
                                "Weed Pollen",
                                pollen.getWeedLevel().getDisplayName()
                            )
                            pollen.dominantPollen?.let { dominant ->
                                HorizontalDivider()
                                EnvironmentalMetricRow("Dominant", dominant)
                            }
                        }
                    }
                }
            }

            AlertCategory.UV -> {
                uiState.uvIndex?.let { uv ->
                    item {
                        DetailSection(title = "UV Index Details") {
                            EnvironmentalMetricRow("Current UV", "${uv.uvIndex}")
                            HorizontalDivider()
                            uv.uvIndexMax?.let { max ->
                                EnvironmentalMetricRow("Today's Max", "$max")
                                HorizontalDivider()
                            }
                            EnvironmentalMetricRow("Category", uv.getCategory().getDisplayName())
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Sun Safety",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = uv.getCategory().getGuidance(),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            AlertCategory.HEAT, AlertCategory.WEATHER_CHANGE -> {
                uiState.weather?.let { weather ->
                    item {
                        DetailSection(title = "Weather Conditions") {
                            EnvironmentalMetricRow("Temperature", "${weather.temperature.toInt()}", "°C")
                            HorizontalDivider()
                            EnvironmentalMetricRow("Feels Like", "${weather.heatIndex.toInt()}", "°C")
                            HorizontalDivider()
                            EnvironmentalMetricRow("Humidity", "${weather.humidity.toInt()}", "%")
                            HorizontalDivider()
                            EnvironmentalMetricRow("Pressure", "${weather.pressure.toInt()}", "hPa")
                            weather.pressureChange?.let { change ->
                                HorizontalDivider()
                                val changeStr = if (change >= 0) "+${"%.1f".format(change)}" else "${"%.1f".format(change)}"
                                EnvironmentalMetricRow("Pressure Change", changeStr, "hPa")
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Heat Safety",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = weather.getHeatCategory().getGuidance(),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            else -> {}
        }

        // Recommendations
        if (uiState.recommendations.isNotEmpty()) {
            item {
                DetailSection(title = "Recommendations") {
                    uiState.recommendations.forEach { recommendation ->
                        RecommendationItem(recommendation = recommendation)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}
