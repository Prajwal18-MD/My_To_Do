package com.todo.personal.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository layer that abstracts data access from the ViewModel.
 */
class TaskRepository(private val taskDao: TaskDao) {

    /** Observe tasks for a given date. */
    fun getTasksForDate(dateMillis: Long): Flow<List<Task>> =
        taskDao.getTasksForDate(dateMillis)

    /** Get a single task by ID. */
    suspend fun getTaskById(taskId: Int): Task? =
        taskDao.getTaskById(taskId)

    /** Get all pending (not started) tasks. */
    suspend fun getAllPendingTasks(): List<Task> =
        taskDao.getAllPendingTasks()

    /** Insert a task and return the generated ID. */
    suspend fun insertTask(task: Task): Long =
        taskDao.insert(task)

    /** Delete a task by ID. */
    suspend fun deleteTask(taskId: Int) =
        taskDao.deleteById(taskId)

    /** Mark a task as started. */
    suspend fun markTaskStarted(taskId: Int) =
        taskDao.markStarted(taskId)
}
