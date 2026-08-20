package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorBg
import com.example.ui.theme.ColorText

data class CelebrationData(
    val habitName: String,
    val streak: Int
)

@Composable
fun CelebrationOverlay(
    celebrationData: CelebrationData?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = celebrationData != null,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        if (celebrationData != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ColorAccent)
                    .padding(horizontal = 36.dp, vertical = 48.dp)
                    .testTag("celebration_overlay")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "MILESTONE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.14.sp,
                            color = ColorBg.copy(alpha = 0.85f)
                        )
                    )

                    Text(
                        text = "${celebrationData.streak}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 90.sp,
                            lineHeight = 90.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ColorBg
                        ),
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    Text(
                        text = "days of ${celebrationData.habitName}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ColorBg
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Box(
                        modifier = Modifier
                            .padding(top = 20.dp)
                            .width(80.dp)
                            .height(2.dp)
                            .background(ColorBg.copy(alpha = 0.6f))
                    )

                    Text(
                        text = "That's real, compounding progress. Keep the streak alive tomorrow.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.sp,
                            color = ColorBg.copy(alpha = 0.9f)
                        ),
                        modifier = Modifier.padding(top = 20.dp, end = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    ElevatedButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = ColorBg,
                            contentColor = ColorText
                        ),
                        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("celebration_continue_button")
                    ) {
                        Text(
                            text = "Continue →",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
        }
    }
}
