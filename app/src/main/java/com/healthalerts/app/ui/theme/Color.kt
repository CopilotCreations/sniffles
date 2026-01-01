package com.healthalerts.app.ui.theme

import androidx.compose.ui.graphics.Color

// Primary palette - calming teal/green
val Primary = Color(0xFF2E7D6F)
val PrimaryVariant = Color(0xFF1B5E4F)
val OnPrimary = Color(0xFFFFFFFF)

val PrimaryDark = Color(0xFF4DB6A6)
val PrimaryVariantDark = Color(0xFF2E7D6F)
val OnPrimaryDark = Color(0xFF000000)

// Secondary palette - calming blue
val Secondary = Color(0xFF5C9CE6)
val SecondaryVariant = Color(0xFF3D7CC7)
val OnSecondary = Color(0xFFFFFFFF)

val SecondaryDark = Color(0xFF82B1FF)
val SecondaryVariantDark = Color(0xFF5C9CE6)
val OnSecondaryDark = Color(0xFF000000)

// Background and surface
val Background = Color(0xFFF8FAFA)
val OnBackground = Color(0xFF1C1C1E)
val Surface = Color(0xFFFFFFFF)
val OnSurface = Color(0xFF1C1C1E)

val BackgroundDark = Color(0xFF121212)
val OnBackgroundDark = Color(0xFFE1E1E1)
val SurfaceDark = Color(0xFF1E1E1E)
val OnSurfaceDark = Color(0xFFE1E1E1)

// Error
val Error = Color(0xFFB3261E)
val OnError = Color(0xFFFFFFFF)
val ErrorDark = Color(0xFFCF6679)
val OnErrorDark = Color(0xFF000000)

// Risk level colors - accessible and non-alarmist
object RiskColors {
    val Low = Color(0xFF4CAF50)
    val Moderate = Color(0xFFFFC107)
    val High = Color(0xFFFF9800)
    val Severe = Color(0xFFF44336)

    val LowBackground = Color(0xFFE8F5E9)
    val ModerateBackground = Color(0xFFFFF8E1)
    val HighBackground = Color(0xFFFFF3E0)
    val SevereBackground = Color(0xFFFFEBEE)

    // Dark mode variants
    val LowDark = Color(0xFF81C784)
    val ModerateDark = Color(0xFFFFD54F)
    val HighDark = Color(0xFFFFB74D)
    val SevereDark = Color(0xFFE57373)

    val LowBackgroundDark = Color(0xFF1B3D1E)
    val ModerateBackgroundDark = Color(0xFF3D3520)
    val HighBackgroundDark = Color(0xFF3D2E1B)
    val SevereBackgroundDark = Color(0xFF3D1B1B)
}

// Environmental category colors
object CategoryColors {
    val AirQuality = Color(0xFF7E57C2)
    val Pollen = Color(0xFF66BB6A)
    val UV = Color(0xFFFFA726)
    val Weather = Color(0xFF42A5F5)

    val AirQualityDark = Color(0xFFB39DDB)
    val PollenDark = Color(0xFFA5D6A7)
    val UVDark = Color(0xFFFFCC80)
    val WeatherDark = Color(0xFF90CAF9)
}

// Neutral colors
val Divider = Color(0xFFE0E0E0)
val DividerDark = Color(0xFF2E2E2E)
val Disabled = Color(0xFF9E9E9E)
val DisabledDark = Color(0xFF6E6E6E)
val Hint = Color(0xFF757575)
val HintDark = Color(0xFF9E9E9E)
