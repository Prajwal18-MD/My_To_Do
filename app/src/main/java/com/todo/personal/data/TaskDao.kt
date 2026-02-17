package com.todo.personal.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Task operations.
 */
@Dao
interface TaskDao {

    /** Get all tasks for a specific date (as epoch millis of midnight). */
    @Query("SELECT * FROM tasks WHERE dateMillis = :dateMillis ORDER BY timeHour, timeMinute")
    fun getTasksForDate(dateMillis: Long): Flow<List<Task>>

    /** Get a single task by ID. */
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Int): Task?

    /** Get all tasks that are not yet started (used after reboot to re-schedule alarms). */
    @Query("SELECT * FROM tasks WHERE isStarted = 0")
    suspend fun getAllPendingTasks(): List<Task>

    /** Insert a new task and return its generated ID. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    /** Delete a task. */
    @Delete
    suspend fun delete(task: Task)

    /** Delete a task by its ID. */
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteById(taskId: Int)

    /** Mark a task as started. */
    @Query("UPDATE tasks SET isStarted = 1 WHERE id = :taskId")
    suspend fun markStarted(taskId: Int)
}
