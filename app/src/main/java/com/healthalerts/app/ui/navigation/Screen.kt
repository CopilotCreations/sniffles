package com.healthalerts.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null,
    val selectedIcon: ImageVector? = null
) {
    // Onboarding flow
    object Onboarding : Screen("onboarding", "Welcome")
    object Consent : Screen("consent", "Consent")
    object ProfileSetup : Screen("profile_setup", "Health Profile")
    object LocationPermission : Screen("location_permission", "Location")
    object NotificationPermission : Screen("notification_permission", "Notifications")

    // Main app screens
    object Dashboard : Screen(
        "dashboard",
        "Dashboard",
        Icons.Outlined.Dashboard,
        Icons.Filled.Dashboard
    )
    object History : Screen(
        "history",
        "History",
        Icons.Outlined.History,
        Icons.Filled.History
    )
    object Settings : Screen(
        "settings",
        "Settings",
        Icons.Outlined.Settings,
        Icons.Filled.Settings
    )

    // Detail screens
    object EnvironmentalDetail : Screen("environmental_detail/{category}", "Details") {
        fun createRoute(category: String) = "environmental_detail/$category"
    }
    object AlertDetail : Screen("alert_detail/{alertId}", "Alert") {
        fun createRoute(alertId: String) = "alert_detail/$alertId"
    }
    object PrivacyPolicy : Screen("privacy_policy", "Privacy Policy")
    object About : Screen("about", "About")

    companion object {
        val bottomNavItems = listOf(Dashboard, History, Settings)
    }
}
