package com.dongheon.dailyquote.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

// 오글 디자인 시스템 (Gemini 제안 기반): 따뜻한 아이보리 + 세이지 그린 + 안개빛 블루 + 달빛 베이지
val Ivory = Color(0xFFF5F2EC)
val CardIvory = Color(0xFFFBF9F5)
val Sage = Color(0xFF5E7D66)
val SageDeep = Color(0xFF526E59)
val SageMist = Color(0xFFDCE8DF)
val Mist = Color(0xFF6E8CA0)
val MistLight = Color(0xFFDCE8F0)
val Moon = Color(0xFFB89E72)
val Ink = Color(0xFF232623)
val SoftInk = Color(0xFF575C57)

/** 은은한 배지·하이라이트용 (세이지 민트 → 안개빛 블루). 위에 올리는 글자는 onPrimaryContainer. */
val CalmBrush = Brush.linearGradient(listOf(SageMist, MistLight))

/** 채워지는 게이지 등 진한 강조용 (세이지 → 안개빛 블루). 위 글자는 흰색. */
val DeepBrush = Brush.horizontalGradient(listOf(Sage, Mist))

private val Colors = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = SageMist,
    onPrimaryContainer = Color(0xFF1C3323),
    secondary = Mist,
    onSecondary = Color.White,
    secondaryContainer = MistLight,
    onSecondaryContainer = Color(0xFF1E3340),
    tertiary = Moon,
    onTertiary = Color.White,
    background = Ivory,
    onBackground = Ink,
    surface = Ivory,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE6E1D6),
    onSurfaceVariant = SoftInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CardIvory,
    surfaceContainer = CardIvory,
    surfaceContainerHigh = Color(0xFFEFEBE3),
    surfaceContainerHighest = Color(0xFFE6E1D6),
    outline = Color(0xFF868C84),
    outlineVariant = Color(0xFFD7D2C7),
)

/**
 * 시스템 글자 크기를 아주 크게 해도 화면이 무너지지 않도록 앱 안에서는 최대 1.3배까지만 키웁니다.
 * (각 화면도 weight·줄바꿈으로 큰 글자에 대응하고, 이 값은 마지막 안전장치입니다.)
 */
private const val MAX_FONT_SCALE = 1.3f

@Composable
fun DailyQuoteTheme(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val capped = if (density.fontScale > MAX_FONT_SCALE) Density(density.density, MAX_FONT_SCALE) else density
    CompositionLocalProvider(LocalDensity provides capped) {
        MaterialTheme(colorScheme = Colors, content = content)
    }
}
