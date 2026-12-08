package com.dongheon.dailyquote.ui

import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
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
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Content
import com.dongheon.dailyquote.i18n.t
import java.time.Duration
import java.time.LocalDateTime

/** 내 서재 > 알람: 여러 개 등록(무제한), 라벨 프리셋, 요일 반복, 소리/진동, 켜고 끄기 */
@Composable
fun AlarmSection() {
    val context = LocalContext.current
    LaunchedEffect(Unit) { WakeAlarms.load(context) }
    val alarms = WakeAlarms.list
    // null: 닫힘, -1: 새 알람, 그 외: 수정할 알람 id
    var editing by remember { mutableStateOf<Int?>(null) }
    val needsFullScreenPermission = Build.VERSION.SDK_INT >= 34 &&
        !context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionTitle(t("al_header"))
                Text(nextAlarmSummary(alarms), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalIconButton(onClick = { editing = -1 }) {
                Icon(Icons.Filled.Add, contentDescription = t("al_add"))
            }
        }
        if (needsFullScreenPermission) {
            TextButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
                        .setData(Uri.parse("package:${context.packageName}"))
                )
            }) { Text("⚠️ " + t("al_fullscreen")) }
        }
        Spacer(Modifier.height(12.dp))
        if (alarms.isEmpty()) {
            Text(t("al_empty"), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
        }
        alarms.forEach { a ->
            AlarmCard(
                alarm = a,
                onToggle = { WakeAlarms.update(context, a.copy(enabled = it)) },
                onEdit = { editing = a.id },
                onDelete = { WakeAlarms.delete(context, a.id) },
                onDaysChange = { WakeAlarms.update(context, a.copy(days = it, enabled = true)) },
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    editing?.let { id ->
        AlarmEditDialog(
            existing = alarms.firstOrNull { it.id == id },
            onDismiss = { editing = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AlarmEditDialog(existing: WakeAlarm?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val presets = Content.alarmPresets(AppStore.locale)
    val state = rememberTimePickerState(
        initialHour = existing?.hour ?: 7,
        initialMinute = existing?.minute ?: 0,
        is24Hour = false,
    )
    var label by remember { mutableStateOf(existing?.label ?: presets[0]) }
    var sound by remember { mutableStateOf(existing?.soundType ?: "ring") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) t("al_new") else t("al_edit")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TimeInput(state = state)
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it.take(30) },
                    label = { Text(t("al_label")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { p ->
                        FilterChip(selected = label == p, onClick = { label = p }, label = { Text(p) })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = sound == "ring", onClick = { sound = "ring" }, label = { Text(t("al_sound_ring")) })
                    FilterChip(selected = sound == "vibrate", onClick = { sound = "vibrate" }, label = { Text(t("al_sound_vibe")) })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (existing == null) {
                    WakeAlarms.add(context, state.hour, state.minute, (1..5).toSet(), label, sound)
                } else {
                    WakeAlarms.update(
                        context,
                        existing.copy(hour = state.hour, minute = state.minute, label = label, soundType = sound, enabled = true),
                    )
                }
                onDismiss()
            }) { Text(t("save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t("cancel")) } },
    )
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
    OgeulCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable(onClick = onEdit)) {
                    if (alarm.label.isNotBlank()) {
                        Text(
                            alarm.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = dim),
                        )
                    }
                    Text(
                        clockText(alarm.hour, alarm.minute),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Light,
                        maxLines = 1,
                        softWrap = false,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = dim),
                    )
                    Text(
                        (if (alarm.soundType == "vibrate") t("al_sound_vibe") else t("al_sound_ring")) + " · " +
                            if (alarm.days.isEmpty()) t("al_once") else repeatLabel(alarm.days),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = t("delete")) }
                Switch(checked = alarm.enabled, onCheckedChange = onToggle)
            }
            Spacer(Modifier.height(8.dp))
            // 요일 7칸: 같은 너비의 동그라미, 글자는 넘치면 줄여서 한 줄로
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                (1..7).forEach { d ->
                    val on = d in alarm.days
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 36.dp)
                            .clip(CircleShape)
                            .background(if (on) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            .border(
                                1.dp,
                                if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                CircleShape,
                            )
                            .clickable { onDaysChange(if (on) alarm.days - d else alarm.days + d) }
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                    ) {
                        FitText(
                            t("day_$d"),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (on) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}

private fun repeatLabel(days: Set<Int>): String = when (days) {
    (1..7).toSet() -> t("al_daily")
    (1..5).toSet() -> t("al_weekdays")
    setOf(6, 7) -> t("al_weekend")
    else -> t("al_days", days.sorted().joinToString(", ") { t("day_$it") })
}

private fun nextAlarmSummary(alarms: List<WakeAlarm>): String {
    val now = LocalDateTime.now()
    val next = alarms.filter { it.enabled }.minOfOrNull { WakeAlarms.nextTrigger(it, now) }
        ?: return t("al_sub")
    val d = Duration.between(now, next)
    val h = d.toHours().toInt()
    val m = (d.toMinutes() % 60).toInt()
    return t("al_next", if (h > 0) t("al_hm", h, m) else t("al_m", m.coerceAtLeast(1)))
}
