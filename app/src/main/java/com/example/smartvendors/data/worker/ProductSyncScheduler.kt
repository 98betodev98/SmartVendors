package com.example.smartvendors.data.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ProductSyncScheduler {

    private const val WORK_NAME = "smartvendors_product_sync"

    fun schedule(context: Context) {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest =
            PeriodicWorkRequestBuilder<ProductSyncWorker>(
                12, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .addTag(WORK_NAME)
                .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    fun scheduleOneTimeSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = androidx.work.OneTimeWorkRequestBuilder<ProductSyncWorker>()
            .setConstraints(constraints)
            .addTag("smartvendors_product_sync_test")
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "smartvendors_product_sync_test",
                androidx.work.ExistingWorkPolicy.KEEP,
                request
            )
    }
}
