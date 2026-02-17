package com.todo.personal.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.todo.personal.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver for the "Start" button in the task notification.
 * When pressed:
 *   1. Cancels the vibration reminder alarms
 *   2. Dismisses the notification
 *   3. Marks the task as started and deletes it from the database
 */
class TaskStartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("task_id", -1)
        if (taskId == -1) return

        // 1. Stop vibration reminders
        AlarmScheduler.cancelVibrationReminder(context, taskId)

        // 2. Dismiss the notification
        NotificationHelper.cancelNotification(context, taskId)

        // 3. Mark task as started and delete it from DB
        val db = AppDatabase.getInstance(context)
        CoroutineScope(Dispatchers.IO).launch {
            db.taskDao().markStarted(taskId)
            db.taskDao().deleteById(taskId)
        }
    }
}
