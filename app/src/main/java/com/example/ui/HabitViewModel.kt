package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.HabitEntity
import com.example.data.repository.HabitRepository
import com.example.ui.components.CelebrationData
import com.example.ui.components.NavTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Screen {
    object Onboarding : Screen
    object Home : Screen
    data class Detail(val habitId: Long) : Screen
    object Profile : Screen
}

data class DayActivityBar(
    val label: String,
    val percentage: Float, // 0.0 to 1.0
    val isToday: Boolean
)

data class HabitUiState(
    val screen: Screen = Screen.Onboarding,
    val habits: List<HabitEntity> = emptyList(),
    val selectedHabitId: Long? = null,
    val showAddForm: Boolean = false,
    val newHabitName: String = "",
    val notificationsOn: Boolean = true,
    val reminderTime: String = "8:00 AM",
    val celebrationData: CelebrationData? = null,
    val activeNavTab: NavTab = NavTab.HOME
)

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository
    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = HabitRepository(database.habitDao())

        // Seed initial data if first launch
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }

        // Collect habits from Room database
        viewModelScope.launch {
            repository.allHabits.collect { habitList ->
                _uiState.update { it.copy(habits = habitList) }
            }
        }
    }

    fun startApp() {
        _uiState.update { it.copy(screen = Screen.Home, activeNavTab = NavTab.HOME) }
    }

    fun navigateToHome() {
        _uiState.update { it.copy(screen = Screen.Home, selectedHabitId = null, activeNavTab = NavTab.HOME) }
    }

    fun navigateToProfile() {
        _uiState.update { it.copy(screen = Screen.Profile, selectedHabitId = null, activeNavTab = NavTab.PROFILE) }
    }

    fun openHabitDetail(habitId: Long) {
        _uiState.update { it.copy(screen = Screen.Detail(habitId), selectedHabitId = habitId) }
    }

    fun toggleAddForm() {
        _uiState.update { it.copy(showAddForm = !it.showAddForm) }
    }

    fun onNewHabitNameChanged(name: String) {
        _uiState.update { it.copy(newHabitName = name) }
    }

    fun addHabit() {
        val name = _uiState.value.newHabitName.trim()
        if (name.isNotEmpty()) {
            viewModelScope.launch {
                repository.addHabit(name)
                _uiState.update { it.copy(newHabitName = "", showAddForm = false) }
            }
        }
    }

    fun toggleCheckIn(habit: HabitEntity) {
        viewModelScope.launch {
            val result = repository.toggleCheckIn(habit)
            if (result.hitMilestone != null) {
                _uiState.update {
                    it.copy(
                        celebrationData = CelebrationData(
                            habitName = result.updatedHabit.name,
                            streak = result.hitMilestone
                        )
                    )
                }
            }
        }
    }

    fun deleteSelectedHabit(habitId: Long) {
        viewModelScope.launch {
            repository.deleteHabitById(habitId)
            _uiState.update { it.copy(screen = Screen.Home, selectedHabitId = null) }
        }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(celebrationData = null) }
    }

    fun toggleNotifications() {
        _uiState.update { it.copy(notificationsOn = !it.notificationsOn) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        val isAm = hour < 12
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val displayMinute = String.format("%02d", minute)
        val amPm = if (isAm) "AM" else "PM"
        val timeString = "$displayHour:$displayMinute $amPm"
        _uiState.update { it.copy(reminderTime = timeString) }
    }

    fun getDayActivityBars(habits: List<HabitEntity>): List<DayActivityBar> {
        val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
        val total = habits.size
        return dayLabels.mapIndexed { index, label ->
            val count = habits.count { habit ->
                if (index < 6) {
                    if (index < habit.historyDays.size) habit.historyDays[index] else false
                } else {
                    HabitRepository.isCheckedToday(habit)
                }
            }
            val percentage = if (total > 0) count.toFloat() / total.toFloat() else 0f
            DayActivityBar(
                label = label,
                percentage = percentage,
                isToday = index == 6
            )
        }
    }
}
