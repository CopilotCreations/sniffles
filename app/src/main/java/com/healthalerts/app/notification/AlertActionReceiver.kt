package com.healthalerts.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.healthalerts.app.domain.repository.AlertRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AlertActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_DISMISS = "com.healthalerts.app.ACTION_DISMISS"
        const val ACTION_SNOOZE = "com.healthalerts.app.ACTION_SNOOZE"
    }

    @Inject
    lateinit var alertRepository: AlertRepository

    @Inject
    lateinit var notificationManager: AlertNotificationManager

    override fun onReceive(context: Context, intent: Intent) {
        val alertId = intent.getStringExtra("alert_id") ?: return

        CoroutineScope(Dispatchers.IO).launch {
            when (intent.action) {
                ACTION_DISMISS -> {
                    alertRepository.dismissAlert(alertId)
                    notificationManager.cancelNotification(alertId)
                }
                ACTION_SNOOZE -> {
                    alertRepository.snoozeAlert(alertId, 60)  // Snooze for 1 hour
                    notificationManager.cancelNotification(alertId)
                }
            }
        }
    }
}
