package com.lifequest.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LifeQuestColors = darkColorScheme(
    primary = BluePrimary,
    secondary = BlueLight,
    background = NavyBackground,
    surface = NavySurface,
    onPrimary = Color.White,
    onBackground = TextWhite,
    onSurface = TextWhite,
    onSurfaceVariant = TextMuted
)

@Composable
fun LifeQuestAndroidTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LifeQuestColors, typography = Typography, content = content)
}
