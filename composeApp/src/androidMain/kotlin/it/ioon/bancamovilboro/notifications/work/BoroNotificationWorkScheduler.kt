package it.ioon.bancamovilboro.notifications.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

private const val WORK_NAME = "boro_notification_sync"

object BoroNotificationWorkScheduler {
    fun schedule(context: Context) {
        val request =
            PeriodicWorkRequestBuilder<BoroNotificationSyncWorker>(4, TimeUnit.HOURS)
                .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
