package com.healthalerts.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.healthalerts.app.domain.repository.AlertRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Worker to clean up old/expired alerts periodically.
 */
@HiltWorker
class AlertCleanupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val alertRepository: AlertRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "alert_cleanup"
        private const val TAG = "AlertCleanupWorker"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AlertCleanupWorker>(
                6, TimeUnit.HOURS
            )
                .addTag(TAG)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }
    }

    override suspend fun doWork(): Result {
        return try {
            alertRepository.clearExpiredAlerts()
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
