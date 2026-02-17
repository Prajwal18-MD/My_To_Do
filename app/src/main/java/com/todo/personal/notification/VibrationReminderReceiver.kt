package com.todo.personal.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * BroadcastReceiver that vibrates the phone every 1 minute
 * until the user presses "Start" on the task notification.
 *
 * Each vibration triggers the next one via AlarmScheduler,
 * creating a chain of 1-minute reminders.
 */
class VibrationReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("task_id", -1)
        if (taskId == -1) return

        // Vibrate the phone
        vibrate(context)

        // Schedule the next vibration in 1 minute (creates a chain)
        AlarmScheduler.scheduleVibrationReminder(context, taskId)
    }

    /**
     * Trigger a strong vibration pattern to get the user's attention.
     */
    private fun vibrate(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        // Vibration pattern: wait 0ms, vibrate 500ms, pause 200ms, vibrate 500ms
        val pattern = longArrayOf(0, 500, 200, 500, 200, 500)
        vibrator.vibrate(
            VibrationEffect.createWaveform(pattern, -1) // -1 = don't repeat
        )
    }
}
