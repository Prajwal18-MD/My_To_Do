package com.todo.personal

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.todo.personal.notification.NotificationHelper
import com.todo.personal.ui.AddTaskScreen
import com.todo.personal.ui.DashboardScreen
import com.todo.personal.ui.SetupScreen
import com.todo.personal.ui.theme.PersonalTodoTheme
import com.todo.personal.viewmodel.TodoViewModel
import com.todo.personal.worker.DailyReminderWorker

/**
 * Main (and only) Activity for the To-Do app.
 * Uses Jetpack Compose with Navigation for screen routing.
 */
class MainActivity : ComponentActivity() {

    // Permission launcher for POST_NOTIFICATIONS (Android 13+)
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            // Permission result handled — app continues regardless
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channels
        NotificationHelper.createChannels(this)

        // Request notification permission on Android 13+
        requestNotificationPermission()

        setContent {
            PersonalTodoTheme {
                val viewModel: TodoViewModel = viewModel()
                val navController = rememberNavController()
                val tasks by viewModel.todayTasks.collectAsState()

                // Determine start destination based on first launch
                val startDestination = if (viewModel.isFirstLaunch) "setup" else "dashboard"

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    // ─── Setup Screen (First Launch Only) ─────────────────
                    composable("setup") {
                        SetupScreen(
                            onSetupComplete = { hour, minute ->
                                // Save reminder time and schedule daily worker
                                viewModel.saveReminderTime(hour, minute)
                                DailyReminderWorker.schedule(this@MainActivity, hour, minute)

                                // Navigate to dashboard
                                navController.navigate("dashboard") {
                                    popUpTo("setup") { inclusive = true }
                                }
                            }
                        )
                    }

                    // ─── Dashboard Screen ──────────────────────────────────
                    composable("dashboard") {
                        DashboardScreen(
                            tasks = tasks,
                            onAddTask = { navController.navigate("add_task") },
                            onDeleteTask = { task -> viewModel.deleteTask(task) }
                        )
                    }

                    // ─── Add Task Screen ───────────────────────────────────
                    composable("add_task") {
                        AddTaskScreen(
                            onSave = { name, hour, minute ->
                                viewModel.addTask(name, hour, minute)
                                navController.popBackStack()
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    /**
     * Request POST_NOTIFICATIONS permission on Android 13+ (API 33+).
     */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
