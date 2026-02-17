package com.todo.personal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a single task.
 *
 * @property id         Auto-generated primary key
 * @property name       The task name / description
 * @property timeHour   Hour of the day (0-23) when the task should be done
 * @property timeMinute Minute of the hour (0-59)
 * @property dateMillis Epoch millis representing the date (midnight) of this task
 * @property isStarted  Whether the user pressed "Start" on the notification
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val timeHour: Int,
    val timeMinute: Int,
    val dateMillis: Long,
    val isStarted: Boolean = false
)
