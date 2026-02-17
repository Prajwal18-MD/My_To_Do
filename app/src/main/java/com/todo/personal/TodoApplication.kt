package com.todo.personal

import android.app.Application
import com.todo.personal.data.AppDatabase
import com.todo.personal.data.PreferencesManager
import com.todo.personal.data.TaskRepository

/**
 * Application class providing app-wide singletons.
 */
class TodoApplication : Application() {

    /** Database singleton. */
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    /** Repository singleton. */
    val repository: TaskRepository by lazy { TaskRepository(database.taskDao()) }

    /** Preferences manager singleton. */
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
}
