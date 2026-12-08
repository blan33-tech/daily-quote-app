package com.dongheon.dailyquote.ui

import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dongheon.dailyquote.alarm.WakeAlarm
import com.dongheon.dailyquote.alarm.WakeAlarms
import java.time.Duration
import java.time.LocalDateTime

private val DayLabels = listOf(1 to "월", 2 to "화", 3 to "수", 4 to "목", 5 to "금", 6 to "토", 7 to "일")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen() {
    val context = LocalContext.current
    LaunchedEffect(Unit) { WakeAlarms.load(context) }
    val alarms = WakeAlarms.list
    // null: 닫힘, -1: 새 알람, 그 외: 수정할 알람 id
    var editing by remember { mutableStateOf<Int?>(null) }

    val needsFullScreenPermission = Build.VERSION.SDK_INT >= 34 &&
        !context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(top = 32.dp)) {
            Text(
                "⏰ 기상 알람",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                nextAlarmSummary(alarms),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            if (needsFullScreenPermission) {
                TextButton(
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
                                .setData(Uri.parse("package:${context.packageName}"))
                        )
                    },
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) { Text("잠금화면에 알람 화면을 띄우려면 여기서 '전체 화면 알림'을 허용해 주세요") }
            }
            Spacer(Modifier.height(12.dp))
            if (alarms.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "아직 알람이 없어요.\n아래 '알람 추가'로 내일 아침을 예약해 보세요.\n일어나면 오늘의 글이 함께 기다리고 있어요.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(alarms, key = { it.id }) { a ->
                        AlarmCard(
                            alarm = a,
                            onToggle = { WakeAlarms.update(context, a.copy(enabled = it)) },
                            onEdit = { editing = a.id },
                            onDelete = { WakeAlarms.delete(context, a.id) },
                            onDaysChange = { WakeAlarms.update(context, a.copy(days = it, enabled = true)) },
                        )
                    }
                    item {
                        TextButton(onClick = { WakeAlarms.ring(context, 0) }) {
                            Text("🔔 알람 화면 미리 보기 (소리가 울려요)")
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { editing = -1 },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("알람 추가") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        )
    }

    editing?.let { id ->
        val existing = alarms.firstOrNull { it.id == id }
        val state = rememberTimePickerState(
            initialHour = existing?.hour ?: 7,
            initialMinute = existing?.minute ?: 0,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (existing == null) "새 알람" else "알람 시간 변경") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    if (existing == null) {
                        WakeAlarms.add(context, state.hour, state.minute, days = (1..5).toSet())
                    } else {
                        WakeAlarms.update(context, existing.copy(hour = state.hour, minute = state.minute, enabled = true))
                    }
                    editing = null
                }) { Text("저장") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("취소") } },
        )
    }
}

@Composable
private fun AlarmCard(
    alarm: WakeAlarm,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDaysChange: (Set<Int>) -> Unit,
) {
    val dim = if (alarm.enabled) 1f else 0.45f
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable(onClick = onEdit)) {
                    Text(
                        ampm(alarm.hour),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = dim),
                    )
                    Text(
                        clock(alarm.hour, alarm.minute),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = dim),
                    )
                }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "삭제") }
                Switch(checked = alarm.enabled, onCheckedChange = onToggle)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                DayLabels.forEach { (value, label) ->
                    val on = value in alarm.days
                    FilterChip(
                        selected = on,
                        onClick = { onDaysChange(if (on) alarm.days - value else alarm.days + value) },
                        label = { Text(label) },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Text(
                if (alarm.days.isEmpty()) "한 번만 울려요" else repeatLabel(alarm.days),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun ampm(hour: Int) = if (hour < 12) "오전" else "오후"

private fun clock(hour: Int, minute: Int): String {
    val h = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "%d:%02d".format(h, minute)
}

private fun repeatLabel(days: Set<Int>): String = when (days) {
    (1..7).toSet() -> "매일"
    (1..5).toSet() -> "평일마다"
    setOf(6, 7) -> "주말마다"
    else -> DayLabels.filter { it.first in days }.joinToString(", ") { it.second } + "요일마다"
}

private fun nextAlarmSummary(alarms: List<WakeAlarm>): String {
    val now = LocalDateTime.now()
    val next = alarms.filter { it.enabled }.minOfOrNull { WakeAlarms.nextTrigger(it, now) }
        ?: return "일어나면 오늘의 글이 함께해요"
    val d = Duration.between(now, next)
    val h = d.toHours()
    val m = d.toMinutes() % 60
    val inText = if (h > 0) "${h}시간 ${m}분 후" else "${m.coerceAtLeast(1)}분 후"
    return "다음 알람: $inText · 일어나면 오늘의 글이 함께해요"
}
