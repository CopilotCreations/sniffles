package com.healthalerts.app.ui.screen.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.healthalerts.app.domain.model.HealthSensitivity
import com.healthalerts.app.ui.components.LoadingIndicator
import com.healthalerts.app.ui.components.SensitivityChip
import com.google.accompanist.flowlayout.FlowRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    onComplete: () -> Unit,
    onBack: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showConsentDialog by remember { mutableStateOf(false) }
    var customTriggerText by remember { mutableStateOf("") }

    if (uiState.isLoading) {
        LoadingIndicator()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "Your Health Sensitivities",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Select any conditions that apply to you. This helps personalize your alerts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Sensitivity options
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HealthSensitivity.entries.forEach { sensitivity ->
                        SensitivityChip(
                            sensitivity = sensitivity,
                            isSelected = uiState.sensitivities.contains(sensitivity),
                            onToggle = { viewModel.toggleSensitivity(sensitivity) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Custom triggers section
            item {
                Column {
                    Text(
                        text = "Custom Triggers",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add any other triggers you want to track",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customTriggerText,
                        onValueChange = { customTriggerText = it },
                        placeholder = { Text("e.g., Dust, Mold") },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    viewModel.addCustomTrigger(customTriggerText)
                                    customTriggerText = ""
                                },
                                enabled = customTriggerText.isNotBlank()
                            ) {
                                Icon(Icons.Default.Add, "Add")
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                viewModel.addCustomTrigger(customTriggerText)
                                customTriggerText = ""
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.customTriggers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            uiState.customTriggers.forEach { trigger ->
                                InputChip(
                                    selected = true,
                                    onClick = { viewModel.removeCustomTrigger(trigger) },
                                    label = { Text(trigger) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Remove",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Disclaimer
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "This app provides general environmental information only. It does not provide medical advice, diagnosis, or treatment. Always consult a healthcare professional for medical concerns.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Consent section
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = uiState.hasConsented,
                        onCheckedChange = { 
                            if (it) showConsentDialog = true 
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "I understand and agree to the data usage terms",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Save button
            item {
                Button(
                    onClick = { viewModel.saveProfile(onComplete) },
                    enabled = uiState.hasConsented,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text(
                        text = "Save Profile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Consent dialog
    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text("Data Usage Consent") },
            text = {
                Text(
                    "By continuing, you agree that:\n\n" +
                    "• Your health sensitivities are stored locally on your device only\n" +
                    "• Location data is used only to fetch local environmental data\n" +
                    "• No personal data is sent to third parties\n" +
                    "• You can delete all data at any time in Settings"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.grantConsent()
                        showConsentDialog = false
                    }
                ) {
                    Text("I Agree")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
