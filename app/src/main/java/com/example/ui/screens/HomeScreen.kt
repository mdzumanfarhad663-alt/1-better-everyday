package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HabitEntity
import com.example.data.repository.HabitRepository
import com.example.ui.components.HabitRowItem
import com.example.ui.components.ProgressRing
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorAccentDark
import com.example.ui.theme.ColorBg
import com.example.ui.theme.ColorDivider
import com.example.ui.theme.ColorNeutral400
import com.example.ui.theme.ColorNeutral500
import com.example.ui.theme.ColorNeutral700
import com.example.ui.theme.ColorSurface
import com.example.ui.theme.ColorText

@Composable
fun HomeScreen(
    habits: List<HabitEntity>,
    showAddForm: Boolean,
    newHabitName: String,
    onHabitClick: (Long) -> Unit,
    onToggleCheckIn: (HabitEntity) -> Unit,
    onToggleAddForm: () -> Unit,
    onNewHabitNameChanged: (String) -> Unit,
    onAddHabitSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalHabits = habits.size
    val doneTodayCount = habits.count { HabitRepository.isCheckedToday(it) }
    val percentage = if (totalHabits > 0) (doneTodayCount * 100) / totalHabits else 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBg)
            .padding(horizontal = 20.dp)
            .testTag("home_screen")
    ) {
        item {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "TODAY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.1.sp,
                    color = ColorAccentDark
                ),
                modifier = Modifier.testTag("home_kicker")
            )

            Text(
                text = "1% Better",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ColorText
                ),
                modifier = Modifier
                    .padding(top = 2.dp, bottom = 20.dp)
                    .testTag("home_title")
            )

            // Daily Completion Stats with Progress Ring
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                ProgressRing(percentage = percentage)

                Column {
                    Text(
                        text = "$doneTodayCount / $totalHabits",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ColorText
                        ),
                        modifier = Modifier.testTag("done_today_count")
                    )
                    Text(
                        text = "habits done today",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = ColorNeutral700
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(ColorDivider)
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Habit Rows or Empty State
        if (habits.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .border(width = 2.dp, color = ColorDivider)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = ColorNeutral500,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "No habits yet",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorText
                        )
                    )

                    Text(
                        text = "Start with one small habit you can do every day. It compounds.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            color = ColorNeutral700
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(ColorDivider)
                )
            }
        } else {
            items(
                items = habits,
                key = { it.id }
            ) { habit ->
                HabitRowItem(
                    habit = habit,
                    onRowClick = { onHabitClick(habit.id) },
                    onToggleCheckIn = { onToggleCheckIn(habit) }
                )
            }
        }

        // Add Habit Section
        item {
            Spacer(modifier = Modifier.height(18.dp))

            if (showAddForm) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_habit_form"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "New habit",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            color = ColorNeutral700
                        )
                    )

                    OutlinedTextField(
                        value = newHabitName,
                        onValueChange = onNewHabitNameChanged,
                        placeholder = {
                            Text(
                                text = "e.g. Stretch 5 minutes",
                                color = ColorNeutral400,
                                fontSize = 14.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ColorSurface,
                            unfocusedContainerColor = ColorSurface,
                            focusedBorderColor = ColorAccent,
                            unfocusedBorderColor = ColorDivider,
                            focusedTextColor = ColorText,
                            unfocusedTextColor = ColorText
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onAddHabitSubmit() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_habit_input")
                    )

                    Button(
                        onClick = onAddHabitSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColorAccent,
                            contentColor = ColorBg
                        ),
                        shape = MaterialTheme.shapes.extraSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("submit_add_habit_button")
                    ) {
                        Text(
                            text = "Add habit",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            } else {
                Text(
                    text = "+ Add a habit",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorAccent
                    ),
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(),
                            onClick = onToggleAddForm
                        )
                        .padding(vertical = 8.dp)
                        .testTag("toggle_add_habit_button")
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
