package com.healthalerts.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.healthalerts.app.worker.AlertCleanupWorker
import com.healthalerts.app.worker.EnvironmentalSyncWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class HealthAlertsApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        
        // Schedule background workers
        EnvironmentalSyncWorker.schedule(this)
        AlertCleanupWorker.schedule(this)
    }
}
