package com.dongheon.dailyquote.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Paper = Color(0xFFF8F1E7)
val Ink = Color(0xFF5B4636)
val Accent = Color(0xFFD9864A)

private val Colors = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6DCC3),
    onPrimaryContainer = Ink,
    secondaryContainer = Color(0xFFF1E2CF),
    onSecondaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFFFFBF5),
    onSurfaceVariant = Color(0xFF8A7563),
    surfaceContainer = Color(0xFFF3E9DB),
)

@Composable
fun DailyQuoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
