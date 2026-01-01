package com.healthalerts.app.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Health Alerts Privacy Policy",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Last updated: January 2026",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            PolicySection(
                title = "Our Commitment",
                content = "Health Alerts is designed with your privacy as a core principle. We believe your health information is deeply personal and should remain under your control at all times."
            )

            PolicySection(
                title = "Data Collection",
                content = """We collect the following data to provide our service:

• Location Data: Used only to fetch environmental conditions for your area. Location is fuzzed (approximated) by default for privacy.

• Health Sensitivities: Your self-reported health sensitivities (e.g., asthma, allergies) are stored locally on your device only.

• Usage Data: No analytics or usage tracking is performed."""
            )

            PolicySection(
                title = "Data Storage",
                content = """All your personal data is stored locally on your device:

• Health profile and sensitivities
• Alert history
• User preferences

No personal data is transmitted to our servers or any third parties."""
            )

            PolicySection(
                title = "Environmental Data",
                content = "We fetch environmental data (air quality, pollen, UV, weather) from third-party APIs using your approximate location. These requests do not include any personal identifiers."
            )

            PolicySection(
                title = "No Advertising",
                content = "Health Alerts does not display advertisements. We do not collect data for advertising purposes and will never sell your information."
            )

            PolicySection(
                title = "No Third-Party Tracking",
                content = "We do not integrate any third-party analytics, crash reporting, or tracking SDKs. Your usage of this app is not monitored or analyzed."
            )

            PolicySection(
                title = "Your Rights",
                content = """You have full control over your data:

• View: All your data is visible within the app
• Export: Future versions will include data export
• Delete: You can delete all data at any time in Settings

Deleting your data is immediate and irreversible."""
            )

            PolicySection(
                title = "Children's Privacy",
                content = "This app is not directed at children under 13. We do not knowingly collect information from children."
            )

            PolicySection(
                title = "Medical Disclaimer",
                content = "Health Alerts provides environmental information only. It does not provide medical advice, diagnosis, or treatment. Always consult a healthcare professional for medical concerns."
            )

            PolicySection(
                title = "Changes to This Policy",
                content = "We may update this privacy policy from time to time. Significant changes will be communicated through app updates."
            )

            PolicySection(
                title = "Contact",
                content = "For privacy-related questions or concerns, please contact us at privacy@healthalerts.app"
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PolicySection(
    title: String,
    content: String
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
