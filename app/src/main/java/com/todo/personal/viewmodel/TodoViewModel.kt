package com.todo.personal.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.todo.personal.TodoApplication
import com.todo.personal.data.Task
import com.todo.personal.notification.AlarmScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

/**
 * ViewModel for the To-Do app.
 * Manages today's tasks and first-launch state.
 */
class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as TodoApplication
    private val repository = app.repository
    private val prefs = app.preferencesManager

    /** Whether this is the first launch (show setup screen). */
    val isFirstLaunch: Boolean get() = prefs.isFirstLaunch

    /** Today's date as epoch millis (midnight, local timezone). */
    private val todayMillis: Long
        get() {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

    /** Flow of today's tasks. */
    val todayTasks: StateFlow<List<Task>> = repository
        .getTasksForDate(todayMillis)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Save the daily reminder time and mark first launch as done.
     */
    fun saveReminderTime(hour: Int, minute: Int) {
        prefs.reminderHour = hour
        prefs.reminderMinute = minute
        prefs.isFirstLaunch = false
    }

    /**
     * Add a new task, save to DB, and schedule an alarm.
     * Returns the task ID via onResult callback.
     */
    fun addTask(name: String, hour: Int, minute: Int, onResult: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val task = Task(
                name = name,
                timeHour = hour,
                timeMinute = minute,
                dateMillis = todayMillis
            )
            val id = repository.insertTask(task).toInt()

            // Schedule exact alarm for this task
            AlarmScheduler.scheduleTaskAlarm(getApplication(), id, name, hour, minute)

            onResult(id)
        }
    }

    /**
     * Delete a task and cancel its alarm.
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            AlarmScheduler.cancelTaskAlarm(getApplication(), task.id)
            repository.deleteTask(task.id)
        }
    }
}
