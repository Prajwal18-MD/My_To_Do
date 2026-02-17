package com.todo.personal.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Locale

/**
 * BroadcastReceiver triggered by AlarmManager at the task's scheduled time.
 * Shows a notification and starts the vibration reminder cycle.
 */
class TaskAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("task_id", -1)
        val taskName = intent.getStringExtra("task_name") ?: "Task"
        val taskHour = intent.getIntExtra("task_hour", 0)
        val taskMinute = intent.getIntExtra("task_minute", 0)

        if (taskId == -1) return

        // Format time for display
        val amPm = if (taskHour < 12) "AM" else "PM"
        val displayHour = if (taskHour % 12 == 0) 12 else taskHour % 12
        val timeText = String.format(Locale.getDefault(), "%d:%02d %s", displayHour, taskMinute, amPm)

        // Show notification with "Start" button
        NotificationHelper.showTaskNotification(context, taskId, taskName, timeText)

        // Start vibration reminder cycle (vibrates every 1 minute)
        AlarmScheduler.scheduleVibrationReminder(context, taskId)
    }
}
