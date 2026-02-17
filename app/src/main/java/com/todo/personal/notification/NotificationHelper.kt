package com.todo.personal.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

/**
 * Helper to create the notification channel and build task notifications.
 */
object NotificationHelper {

    const val CHANNEL_ID = "task_reminder_channel"
    const val DAILY_CHANNEL_ID = "daily_reminder_channel"

    /**
     * Create notification channels (called at app start).
     */
    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Task reminder channel
        val taskChannel = NotificationChannel(
            CHANNEL_ID,
            "Task Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for scheduled tasks"
            enableVibration(true)
        }
        manager.createNotificationChannel(taskChannel)

        // Daily reminder channel
        val dailyChannel = NotificationChannel(
            DAILY_CHANNEL_ID,
            "Daily Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily reminder to create tasks"
        }
        manager.createNotificationChannel(dailyChannel)
    }

    /**
     * Show a notification for a task with a "Start" action button.
     *
     * @param taskId   The task ID
     * @param taskName The task name to display
     * @param timeText Formatted time string (e.g. "09:30 AM")
     */
    fun showTaskNotification(
        context: Context,
        taskId: Int,
        taskName: String,
        timeText: String
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Intent for "Start" button
        val startIntent = Intent(context, TaskStartReceiver::class.java).apply {
            putExtra("task_id", taskId)
        }
        val startPendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            startIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("📋 Task: $taskName")
            .setContentText("Scheduled at $timeText")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("It's time for your task!\n\n📌 $taskName\n⏰ $timeText\n\nTap 'Start' to begin."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(false)
            .setOngoing(true)
            .addAction(
                android.R.drawable.ic_media_play,
                "▶ START",
                startPendingIntent
            )
            .build()

        manager.notify(taskId, notification)
    }

    /**
     * Show a daily reminder notification to create tasks.
     */
    fun showDailyReminder(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, DAILY_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("📝 Plan Your Day!")
            .setContentText("Don't forget to add your tasks for today.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        manager.notify(99999, notification)
    }

    /**
     * Cancel a task's notification.
     */
    fun cancelNotification(context: Context, taskId: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(taskId)
    }
}
