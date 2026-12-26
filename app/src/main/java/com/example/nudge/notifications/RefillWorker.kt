package com.example.nudge.notifications

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class RefillWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        if (fillSavedLines(applicationContext)) Result.success() else Result.retry()
}

fun refillNudges(context: Context) {
    val online = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
    val workManager = WorkManager.getInstance(context)

    workManager.enqueueUniqueWork(
        "nudge_refill_now",
        ExistingWorkPolicy.REPLACE,
        OneTimeWorkRequestBuilder<RefillWorker>()
            .setConstraints(online)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()
    )

    workManager.enqueueUniquePeriodicWork(
        "nudge_refill_daily",
        ExistingPeriodicWorkPolicy.KEEP,
        PeriodicWorkRequestBuilder<RefillWorker>(12, TimeUnit.HOURS)
            .setConstraints(online)
            .build()
    )
}
