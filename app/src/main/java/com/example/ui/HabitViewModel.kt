package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.HabitEntity
import com.example.BuildConfig
import com.example.data.repository.HabitRepository
import com.example.data.repository.ResetSnapshot
import com.example.data.settings.SettingsStore
import com.example.reminders.ReminderScheduler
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
    val notificationsOn: Boolean = false,
    val reminderTime: String = "8:00 PM",
    val celebrationData: CelebrationData? = null,
    val activeNavTab: NavTab = NavTab.HOME,
    val pendingResetUndo: ResetSnapshot? = null
)

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository
    private val settings = SettingsStore(application)
    private val _uiState = MutableStateFlow(
        HabitUiState(
            screen = if (settings.onboarded) Screen.Home else Screen.Onboarding,
            notificationsOn = settings.remindersEnabled,
            reminderTime = SettingsStore.formatTime(settings.reminderHour, settings.reminderMinute)
        )
    )
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = HabitRepository(database.habitDao())

        // Demo data only in debug builds; real users start with an empty list.
        if (BuildConfig.DEBUG) {
            viewModelScope.launch { repository.seedDemoDataIfEmpty() }
        }

        viewModelScope.launch {
            repository.allHabits.collect { habitList ->
                _uiState.update { it.copy(habits = habitList) }
            }
        }
    }

    /** Called when the app comes to the foreground so "today" rolls over after midnight. */
    fun onAppResumed() {
        repository.refreshToday()
    }

    fun startApp() {
        settings.onboarded = true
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

    /** Opened from a reminder notification: skip onboarding and land on the habit (or Home). */
    fun openFromNotification(habitId: Long?) {
        settings.onboarded = true
        if (habitId != null && habitId > 0) openHabitDetail(habitId) else navigateToHome()
    }

    fun toggleAddForm() {
        _uiState.update { it.copy(showAddForm = !it.showAddForm, newHabitName = "") }
    }

    fun closeAddForm() {
        _uiState.update { it.copy(showAddForm = false, newHabitName = "") }
    }

    fun onNewHabitNameChanged(name: String) {
        _uiState.update { it.copy(newHabitName = name.take(MAX_NAME_LENGTH)) }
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

    fun renameHabit(habitId: Long, newName: String) {
        val name = newName.trim().take(MAX_NAME_LENGTH)
        if (name.isEmpty()) return
        viewModelScope.launch { repository.renameHabit(habitId, name) }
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

    /** "Start over": clears streak and history, keeps name and reminder. Undo is offered. */
    fun resetHabit(habitId: Long) {
        viewModelScope.launch {
            val snapshot = repository.resetHabit(habitId) ?: return@launch
            _uiState.update { it.copy(pendingResetUndo = snapshot) }
        }
    }

    fun undoReset() {
        val snapshot = _uiState.value.pendingResetUndo ?: return
        _uiState.update { it.copy(pendingResetUndo = null) }
        viewModelScope.launch { repository.undoReset(snapshot) }
    }

    fun clearResetUndo() {
        _uiState.update { it.copy(pendingResetUndo = null) }
    }

    fun deleteSelectedHabit(habitId: Long) {
        viewModelScope.launch {
            repository.deleteHabitById(habitId)
            _uiState.update { it.copy(screen = Screen.Home, selectedHabitId = null, activeNavTab = NavTab.HOME) }
        }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(celebrationData = null) }
    }

    /** Turns the daily reminder on/off. The UI requests notification permission before enabling. */
    fun setRemindersEnabled(enabled: Boolean) {
        settings.remindersEnabled = enabled
        ReminderScheduler.sync(getApplication())
        _uiState.update { it.copy(notificationsOn = enabled) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        settings.reminderHour = hour
        settings.reminderMinute = minute
        ReminderScheduler.sync(getApplication())
        _uiState.update { it.copy(reminderTime = SettingsStore.formatTime(hour, minute)) }
    }

    /** Completion rate per day for the last 7 days (today last), with weekday labels. */
    fun getDayActivityBars(habits: List<HabitEntity>): List<DayActivityBar> {
        val labels = HabitRepository.lastSevenDayLabels()
        val total = habits.size
        val weeks = habits.map { HabitRepository.getWeekCells(it) }
        return labels.mapIndexed { index, label ->
            val count = weeks.count { it[index] }
            DayActivityBar(
                label = label,
                percentage = if (total > 0) count.toFloat() / total else 0f,
                isToday = index == 6
            )
        }
    }

    companion object {
        const val MAX_NAME_LENGTH = 60
    }
}
