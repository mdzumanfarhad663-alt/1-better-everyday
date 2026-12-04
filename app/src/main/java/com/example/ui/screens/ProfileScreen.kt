package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HabitEntity
import com.example.data.repository.HabitRepository
import com.example.ui.DayActivityBar
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorAccentDark
import com.example.ui.theme.ColorBg
import com.example.ui.theme.ColorDivider
import com.example.ui.theme.ColorNeutral400
import com.example.ui.theme.ColorNeutral600
import com.example.ui.theme.ColorNeutral700
import com.example.ui.theme.ColorText
import java.util.Calendar

@Composable
fun ProfileScreen(
    habits: List<HabitEntity>,
    dayBars: List<DayActivityBar>,
    notificationsOn: Boolean,
    reminderTime: String,
    onToggleNotifications: () -> Unit,
    onSetReminderTime: (Int, Int) -> Unit,
    notificationsBlocked: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAboutDialog by remember { mutableStateOf(false) }

    val totalHabits = habits.size
    val longestStreak = habits.maxOfOrNull { it.streak } ?: 0
    val doneTodayCount = habits.count { HabitRepository.isCheckedToday(it) }
    val todayPct = if (totalHabits > 0) (doneTodayCount * 100) / totalHabits else 0
    val weekCheckinTotal = habits.sumOf { habit ->
        HabitRepository.getWeekCells(habit).count { it }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBg)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
            .testTag("profile_screen")
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "PROFILE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.1.sp,
                color = ColorAccentDark
            ),
            modifier = Modifier.testTag("profile_kicker")
        )

        Text(
            text = "Your progress",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ColorText
            ),
            modifier = Modifier
                .padding(top = 2.dp, bottom = 20.dp)
                .testTag("profile_title")
        )

        // 2x2 Metric Grid with Crisp Border System
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = ColorDivider)
                .testTag("metric_grid")
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                MetricCell(
                    value = "$totalHabits",
                    label = "habits tracked",
                    valueColor = ColorText,
                    hasRightBorder = true,
                    hasBottomBorder = true,
                    modifier = Modifier.weight(1f)
                )
                MetricCell(
                    value = "$longestStreak",
                    label = "longest streak",
                    valueColor = ColorAccent,
                    hasRightBorder = false,
                    hasBottomBorder = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                MetricCell(
                    value = "$weekCheckinTotal",
                    label = "check-ins this week",
                    valueColor = ColorText,
                    hasRightBorder = true,
                    hasBottomBorder = false,
                    modifier = Modifier.weight(1f)
                )
                MetricCell(
                    value = "$todayPct%",
                    label = "done today",
                    valueColor = ColorText,
                    hasRightBorder = false,
                    hasBottomBorder = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Weekly Activity Bar Chart
        Spacer(modifier = Modifier.height(26.dp))
        Text(
            text = "WEEKLY ACTIVITY",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.08.sp,
                color = ColorText
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            dayBars.forEach { bar ->
                val barHeight = (bar.percentage * 75f).coerceAtLeast(6f).dp
                val barColor = if (bar.isToday) ColorAccent else ColorNeutral400

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight)
                            .background(barColor)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            color = ColorNeutral600
                        )
                    )
                }
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 26.dp, bottom = 6.dp)
                .height(2.dp)
                .background(ColorDivider)
        )

        // Settings Buttons
        ProfileSettingItem(
            text = "Reminder time · $reminderTime",
            icon = Icons.Default.Schedule,
            onClick = {
                val calendar = Calendar.getInstance()
                val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
                val currentMinute = calendar.get(Calendar.MINUTE)
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        onSetReminderTime(hourOfDay, minute)
                    },
                    currentHour,
                    currentMinute,
                    false
                ).show()
            },
            testTag = "setting_reminder_time"
        )

        ProfileSettingItem(
            text = "Daily reminder · " + when {
                notificationsOn && notificationsBlocked -> "Blocked in system settings"
                notificationsOn -> "On"
                else -> "Off"
            },
            icon = Icons.Default.Notifications,
            onClick = onToggleNotifications,
            testTag = "setting_notifications"
        )

        ProfileSettingItem(
            text = "About 1% Better",
            icon = Icons.Default.Info,
            onClick = { showAboutDialog = true },
            testTag = "setting_about"
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text(
                    text = "1% Better Philosophy",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "The Power of Atomic Habits:",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ColorAccent
                        )
                    )
                    Text(
                        text = "• 1% better every day for a year:\n  1.01³⁶⁵ = 37.78× (3780% improvement)\n\n• 1% worse every day for a year:\n  0.99³⁶⁵ = 0.03× (decline to near zero)",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "Habits are the compound interest of self-improvement. Consistency beats intensity.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ColorNeutral700
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showAboutDialog = false }
                ) {
                    Text("Got it", color = ColorAccent, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ColorBg,
            textContentColor = ColorText,
            titleContentColor = ColorText
        )
    }
}

@Composable
private fun MetricCell(
    value: String,
    label: String,
    valueColor: Color,
    hasRightBorder: Boolean,
    hasBottomBorder: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(ColorBg)
            .drawBehind {
                if (hasRightBorder) {
                    drawLine(
                        color = ColorDivider,
                        start = Offset(size.width, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                if (hasBottomBorder) {
                    drawLine(
                        color = ColorDivider,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                color = ColorNeutral700
            )
        )
    }
}

@Composable
private fun ProfileSettingItem(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ColorAccent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorText
            )
        )
    }
}
