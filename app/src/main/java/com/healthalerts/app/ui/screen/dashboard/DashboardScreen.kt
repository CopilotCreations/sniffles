package com.healthalerts.app.ui.screen.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.healthalerts.app.domain.model.AlertCategory
import com.healthalerts.app.domain.model.RiskLevel
import com.healthalerts.app.ui.components.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onCategoryClick: (String) -> Unit,
    onAlertClick: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Dashboard") },
                actions = {
                    IconButton(
                        onClick = { viewModel.refresh() },
                        enabled = !uiState.isLoading
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading && uiState.riskAssessment == null -> {
                LoadingIndicator(
                    message = "Analyzing environmental conditions...",
                    modifier = Modifier.padding(padding)
                )
            }

            uiState.error != null && uiState.riskAssessment == null -> {
                ErrorState(
                    message = uiState.error ?: "Unknown error",
                    onRetry = { viewModel.refresh() },
                    modifier = Modifier.padding(padding)
                )
            }

            else -> {
                DashboardContent(
                    uiState = uiState,
                    onCategoryClick = onCategoryClick,
                    onAlertClick = onAlertClick,
                    onDismissAlert = { viewModel.dismissAlert(it) },
                    onSnoozeAlert = { viewModel.snoozeAlert(it) },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    uiState: DashboardUiState,
    onCategoryClick: (String) -> Unit,
    onAlertClick: (String) -> Unit,
    onDismissAlert: (String) -> Unit,
    onSnoozeAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val assessment = uiState.riskAssessment ?: return

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Offline indicator
        if (uiState.isOffline) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "📡",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "You are offline. Showing cached data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Risk indicator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Current Risk Level",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    RiskLevelIndicator(
                        riskLevel = assessment.overallRisk,
                        score = assessment.overallScore
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = assessment.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (uiState.lastUpdated != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Last updated: ${formatTime(uiState.lastUpdated)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // Active alerts
        if (uiState.activeAlerts.isNotEmpty()) {
            item {
                Text(
                    text = "Active Alerts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(uiState.activeAlerts.take(3)) { alert ->
                AlertCard(
                    alert = alert,
                    onDismiss = { onDismissAlert(alert.id) },
                    onSnooze = { onSnoozeAlert(alert.id) },
                    onClick = { onAlertClick(alert.id) }
                )
            }
        }

        // Recommendations
        if (assessment.recommendations.isNotEmpty()) {
            item {
                Text(
                    text = "Recommendations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        assessment.recommendations.take(4).forEach { recommendation ->
                            RecommendationItem(recommendation = recommendation)
                        }
                    }
                }
            }
        }

        // Environmental categories
        item {
            Text(
                text = "Environmental Conditions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Air Quality card
        item {
            val airQuality = assessment.componentScores.airQuality
            val aqData = assessment.environmentalData.airQuality
            EnvironmentalCard(
                category = AlertCategory.AIR_QUALITY,
                title = "Air Quality",
                value = if (aqData != null) "AQI ${aqData.aqi}" else "N/A",
                description = airQuality.description,
                riskLevel = airQuality.riskLevel,
                onClick = { onCategoryClick(AlertCategory.AIR_QUALITY.name) }
            )
        }

        // Pollen card
        item {
            val pollen = assessment.componentScores.pollen
            val pollenData = assessment.environmentalData.pollen
            EnvironmentalCard(
                category = AlertCategory.POLLEN,
                title = "Pollen",
                value = pollenData?.getOverallLevel()?.getDisplayName() ?: "N/A",
                description = pollen.description,
                riskLevel = pollen.riskLevel,
                onClick = { onCategoryClick(AlertCategory.POLLEN.name) }
            )
        }

        // UV Index card
        item {
            val uv = assessment.componentScores.uv
            val uvData = assessment.environmentalData.uvIndex
            EnvironmentalCard(
                category = AlertCategory.UV,
                title = "UV Index",
                value = if (uvData != null) "UV ${uvData.uvIndex.toInt()}" else "N/A",
                description = uv.description,
                riskLevel = uv.riskLevel,
                onClick = { onCategoryClick(AlertCategory.UV.name) }
            )
        }

        // Heat/Weather card
        item {
            val heat = assessment.componentScores.heat
            val weatherData = assessment.environmentalData.weather
            EnvironmentalCard(
                category = AlertCategory.HEAT,
                title = "Heat & Weather",
                value = if (weatherData != null) "${weatherData.temperature.toInt()}°C" else "N/A",
                description = heat.description,
                riskLevel = heat.riskLevel,
                onClick = { onCategoryClick(AlertCategory.HEAT.name) }
            )
        }

        // Bottom spacing
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
