package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HabitEntity
import com.example.data.repository.HabitRepository
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorBg
import com.example.ui.theme.ColorDivider
import com.example.ui.theme.ColorNeutral300
import com.example.ui.theme.ColorNeutral700
import com.example.ui.theme.ColorText

@Composable
fun HabitRowItem(
    habit: HabitEntity,
    onRowClick: () -> Unit,
    onToggleCheckIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isChecked = HabitRepository.isCheckedToday(habit)
    val weekCells = HabitRepository.getWeekCells(habit)
    val currentStreak = habit.streak

    val checkboxBg by animateColorAsState(
        targetValue = if (isChecked) ColorAccent else Color.Transparent,
        label = "checkboxBg"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onRowClick
            )
            .testTag("habit_row_${habit.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Square checkbox matching the modernist design
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(32.dp)
                    .border(width = 1.5.dp, color = ColorDivider)
                    .background(checkboxBg)
                    .toggleable(
                        value = isChecked,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        role = Role.Checkbox,
                        onValueChange = { onToggleCheckIn() }
                    )
                    .semantics { contentDescription = "Done today: ${habit.name}" }
                    .testTag("habit_checkbox_${habit.id}")
            ) {
                if (isChecked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = ColorBg,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Habit Name & Streak
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorText
                    )
                )
                Text(
                    text = "$currentStreak-day streak",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = ColorNeutral700
                    )
                )
            }

            // 7-day mini vertical bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                weekCells.forEachIndexed { index, done ->
                    Box(
                        modifier = Modifier
                            .width(7.dp)
                            .height(20.dp)
                            .background(if (done) ColorAccent else ColorNeutral300)
                            .testTag("habit_${habit.id}_day_$index")
                    )
                }
            }
        }

        // Bottom hairline divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ColorDivider)
        )
    }
}
