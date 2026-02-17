package com.todo.personal.worker

import android.content.Context
import androidx.work.*
import com.todo.personal.notification.NotificationHelper
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * WorkManager Worker that fires a daily reminder notification
 * at the user-selected time to remind them to plan their tasks.
 */
class DailyReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        // Show the daily reminder notification
        NotificationHelper.showDailyReminder(applicationContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_reminder_work"

        /**
         * Schedule the daily reminder using WorkManager.
         * Calculates the initial delay to fire at the specified hour/minute,
         * then repeats every 24 hours.
         */
        fun schedule(context: Context, hour: Int, minute: Int) {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            // If the target time already passed today, schedule for tomorrow
            if (target.before(now)) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }

            val initialDelay = target.timeInMillis - now.timeInMillis

            val workRequest = PeriodicWorkRequestBuilder<DailyReminderWorker>(
                24, TimeUnit.HOURS
            )
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(false)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }
    }
}
