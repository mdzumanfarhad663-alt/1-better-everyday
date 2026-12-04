package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HabitEntity
import com.example.data.repository.HabitRepository
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorAccentDark
import com.example.ui.theme.ColorBg
import com.example.ui.theme.ColorDivider
import com.example.ui.theme.ColorNeutral300
import com.example.ui.theme.ColorNeutral600
import com.example.ui.theme.ColorNeutral700
import com.example.ui.theme.ColorText

@Composable
fun HabitDetailScreen(
    habit: HabitEntity?,
    onBackClick: () -> Unit,
    onToggleCheckIn: () -> Unit,
    onDeleteHabit: () -> Unit,
    onRenameHabit: (String) -> Unit = {},
    onResetHabit: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    if (habit == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ColorBg)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Habit not found", color = ColorText)
        }
        return
    }

    val isChecked = HabitRepository.isCheckedToday(habit)
    val weekCells = HabitRepository.getWeekCells(habit)
    val monthCells = HabitRepository.getMonthGridCells(habit)
    val dayLabels = HabitRepository.lastSevenDayLabels()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBg)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .verticalScroll(rememberScrollState())
            .testTag("habit_detail_screen")
    ) {
        // Back button: 48dp touch target, same behaviour as system Back.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("detail_back_button")
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to habits",
                    tint = ColorText
                )
            }
            Text(
                text = "BACK",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.08.sp,
                    color = ColorText
                )
            )
        }

        Text(
            text = "HABIT",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.1.sp,
                color = ColorAccentDark
            ),
            modifier = Modifier.testTag("detail_kicker")
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = habit.name,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ColorText
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 2.dp, bottom = 4.dp)
                    .testTag("detail_title")
            )
            IconButton(
                onClick = { showRenameDialog = true },
                modifier = Modifier.testTag("rename_habit_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Rename habit",
                    tint = ColorNeutral600
                )
            }
        }

        // Huge Streak Display
        Text(
            text = "${habit.streak}",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 46.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ColorAccent
            ),
            modifier = Modifier
                .padding(top = 10.dp)
                .testTag("detail_streak_number")
        )

        Text(
            text = "day streak",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                color = ColorNeutral700
            ),
            modifier = Modifier.padding(bottom = 22.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(ColorDivider)
        )

        // This Week Section
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "THIS WEEK",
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
                .padding(top = 10.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            weekCells.forEachIndexed { index, done ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .background(if (done) ColorAccent else ColorNeutral300)
                    )
                    Text(
                        text = dayLabels[index],
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            color = ColorNeutral600
                        )
                    )
                }
            }
        }

        // Last 4 Weeks Section
        Text(
            text = "LAST 4 WEEKS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.08.sp,
                color = ColorText
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 4 rows of 7 days
            for (row in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val index = row * 7 + col
                        val done = monthCells.getOrElse(index) { false }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(if (done) ColorAccent else ColorNeutral300)
                        )
                    }
                }
            }
        }

        // Action Buttons
        Button(
            onClick = onToggleCheckIn,
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorAccent,
                contentColor = ColorBg
            ),
            shape = MaterialTheme.shapes.extraSmall,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_check_in_button")
        ) {
            Text(
                text = if (isChecked) "Checked in today ✓" else "Check in today",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Reset habit (start over)",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorText
            ),
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = { showResetConfirmDialog = true }
                )
                .padding(vertical = 12.dp)
                .testTag("reset_habit_button")
        )

        Text(
            text = "Delete habit",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorAccentDark
            ),
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = { showDeleteConfirmDialog = true }
                )
                .padding(vertical = 12.dp)
                .testTag("delete_habit_button")
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Text(
                    text = "Delete Habit",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${habit.name}\"? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteHabit()
                    },
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text(
                        text = "Delete",
                        color = ColorAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmDialog = false }
                ) {
                    Text("Cancel", color = ColorText)
                }
            },
            containerColor = ColorBg,
            textContentColor = ColorText,
            titleContentColor = ColorText
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Start \"${habit.name}\" over?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This sets the streak to 0 and clears all completion history " +
                        "(the ${habit.streak}-day streak and the 4-week grid). " +
                        "The name and your reminder stay. You can undo right after."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetHabit()
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset", color = ColorAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancel", color = ColorText)
                }
            },
            containerColor = ColorBg,
            textContentColor = ColorText,
            titleContentColor = ColorText
        )
    }

    if (showRenameDialog) {
        var draft by remember(habit.id) { mutableStateOf(habit.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename habit", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(60) },
                    singleLine = true,
                    label = { Text("Habit name") },
                    modifier = Modifier.testTag("rename_field")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = draft.isNotBlank(),
                    onClick = {
                        showRenameDialog = false
                        onRenameHabit(draft)
                    }
                ) {
                    Text("Save", color = ColorAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel", color = ColorText)
                }
            },
            containerColor = ColorBg,
            textContentColor = ColorText,
            titleContentColor = ColorText
        )
    }
}
