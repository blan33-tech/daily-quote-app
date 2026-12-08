package com.dongheon.dailyquote.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// 오글 디자인 시스템: 포근한 크림 배경 + 코랄 오렌지 & 웜 옐로우 포인트
val Cream = Color(0xFFFDFBF7)
val WarmWhite = Color(0xFFF7F2E9)
val Coral = Color(0xFFFF7E5F)
val WarmYellow = Color(0xFFFEB47B)
val Ink = Color(0xFF4A3F35)
val SoftInk = Color(0xFF8C7B6B)

/** 코랄 → 옐로우 그라데이션 (버튼·배지 강조용) */
val SunsetBrush = Brush.horizontalGradient(listOf(Coral, WarmYellow))

// 예전 이름 호환
val Paper = Cream
val Accent = Coral

private val Colors = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE3D9),
    onPrimaryContainer = Ink,
    secondary = WarmYellow,
    onSecondary = Ink,
    secondaryContainer = Color(0xFFFFEBD6),
    onSecondaryContainer = Ink,
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = Color.White,
    onSurfaceVariant = SoftInk,
    surfaceContainer = WarmWhite,
    surfaceContainerHigh = WarmWhite,
    outline = Color(0xFFE8DDCC),
    outlineVariant = Color(0xFFF0E6D8),
)

@Composable
fun DailyQuoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
