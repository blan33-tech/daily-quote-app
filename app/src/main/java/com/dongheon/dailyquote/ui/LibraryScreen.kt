package com.dongheon.dailyquote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dongheon.dailyquote.BuildConfig
import com.dongheon.dailyquote.Prefs
import com.dongheon.dailyquote.Quotes
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Content
import com.dongheon.dailyquote.data.Mood
import com.dongheon.dailyquote.i18n.I18n
import com.dongheon.dailyquote.i18n.t
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val sections = listOf("lib_alarm", "lib_calendar", "lib_drawer", "lib_my", "lib_widget", "lib_settings")

@Composable
fun LibraryScreen(prefs: Prefs, onReminderChanged: () -> Unit) {
    var section by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        SectionTitle(t("lib_title"), Modifier.padding(start = 20.dp, top = 20.dp, bottom = 4.dp))
        ScrollableTabRow(
            selectedTabIndex = section,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            sections.forEachIndexed { i, key ->
                Tab(selected = section == i, onClick = { section = i }, text = { Text(t(key)) })
            }
        }
        Box(Modifier.fillMaxSize()) {
            when (section) {
                0 -> AlarmSection()
                1 -> CalendarSection()
                2 -> DrawerSection()
                3 -> MyQuotesSection()
                4 -> WidgetSection()
                else -> SettingsSection(prefs, onReminderChanged)
            }
        }
    }
}

// ---------------- 감정 캘린더 & 월간 리포트 ----------------
@Composable
private fun CalendarSection() {
    val locale = AppStore.locale
    val loc = Locale.forLanguageTag(locale)
    var month by remember { mutableStateOf(YearMonth.now()) }
    var picked by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }
    val logs = AppStore.moodLogs

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        OgeulCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { month = month.minusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null)
                    }
                    Text(
                        month.format(DateTimeFormatter.ofPattern(t("cal_pattern"), loc)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { month = month.plusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                    }
                }
                Row {
                    (1..7).forEach { d ->
                        Text(
                            t("day_$d"), textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                val first = month.atDay(1)
                val offset = first.dayOfWeek.value - 1 // 월요일 시작
                val total = offset + month.lengthOfMonth()
                val rows = (total + 6) / 7
                for (r in 0 until rows) {
                    Row {
                        for (c in 0 until 7) {
                            val dayNum = r * 7 + c - offset + 1
                            Box(Modifier.weight(1f).aspectRatio(0.8f).padding(2.dp), contentAlignment = Alignment.Center) {
                                if (dayNum in 1..month.lengthOfMonth()) {
                                    val date = month.atDay(dayNum)
                                    val log = logs[date.toString()]
                                    val isPicked = picked == date
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isPicked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                            .border(
                                                1.dp,
                                                if (date == LocalDate.now()) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                RoundedCornerShape(12.dp),
                                            )
                                            .clickable { picked = date },
                                    ) {
                                        Text("$dayNum", style = MaterialTheme.typography.labelSmall)
                                        Text(log?.mood?.emoji ?: "", fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 선택한 날의 기록
        picked?.let { date ->
            Spacer(Modifier.height(12.dp))
            val log = logs[date.toString()]
            OgeulCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        date.format(DateTimeFormatter.ofPattern(t("cal_day_pattern"), loc)),
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    if (log == null) {
                        Text(t("cal_empty_day"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text(
                            "${log.mood.emoji} ${moodLabel(log.mood)}" + if (log.sample) "  (${t("cal_sample")})" else "",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (log.note.isNotBlank()) Text("“${log.note}”")
                        if (log.quoteText.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(t("cal_quote"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(log.quoteText, fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // 월간 통계
        Spacer(Modifier.height(12.dp))
        val monthLogs = logs.filterKeys { it.startsWith(month.toString()) }.values
        OgeulCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("📊 " + t("cal_stats"), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (monthLogs.isEmpty()) {
                    Text(t("cal_stats_none"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val counts = Mood.entries.associateWith { m -> monthLogs.count { it.mood == m } }
                    val max = counts.values.max().coerceAtLeast(1)
                    val top = counts.maxBy { it.value }.key
                    Text(t("cal_top", "${top.emoji} ${moodLabel(top)}"))
                    Spacer(Modifier.height(8.dp))
                    Mood.entries.forEach { m ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                            FitText("${m.emoji} ${moodLabel(m)}", modifier = Modifier.weight(0.38f), style = MaterialTheme.typography.labelLarge)
                            LinearProgressIndicator(
                                progress = { counts[m]!! / max.toFloat() },
                                modifier = Modifier.weight(0.42f).height(10.dp).clip(RoundedCornerShape(5.dp)),
                            )
                            FitText(t("cal_days", counts[m]!!), modifier = Modifier.weight(0.2f), textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
    }
}

// ---------------- 마음 서랍 ----------------
@Composable
private fun DrawerSection() {
    val items = AppStore.saved
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(t("dr_count", items.size), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        if (items.isEmpty()) {
            Text(t("dr_empty"), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 24.dp))
        }
        items.forEach { s ->
            OgeulCard(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    overlineContent = {
                        Text(
                            when (s.kind) { "answer" -> "🔮 " + t("dr_answer"); "custom" -> "✍️ " + t("dr_custom"); else -> "☀ " + t("dr_quote") },
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                    headlineContent = { Text(s.text, fontFamily = FontFamily.Serif) },
                    supportingContent = { if (s.author.isNotBlank()) Text("— ${s.author}") },
                    trailingContent = {
                        TextButton(onClick = { AppStore.removeSaved(s.key) }) { Text(t("remove")) }
                    },
                )
            }
        }
    }
}

// ---------------- 나만의 문장 덱 ----------------
@Composable
private fun MyQuotesSection() {
    val context = LocalContext.current
    var text by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(t("my_header"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(t("my_sub"), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        OgeulCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = text, onValueChange = { text = it.take(120) },
                    label = { Text(t("my_text_hint")) }, minLines = 2, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = author, onValueChange = { author = it.take(30) },
                    label = { Text(t("my_author_hint")) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (text.isBlank()) return@Button
                        AppStore.addCustomQuote(text, author)
                        text = ""; author = ""
                        toast(context, t("my_added"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(t("my_add")) }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (AppStore.customQuotes.isEmpty()) {
            Text(t("my_empty"), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AppStore.customQuotes.forEach { q ->
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(q.text, fontFamily = FontFamily.Serif) },
                supportingContent = { Text("— " + q.author.ifBlank { t("my_me") }) },
                trailingContent = {
                    IconButton(onClick = { AppStore.deleteCustomQuote(q.id) }) { Icon(Icons.Filled.Delete, t("delete")) }
                },
            )
            HorizontalDivider()
        }
    }
}

// ---------------- 위젯 미리보기 ----------------
/** 위젯 색 테마: 배경 그라데이션, 글자색 */
val WidgetThemes = listOf(
    Triple(listOf(Color(0xFFFBF9F5), Color(0xFFF5F2EC)), Color(0xFF232623), "Ivory"),
    Triple(listOf(Color(0xFF5E7D66), Color(0xFF6E8CA0)), Color.White, "Sage"),
    Triple(listOf(Color(0xFF2E2A3D), Color(0xFF4B3F6B)), Color(0xFFFFF3E0), "Night"),
    Triple(listOf(Color(0xFFDDEFE3), Color(0xFFBFE0CB)), Color(0xFF29473A), "Mint"),
    Triple(listOf(Color(0xFFFFE1EC), Color(0xFFFFC4D6)), Color(0xFF5A2D3C), "Peach"),
)

@Composable
private fun WidgetSection() {
    val locale = AppStore.locale
    val quote = Content.todayQuote(locale, LocalDate.now().toEpochDay())
    val theme = WidgetThemes[AppStore.widgetTheme.coerceIn(0, WidgetThemes.lastIndex)]
    val font = if (AppStore.widgetSerif) FontFamily.Serif else FontFamily.SansSerif

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(t("wg_header"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(t("wg_sub"), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        // 휴대폰 배경화면 모형
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f)
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF8EC5FC), Color(0xFFE0C3FC), Color(0xFFFFD6A5))))
                .padding(20.dp),
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    LocalTime.now().format(DateTimeFormatter.ofPattern("H:mm")),
                    color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Light,
                )
                Text(
                    LocalDate.now().format(DateTimeFormatter.ofPattern(t("cal_day_pattern"), Locale.forLanguageTag(locale))),
                    color = Color.White,
                )
                Spacer(Modifier.height(24.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(theme.first))
                        .padding(18.dp),
                ) {
                    Text("☀ " + t("today_label"), color = theme.second.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(quote.text, color = theme.second, fontFamily = font, fontSize = 17.sp, lineHeight = 25.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("— ${quote.author}", color = theme.second.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(16.dp))
                // 앱 아이콘 자리
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(4) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.55f)))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(t("wg_theme"), fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            WidgetThemes.forEachIndexed { i, th ->
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(th.first))
                        .border(
                            if (AppStore.widgetTheme == i) 3.dp else 1.dp,
                            if (AppStore.widgetTheme == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            CircleShape,
                        )
                        .clickable { AppStore.setWidget(i, AppStore.widgetSerif) },
                )
            }
        }
        Text(t("wg_font"), fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            FilterChip(selected = AppStore.widgetSerif, onClick = { AppStore.setWidget(AppStore.widgetTheme, true) }, label = { Text(t("wg_serif")) })
            FilterChip(selected = !AppStore.widgetSerif, onClick = { AppStore.setWidget(AppStore.widgetTheme, false) }, label = { Text(t("wg_sans")) })
        }
        Text("ℹ️ " + t("wg_note"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------------- 설정 ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSection(prefs: Prefs, onReminderChanged: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var enabled by remember { mutableStateOf(prefs.reminderEnabled) }
    var hour by remember { mutableIntStateOf(prefs.reminderHour) }
    var minute by remember { mutableIntStateOf(prefs.reminderMinute) }
    var showPicker by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        OgeulCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(t("st_language"), fontWeight = FontWeight.Bold)
                I18n.LANGUAGES.forEach { (code, name) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { AppStore.changeLocale(code) },
                    ) {
                        RadioButton(selected = AppStore.locale == code, onClick = { AppStore.changeLocale(code) })
                        Text(name)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OgeulCard(Modifier.fillMaxWidth()) {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(t("st_daily")) },
                supportingContent = { Text(t("st_daily_sub")) },
                trailingContent = {
                    Switch(checked = enabled, onCheckedChange = {
                        enabled = it; prefs.reminderEnabled = it; onReminderChanged()
                    })
                },
            )
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(t("st_time")) },
                supportingContent = { Text(clockText(hour, minute)) },
                trailingContent = { TextButton(onClick = { showPicker = true }, enabled = enabled) { Text(t("change")) } },
            )
        }
        Spacer(Modifier.height(12.dp))
        OgeulCard(Modifier.fillMaxWidth()) {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(t("st_quotes", Content.quotesFor(AppStore.locale).size)) },
                supportingContent = { Text(syncMessage ?: t("st_quotes_sub")) },
                trailingContent = {
                    TextButton(enabled = !syncing, onClick = {
                        syncing = true
                        scope.launch {
                            val before = Quotes.all.size
                            Quotes.refresh(context)
                            val added = Quotes.all.size - before
                            syncMessage = if (added > 0) t("st_sync_new", added) else t("st_sync_same")
                            syncing = false
                        }
                    }) { Text(if (syncing) t("st_syncing") else t("st_sync")) }
                },
            )
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = { AppStore.clearSamples(); toast(context, t("st_samples_done")) }) { Text(t("st_samples")) }
        Spacer(Modifier.height(16.dp))
        Text(
            t("st_about", BuildConfig.VERSION_NAME) + "\n" + t("slogan"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    if (showPicker) {
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(t("st_time")) },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    hour = state.hour; minute = state.minute
                    prefs.reminderHour = hour; prefs.reminderMinute = minute
                    onReminderChanged(); showPicker = false
                }) { Text(t("save")) }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text(t("cancel")) } },
        )
    }
}
