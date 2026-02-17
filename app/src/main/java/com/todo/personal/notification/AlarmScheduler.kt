package com.todo.personal.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.*

/**
 * Utility object to schedule and cancel exact alarms for tasks and vibration reminders.
 */
object AlarmScheduler {

    private const val TASK_ALARM_REQUEST_BASE = 10000
    private const val VIBRATION_REQUEST_BASE = 20000

    // ─── Task Alarm ─────────────────────────────────────────────────────────

    /**
     * Schedule an exact alarm at the given hour:minute today for task [taskId].
     */
    fun scheduleTaskAlarm(
        context: Context,
        taskId: Int,
        taskName: String,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            putExtra("task_id", taskId)
            putExtra("task_name", taskName)
            putExtra("task_hour", hour)
            putExtra("task_minute", minute)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            TASK_ALARM_REQUEST_BASE + taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Calculate alarm time
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If the time already passed today, set for the next occurrence
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        // Use setExactAndAllowWhileIdle for reliability
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    /**
     * Cancel a previously scheduled task alarm.
     */
    fun cancelTaskAlarm(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            TASK_ALARM_REQUEST_BASE + taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    // ─── Vibration Reminder ─────────────────────────────────────────────────

    /**
     * Schedule a repeating vibration reminder every 1 minute for task [taskId].
     */
    fun scheduleVibrationReminder(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, VibrationReminderReceiver::class.java).apply {
            putExtra("task_id", taskId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            VIBRATION_REQUEST_BASE + taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // First vibration in 1 minute, then repeating every 1 minute
        val triggerAt = System.currentTimeMillis() + 60_000L

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }

    /**
     * Cancel vibration reminders for task [taskId].
     */
    fun cancelVibrationReminder(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, VibrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            VIBRATION_REQUEST_BASE + taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
