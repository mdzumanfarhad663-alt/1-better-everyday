package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BottomNavBar
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.NavTab
import com.example.ui.screens.HabitDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.ColorBg

@Composable
fun MainApp(
    viewModel: HabitViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // System Back / back gesture. Home and Onboarding are roots: Back leaves the app there.
    BackHandler(enabled = uiState.screen is Screen.Home && uiState.showAddForm) {
        viewModel.closeAddForm()
    }
    BackHandler(enabled = uiState.screen is Screen.Detail || uiState.screen is Screen.Profile) {
        viewModel.navigateToHome()
    }

    // Reminders: ask for POST_NOTIFICATIONS (Android 13+) before turning them on.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setRemindersEnabled(true)
        } else {
            Toast.makeText(
                context,
                "Notifications are blocked. Allow them in system settings to get reminders.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    val onToggleReminders: () -> Unit = {
        if (uiState.notificationsOn) {
            viewModel.setRemindersEnabled(false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            viewModel.setRemindersEnabled(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        } else {
            viewModel.setRemindersEnabled(true)
        }
    }

    // Undo for "Reset habit".
    val pendingUndo = uiState.pendingResetUndo
    LaunchedEffect(pendingUndo) {
        if (pendingUndo != null) {
            val result = snackbarHostState.showSnackbar(
                message = "\"${pendingUndo.habitName}\" was reset",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undoReset() else viewModel.clearResetUndo()
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Crossfade(
            targetState = uiState.screen,
            label = "screenTransition"
        ) { screen ->
            when (screen) {
                is Screen.Onboarding -> {
                    OnboardingScreen(
                        onGetStartedClick = { viewModel.startApp() }
                    )
                }

                is Screen.Home -> {
                    Scaffold(
                        containerColor = ColorBg,
                        bottomBar = {
                            BottomNavBar(
                                selectedTab = NavTab.HOME,
                                onTabSelected = { tab ->
                                    when (tab) {
                                        NavTab.HOME -> viewModel.navigateToHome()
                                        NavTab.PROFILE -> viewModel.navigateToProfile()
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        HomeScreen(
                            habits = uiState.habits,
                            showAddForm = uiState.showAddForm,
                            newHabitName = uiState.newHabitName,
                            onHabitClick = { habitId -> viewModel.openHabitDetail(habitId) },
                            onToggleCheckIn = { habit -> viewModel.toggleCheckIn(habit) },
                            onToggleAddForm = { viewModel.toggleAddForm() },
                            onNewHabitNameChanged = { viewModel.onNewHabitNameChanged(it) },
                            onAddHabitSubmit = { viewModel.addHabit() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }

                is Screen.Detail -> {
                    val habit = uiState.habits.find { it.id == screen.habitId }
                    HabitDetailScreen(
                        habit = habit,
                        onBackClick = { viewModel.navigateToHome() },
                        onToggleCheckIn = {
                            if (habit != null) {
                                viewModel.toggleCheckIn(habit)
                            }
                        },
                        onDeleteHabit = {
                            viewModel.deleteSelectedHabit(screen.habitId)
                        },
                        onRenameHabit = { name -> viewModel.renameHabit(screen.habitId, name) },
                        onResetHabit = { viewModel.resetHabit(screen.habitId) }
                    )
                }

                is Screen.Profile -> {
                    val dayBars = viewModel.getDayActivityBars(uiState.habits)
                    val notificationsBlocked = uiState.notificationsOn &&
                        !NotificationManagerCompat.from(context).areNotificationsEnabled()
                    Scaffold(
                        containerColor = ColorBg,
                        bottomBar = {
                            BottomNavBar(
                                selectedTab = NavTab.PROFILE,
                                onTabSelected = { tab ->
                                    when (tab) {
                                        NavTab.HOME -> viewModel.navigateToHome()
                                        NavTab.PROFILE -> viewModel.navigateToProfile()
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        ProfileScreen(
                            habits = uiState.habits,
                            dayBars = dayBars,
                            notificationsOn = uiState.notificationsOn,
                            reminderTime = uiState.reminderTime,
                            onToggleNotifications = onToggleReminders,
                            onSetReminderTime = { h, m -> viewModel.setReminderTime(h, m) },
                            notificationsBlocked = notificationsBlocked,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )

        // Milestone Celebration Overlay on top of everything
        CelebrationOverlay(
            celebrationData = uiState.celebrationData,
            onDismiss = { viewModel.dismissCelebration() }
        )
    }
}
