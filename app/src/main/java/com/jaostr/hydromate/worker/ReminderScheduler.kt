package com.jaostr.hydromate.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Schedules or cancels the periodic reminder based on user preferences.
 */
object ReminderScheduler {

    fun schedule(context: Context, intervalMinutes: Int) {
        // WorkManager minimum interval is 15 minutes
        val effectiveInterval = intervalMinutes.coerceAtLeast(15).toLong()

        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
            effectiveInterval, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            ReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(ReminderWorker.WORK_NAME)
    }
}
