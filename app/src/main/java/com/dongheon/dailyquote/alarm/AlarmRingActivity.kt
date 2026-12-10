package com.dongheon.dailyquote.alarm

import android.app.KeyguardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dongheon.dailyquote.MainActivity
import com.dongheon.dailyquote.Quotes
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Content
import com.dongheon.dailyquote.i18n.t
import com.dongheon.dailyquote.ui.DailyQuoteTheme
import com.dongheon.dailyquote.ui.OgeulCard
import com.dongheon.dailyquote.ui.DeepBrush
import com.dongheon.dailyquote.ui.Ivory
import com.dongheon.dailyquote.ui.SageMist
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 알람이 울릴 때 잠금화면 위에 뜨는 전체 화면.
 * 그냥 닫는 대신 '오늘의 문장 마음에 새기기' 버튼을 2초 꾹 눌러야 해제되고, 해제하면 10초 기분 체크로 이어집니다.
 */
class AlarmRingActivity : ComponentActivity() {
    private var alarmId = 0
    private var preview = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppStore.init(this)
        Quotes.ensureLoaded(this)
        preview = intent.getBooleanExtra(WakeAlarms.EXTRA_PREVIEW, false)
        alarmId = intent.getIntExtra(WakeAlarms.EXTRA_ALARM_ID, 0)
        val label = intent.getStringExtra(WakeAlarms.EXTRA_LABEL).orEmpty()
        if (!preview) showOverLockScreen()
        val quote = Content.todayQuote(AppStore.locale, LocalDate.now().toEpochDay())

        setContent {
            DailyQuoteTheme {
                RingScreen(
                    label = label,
                    preview = preview,
                    quoteText = quote.text,
                    quoteAuthor = quote.author,
                    onDismiss = {
                        if (!preview) WakeAlarms.stopRinging(this, alarmId)
                        startActivity(
                            Intent(this, MainActivity::class.java)
                                .putExtra(MainActivity.EXTRA_OPEN_MOOD, true)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        )
                        finish()
                    },
                    onSnooze = {
                        if (!preview) {
                            WakeAlarms.stopRinging(this, alarmId)
                            WakeAlarms.snooze(this, alarmId)
                        }
                        finish()
                    },
                )
            }
        }
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            getSystemService(KeyguardManager::class.java)?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}

private const val HOLD_MILLIS = 2000

@Composable
private fun RingScreen(
    label: String,
    preview: Boolean,
    quoteText: String,
    quoteAuthor: String,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
) {
    val locale = AppStore.locale
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) { now = LocalTime.now(); delay(1000) }
    }
    val loc = Locale.forLanguageTag(locale)
    val timeFmt = remember(locale) { DateTimeFormatter.ofPattern("h:mm", loc) }
    val dateText = remember(locale) { LocalDate.now().format(DateTimeFormatter.ofPattern(t("cal_day_pattern"), loc)) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SageMist, Ivory))),
        contentAlignment = Alignment.Center,
    ) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (preview) {
            Text(t("ring_preview"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
        }
        Text(label.ifBlank { t("ring_title") }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(
            (if (now.hour < 12) t("am") else t("pm")) + " " + now.format(timeFmt),
            fontSize = 54.sp, fontWeight = FontWeight.Light,
        )
        Text(dateText, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        OgeulCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(t("ring_today"), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(quoteText, fontSize = 21.sp, lineHeight = 32.sp, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text("— $quoteAuthor", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(36.dp))
        HoldToDismissButton(onDismiss)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onSnooze, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(t("ring_snooze", WakeAlarms.SNOOZE_MINUTES), textAlign = TextAlign.Center)
        }
    }
    }
}

/** 2초 동안 꾹 누르면 게이지가 차오르고, 다 차면 알람이 해제됩니다. */
@Composable
private fun HoldToDismissButton(onDone: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    var pressing by remember { mutableStateOf(false) }
    val fill = remember { Animatable(0f) }
    val done by rememberUpdatedState(onDone)

    LaunchedEffect(pressing) {
        if (pressing) {
            fill.animateTo(1f, tween(HOLD_MILLIS, easing = LinearEasing))
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            done()
        } else {
            fill.animateTo(0f, tween(250))
        }
    }

    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    pressing = true
                    waitForUpOrCancellation()
                    pressing = false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .fillMaxWidth(fill.value.coerceAtLeast(0.001f))
                .background(DeepBrush)
        )
        Text(
            if (pressing) t("ring_holding") else "🌿 " + t("ring_hold"),
            color = if (fill.value > 0.5f) Color.White else MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}
