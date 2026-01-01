package com.healthalerts.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.healthalerts.app.domain.model.RiskLevel
import com.healthalerts.app.domain.repository.AlertRepository
import com.healthalerts.app.domain.repository.UserPreferencesRepository
import com.healthalerts.app.domain.usecase.AssessRiskUseCase
import com.healthalerts.app.notification.AlertNotificationManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker that periodically fetches environmental data,
 * performs risk assessment, and generates alerts.
 */
@HiltWorker
class EnvironmentalSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val assessRiskUseCase: AssessRiskUseCase,
    private val alertRepository: AlertRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val notificationManager: AlertNotificationManager
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "environmental_sync"
        private const val TAG = "EnvironmentalSyncWorker"

        /**
         * Schedule periodic environmental data sync.
         */
        fun schedule(context: Context, intervalMinutes: Int = 30) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val request = PeriodicWorkRequestBuilder<EnvironmentalSyncWorker>(
                intervalMinutes.toLong(),
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .addTag(TAG)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
        }

        /**
         * Request immediate sync.
         */
        fun syncNow(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<EnvironmentalSyncWorker>()
                .setConstraints(constraints)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .addTag(TAG)
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }

        /**
         * Cancel scheduled sync.
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }

    override suspend fun doWork(): Result {
        return try {
            // Perform risk assessment
            val assessment = assessRiskUseCase.assessRisk()
            
            assessment.onSuccess { result ->
                // Save timestamp
                preferencesRepository.setLastSyncTime(System.currentTimeMillis())

                // Save any new alerts
                if (result.alerts.isNotEmpty()) {
                    alertRepository.saveAlerts(result.alerts)

                    // Show notifications for high/severe alerts
                    result.alerts
                        .filter { it.riskLevel >= RiskLevel.MODERATE }
                        .forEach { alert ->
                            notificationManager.showAlertNotification(alert)
                        }
                }

                // Clean up old alerts
                alertRepository.clearExpiredAlerts()
            }

            if (assessment.isSuccess) {
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
