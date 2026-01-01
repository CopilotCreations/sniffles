package com.healthalerts.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.healthalerts.app.MainActivity
import com.healthalerts.app.R
import com.healthalerts.app.domain.model.HealthAlert
import com.healthalerts.app.domain.model.RiskLevel
import com.healthalerts.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: UserPreferencesRepository
) {
    companion object {
        const val CHANNEL_ID_ALERTS = "health_alerts"
        const val CHANNEL_ID_UPDATES = "data_updates"
        
        private const val NOTIFICATION_GROUP = "com.healthalerts.app.ALERTS"
        private const val SUMMARY_NOTIFICATION_ID = 0
        
        // Throttling - minimum time between notifications of same type
        private const val THROTTLE_DURATION_MS = 30 * 60 * 1000L  // 30 minutes
    }

    private val notificationManager = NotificationManagerCompat.from(context)
    private val lastNotificationTimes = mutableMapOf<String, Long>()

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        // High priority alerts channel
        val alertsChannel = NotificationChannel(
            CHANNEL_ID_ALERTS,
            context.getString(R.string.notification_channel_alerts),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_alerts_description)
            enableVibration(true)
            enableLights(true)
        }

        // Low priority updates channel
        val updatesChannel = NotificationChannel(
            CHANNEL_ID_UPDATES,
            context.getString(R.string.notification_channel_updates),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notification_channel_updates_description)
            enableVibration(false)
        }

        notificationManager.createNotificationChannel(alertsChannel)
        notificationManager.createNotificationChannel(updatesChannel)
    }

    /**
     * Show notification for a health alert.
     * Respects throttling and quiet hours.
     */
    suspend fun showAlertNotification(alert: HealthAlert): Boolean {
        // Check if notifications should be suppressed
        if (shouldSuppressNotification(alert)) {
            return false
        }

        // Check throttling
        val throttleKey = "${alert.category.name}_${alert.riskLevel.name}"
        val lastTime = lastNotificationTimes[throttleKey] ?: 0L
        if (System.currentTimeMillis() - lastTime < THROTTLE_DURATION_MS) {
            return false
        }

        // Check alert threshold
        val threshold = preferencesRepository.getAlertThreshold()
        if (alert.riskLevel.ordinal < threshold) {
            return false
        }

        // Build and show notification
        val notification = buildAlertNotification(alert)
        
        try {
            notificationManager.notify(alert.id.hashCode(), notification)
            lastNotificationTimes[throttleKey] = System.currentTimeMillis()
            return true
        } catch (e: SecurityException) {
            // Notification permission not granted
            return false
        }
    }

    private fun buildAlertNotification(alert: HealthAlert): android.app.Notification {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("alert_id", alert.id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            alert.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Dismiss action
        val dismissIntent = Intent(context, AlertActionReceiver::class.java).apply {
            action = AlertActionReceiver.ACTION_DISMISS
            putExtra("alert_id", alert.id)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            alert.id.hashCode() + 1,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze action
        val snoozeIntent = Intent(context, AlertActionReceiver::class.java).apply {
            action = AlertActionReceiver.ACTION_SNOOZE
            putExtra("alert_id", alert.id)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            alert.id.hashCode() + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = when (alert.riskLevel) {
            RiskLevel.SEVERE -> NotificationCompat.PRIORITY_HIGH
            RiskLevel.HIGH -> NotificationCompat.PRIORITY_DEFAULT
            else -> NotificationCompat.PRIORITY_LOW
        }

        val color = when (alert.riskLevel) {
            RiskLevel.LOW -> 0xFF4CAF50.toInt()
            RiskLevel.MODERATE -> 0xFFFFC107.toInt()
            RiskLevel.HIGH -> 0xFFFF9800.toInt()
            RiskLevel.SEVERE -> 0xFFF44336.toInt()
        }

        return NotificationCompat.Builder(context, CHANNEL_ID_ALERTS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(alert.title)
            .setContentText(alert.message)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("${alert.message}\n\n${alert.explanation}")
            )
            .setPriority(priority)
            .setColor(color)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setGroup(NOTIFICATION_GROUP)
            .addAction(
                R.drawable.ic_dismiss,
                context.getString(R.string.dismiss),
                dismissPendingIntent
            )
            .addAction(
                R.drawable.ic_snooze,
                context.getString(R.string.snooze),
                snoozePendingIntent
            )
            .build()
    }

    /**
     * Check if notifications should be suppressed (quiet hours, DND).
     */
    private suspend fun shouldSuppressNotification(alert: HealthAlert): Boolean {
        // Always allow severe alerts
        if (alert.riskLevel == RiskLevel.SEVERE) {
            return false
        }

        // Check quiet hours
        val quietHoursEnabled = preferencesRepository.isQuietHoursEnabled()
        if (quietHoursEnabled) {
            val start = preferencesRepository.getQuietHoursStart()
            val end = preferencesRepository.getQuietHoursEnd()
            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

            val isQuietTime = if (start < end) {
                currentHour in start until end
            } else {
                currentHour >= start || currentHour < end
            }

            if (isQuietTime) {
                return true
            }
        }

        return false
    }

    /**
     * Cancel a specific notification.
     */
    fun cancelNotification(alertId: String) {
        notificationManager.cancel(alertId.hashCode())
    }

    /**
     * Cancel all notifications.
     */
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
}
