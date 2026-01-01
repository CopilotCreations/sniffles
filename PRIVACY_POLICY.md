# Privacy Policy for Health Alerts

**Last Updated: January 2026**

## Introduction

Health Alerts ("the App", "we", "our") is committed to protecting your privacy. This Privacy Policy explains how we collect, use, and safeguard your information when you use our mobile application.

We believe that your health information is deeply personal and should remain under your complete control at all times.

## Our Privacy Principles

1. **Privacy by Design** - Privacy is built into the core architecture of the app
2. **Data Minimization** - We only collect what's necessary for functionality
3. **Local Storage** - Your personal data never leaves your device
4. **Transparency** - We clearly explain all data practices
5. **User Control** - You can delete all your data at any time

## Information We Collect

### Health Sensitivities
- What: Self-reported health conditions (e.g., asthma, allergies, migraines)
- Why: To personalize environmental risk assessments
- Where: Stored locally on your device only
- Shared: Never

### Location Data
- What: Geographic coordinates (latitude/longitude)
- Why: To fetch environmental conditions for your area
- Where: Processed locally; approximate location sent to environmental APIs
- Shared: Fuzzed (approximated) coordinates only, with environmental data providers
- Note: Location fuzzing is enabled by default for enhanced privacy

### Alert History
- What: Record of health alerts you've received
- Why: To show your alert history and improve recommendations
- Where: Stored locally on your device only
- Shared: Never

### Preferences
- What: App settings (theme, notification preferences, etc.)
- Why: To customize your app experience
- Where: Stored locally on your device only
- Shared: Never

## Information We Do NOT Collect

- **Personal identifiers** (name, email, phone number)
- **Device identifiers** (advertising ID, device ID)
- **Usage analytics** (screen views, button clicks)
- **Crash reports** (unless you explicitly share them)
- **Financial information**
- **Social connections**

## How We Use Your Information

| Data Type | Purpose |
|-----------|---------|
| Health Sensitivities | Calculate personalized risk scores |
| Location | Fetch local environmental data |
| Alert History | Display history, improve recommendations |
| Preferences | Customize app behavior |

## Data Storage and Security

### Local Storage
All personal data is stored locally on your device using:
- **Room Database** - For structured data with encryption support
- **DataStore** - For preferences with encrypted storage
- **Android Keystore** - For encryption keys

### No Cloud Storage
We do not maintain servers that store your personal information. There is no cloud backup of your health data.

### Encryption
Sensitive health data is encrypted using Android's security libraries before being stored on your device.

## Third-Party Services

### Environmental Data Providers
We fetch environmental data from third-party APIs. These requests:
- Use approximate (fuzzed) location coordinates
- Do not include any personal identifiers
- Are standard HTTP requests without tracking cookies

We may use providers such as:
- Air quality data providers
- Pollen data providers
- Weather data providers
- UV index data providers

### No Analytics or Advertising SDKs
The App does NOT integrate:
- Google Analytics
- Firebase Analytics
- Facebook SDK
- Advertising networks
- Crash reporting services
- A/B testing frameworks

## Your Rights and Choices

### Access Your Data
All your data is visible within the app:
- Health Profile screen shows your sensitivities
- Alert History shows past alerts
- Settings shows your preferences

### Delete Your Data
You can delete all stored data at any time:
1. Go to Settings
2. Tap "Delete All Data"
3. Confirm deletion

This action is immediate and irreversible. All local data will be permanently removed.

### Control Permissions
You can revoke app permissions at any time through your device settings:
- Location permission
- Notification permission

### Location Fuzzing
You can toggle location fuzzing in Settings. When enabled (default), your precise location is approximated to a ~1km radius before being used.

## Children's Privacy

The App is not directed at children under 13 years of age. We do not knowingly collect information from children under 13.

## Data Retention

- **Health Profile**: Retained until you delete it or uninstall the app
- **Alert History**: Retained for 30 days, then automatically cleared
- **Environmental Cache**: Retained for 24 hours for offline functionality

## International Users

The App processes all data locally on your device. Environmental data requests are made to servers which may be located in various countries. These requests contain only approximate location data and no personal identifiers.

## Changes to This Policy

We may update this Privacy Policy from time to time. We will notify you of significant changes through:
- App update notifications
- In-app notices

The "Last Updated" date at the top of this policy indicates when it was last revised.

## Medical Disclaimer

The App provides general environmental information only. It does NOT provide:
- Medical advice
- Medical diagnosis
- Treatment recommendations

Always consult a qualified healthcare professional for medical concerns. Do not disregard professional medical advice based on information from this App.

## Contact Us

For privacy-related questions, concerns, or requests, please contact us at:

**Email**: privacy@healthalerts.app

## Compliance

This Privacy Policy is designed to comply with:
- California Consumer Privacy Act (CCPA)
- General Data Protection Regulation (GDPR)
- Google Play Store requirements
- Apple App Store guidelines (for future iOS version)

## Summary

| Aspect | Our Approach |
|--------|--------------|
| Data Storage | Local only |
| Analytics | None |
| Advertising | None |
| Data Selling | Never |
| Third-Party Sharing | Never |
| Location | Fuzzed by default |
| User Control | Full delete capability |
| Medical Advice | Not provided |

---

**Your privacy is not for sale. Your health data is yours alone.**
