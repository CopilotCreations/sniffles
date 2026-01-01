# Health Alerts

**Localized Health & Environmental Alerts** - A privacy-first Android app that provides personalized health risk alerts based on environmental conditions and user-defined health sensitivities.

## Overview

Health Alerts is NOT a weather app. It converts environmental data into personalized health risk assessments and actionable recommendations. The app combines:

- **Real-time environmental data** (air quality, pollen, UV, weather)
- **User health sensitivities** (asthma, allergies, migraines, etc.)
- **Context awareness** (time of day, location)

...to deliver **personalized health risk alerts** when conditions warrant attention.

## Features

### 🎯 Personalized Risk Engine (PERS)

The core of the app is a rule-based risk engine that calculates personalized exposure scores by:

- Weighing environmental factors against user sensitivities
- Adjusting for time of day and context
- Generating actionable alerts with clear explanations

### 📊 Environmental Monitoring

- **Air Quality**: AQI, PM2.5, PM10, Ozone, NO₂
- **Pollen**: Tree, grass, and weed pollen levels
- **UV Index**: Real-time UV with sun safety guidance
- **Weather**: Temperature, humidity, heat index, pressure changes

### 🔔 Smart Alerts

- Event-driven notifications when conditions change
- Throttled to prevent notification fatigue
- Context-aware (respects quiet hours, DND)
- Snooze and dismiss controls
- Clear explanations ("why you're seeing this")

### 🔒 Privacy First

- **No ads** - Ever
- **No tracking** - No analytics, no usage monitoring
- **No data selling** - Your data stays on your device
- **Location fuzzing** - Approximate location by default
- **Local encryption** - Health data encrypted on device
- **Transparent permissions** - Clear explanations for all requests

## Architecture

The app follows **Clean Architecture** principles with **MVVM** presentation pattern:

```
app/
├── domain/           # Business logic layer
│   ├── model/        # Domain entities
│   ├── repository/   # Repository interfaces
│   ├── usecase/      # Use cases
│   └── engine/       # Risk Engine (PERS)
│
├── data/             # Data layer
│   ├── local/        # Room DB, DataStore
│   ├── remote/       # Retrofit APIs
│   └── repository/   # Repository implementations
│
├── di/               # Hilt modules
│
├── worker/           # WorkManager workers
│
├── notification/     # Notification management
│
└── ui/               # Presentation layer
    ├── theme/        # Compose theme
    ├── navigation/   # Navigation
    ├── components/   # Reusable UI components
    └── screen/       # Screen composables + ViewModels
```

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | Clean Architecture + MVVM |
| DI | Hilt |
| Database | Room |
| Preferences | DataStore |
| Networking | Retrofit + OkHttp |
| Background | WorkManager |
| Location | Google Play Services Location |
| Min SDK | Android 10 (API 29) |
| Target SDK | Android 14 (API 34) |

## Screens

1. **Onboarding** - Welcome flow explaining app purpose and privacy
2. **Health Profile Setup** - Select sensitivities and grant consent
3. **Dashboard** - Main risk display with environmental cards
4. **Alert History** - View past alerts grouped by date
5. **Environmental Details** - Deep dive into specific categories
6. **Settings** - Privacy, notifications, and data management

## Risk Levels

| Level | Score | Description |
|-------|-------|-------------|
| LOW | 0-24 | Safe for normal activities |
| MODERATE | 25-49 | Some precautions recommended |
| HIGH | 50-74 | Limit outdoor exposure |
| SEVERE | 75-100 | Avoid outdoor activities |

## Sensitivity Multipliers

User sensitivities increase risk scores for relevant environmental factors:

| Sensitivity | Affected Categories | Multiplier |
|-------------|---------------------|------------|
| Asthma/Respiratory | Air Quality, Pollen | 1.8x, 1.3x |
| Seasonal Allergies | Pollen | 2.0x |
| Migraines | Weather Changes | 2.0x |
| Heat Sensitivity | Heat, UV | 1.8x, 1.4x |
| Cardiovascular | Air Quality, Heat | 1.5x, 1.6x |
| Pregnancy | All categories | 1.2-1.4x |

## Building

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34

### Build Steps

```bash
# Clone the repository
git clone <repository-url>
cd localized-health-environment-alerts

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test
```

## Configuration

### API Integration

The app uses mock data by default. To integrate real APIs:

1. Implement the API interfaces in `data/remote/api/`
2. Update `EnvironmentalRepositoryImpl` to use real API calls
3. Add API keys to `local.properties` (not committed to version control)

Example API providers:
- **Air Quality**: OpenAQ, IQAir, AirVisual
- **Pollen**: Ambee, Breezometer
- **Weather**: OpenWeatherMap, WeatherAPI
- **UV**: OpenUV, EPA

### Notification Channels

- `health_alerts` - High priority alerts (vibration, sound)
- `data_updates` - Low priority sync notifications

## Privacy Policy

See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for the complete privacy policy.

Key points:
- All health data stored locally only
- No third-party analytics or tracking
- Location used only for environmental data
- User controls all data (view, export, delete)

## Medical Disclaimer

⚠️ **This app provides general environmental information only.**

It does NOT provide:
- Medical advice
- Diagnosis
- Treatment recommendations

Always consult a healthcare professional for medical concerns.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Contributing

Contributions are welcome! Please read our contributing guidelines before submitting PRs.

## Acknowledgments

- Environmental data concepts based on EPA Air Quality Index
- Heat index calculations based on NOAA formulas
- UV index guidance based on WHO recommendations
