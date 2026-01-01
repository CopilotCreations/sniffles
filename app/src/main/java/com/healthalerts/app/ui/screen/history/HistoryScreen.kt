package com.healthalerts.app.ui.screen.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.healthalerts.app.domain.model.AlertStatus
import com.healthalerts.app.ui.components.AlertCard
import com.healthalerts.app.ui.components.EmptyState
import com.healthalerts.app.ui.components.LoadingIndicator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onAlertClick: (String) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alert History") }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                LoadingIndicator(modifier = Modifier.padding(padding))
            }

            uiState.alerts.isEmpty() -> {
                EmptyState(
                    title = "No Alerts Yet",
                    message = "Health alerts will appear here when environmental conditions require your attention.",
                    modifier = Modifier.padding(padding)
                )
            }

            else -> {
                HistoryContent(
                    alerts = uiState.alerts,
                    onAlertClick = onAlertClick,
                    onDismissAlert = { viewModel.dismissAlert(it) },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
private fun HistoryContent(
    alerts: List<com.healthalerts.app.domain.model.HealthAlert>,
    onAlertClick: (String) -> Unit,
    onDismissAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Group alerts by date
    val groupedAlerts = alerts.groupBy { alert ->
        SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(alert.timestamp))
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        groupedAlerts.forEach { (date, alertsForDate) ->
            item {
                Text(
                    text = date,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            items(alertsForDate) { alert ->
                HistoryAlertCard(
                    alert = alert,
                    onClick = { onAlertClick(alert.id) },
                    onDismiss = { onDismissAlert(alert.id) }
                )
            }
        }
    }
}

@Composable
private fun HistoryAlertCard(
    alert: com.healthalerts.app.domain.model.HealthAlert,
    onClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val alpha = when (alert.status) {
        AlertStatus.DISMISSED -> 0.6f
        AlertStatus.EXPIRED -> 0.5f
        else -> 1f
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = alpha)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                
                if (alert.status != AlertStatus.ACTIVE) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = alert.status.name.lowercase()
                                .replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = alert.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formatDateTime(alert.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

private fun formatDateTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
