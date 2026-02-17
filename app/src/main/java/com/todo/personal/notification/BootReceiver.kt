package com.todo.personal.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.todo.personal.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver that runs after device reboot.
 * Re-schedules alarms for all pending (not-started) tasks.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val db = AppDatabase.getInstance(context)

        CoroutineScope(Dispatchers.IO).launch {
            val pendingTasks = db.taskDao().getAllPendingTasks()
            for (task in pendingTasks) {
                AlarmScheduler.scheduleTaskAlarm(
                    context,
                    task.id,
                    task.name,
                    task.timeHour,
                    task.timeMinute
                )
            }
        }
    }
}
