package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
                        }
                    )
                }

                is Screen.Profile -> {
                    val dayBars = viewModel.getDayActivityBars(uiState.habits)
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
                            onToggleNotifications = { viewModel.toggleNotifications() },
                            onSetReminderTime = { h, m -> viewModel.setReminderTime(h, m) },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }

        // Milestone Celebration Overlay on top of everything
        CelebrationOverlay(
            celebrationData = uiState.celebrationData,
            onDismiss = { viewModel.dismissCelebration() }
        )
    }
}
