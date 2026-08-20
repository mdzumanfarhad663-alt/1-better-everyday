package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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

@Composable
fun OnboardingScreen(
    onGetStartedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorAccent)
            .statusBarsPadding()
            .padding(horizontal = 28.dp, vertical = 40.dp)
            .testTag("onboarding_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Column {
                Text(
                    text = "01 / HABIT TRACKER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.14.sp,
                        color = ColorBg.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier.testTag("onboarding_kicker")
                )

                Text(
                    text = "GET\n1% BETTER\nEVERY DAY",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ColorBg
                    ),
                    modifier = Modifier
                        .padding(top = 28.dp)
                        .testTag("onboarding_title")
                )

                Box(
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(ColorBg.copy(alpha = 0.5f))
                )

                Text(
                    text = "Small, consistent habits compound. Improve by just 1% a day and you finish the year 37.8× better.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = ColorBg.copy(alpha = 0.9f)
                    ),
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .testTag("onboarding_description")
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "1.01³⁶⁵ = 37.8×",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ColorBg
                    ),
                    modifier = Modifier.testTag("onboarding_formula")
                )

                ElevatedButton(
                    onClick = onGetStartedClick,
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = ColorBg,
                        contentColor = ColorText
                    ),
                    elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("get_started_button")
                ) {
                    Text(
                        text = "Get started →",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
