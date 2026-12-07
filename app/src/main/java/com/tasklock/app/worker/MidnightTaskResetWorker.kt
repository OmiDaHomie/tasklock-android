package com.tasklock.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.tasklock.app.TaskLockApplication
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Periodic WorkManager job that runs around midnight each day to archive
 * completed tasks and previous-day tasks so each morning starts fresh.
 */
class MidnightTaskResetWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val app = applicationContext as TaskLockApplication
            app.repository.performMidnightMaintenance()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "tasklock_midnight_reset"

        fun scheduleMidnightReset(context: Context) {
            val now = LocalDateTime.now()
            val nextMidnight = now.toLocalDate().plusDays(1).atTime(LocalTime.of(0, 0, 5))
            val initialDelayMillis = Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)

            val request = PeriodicWorkRequestBuilder<MidnightTaskResetWorker>(
                24,
                TimeUnit.HOURS
            )
                .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
