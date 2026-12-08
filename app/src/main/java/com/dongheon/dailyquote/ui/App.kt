package com.dongheon.dailyquote.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dongheon.dailyquote.Prefs
import com.dongheon.dailyquote.Quote
import com.dongheon.dailyquote.Quotes
import com.dongheon.dailyquote.answers.Answer
import com.dongheon.dailyquote.answers.AnswerPolicy
import com.dongheon.dailyquote.answers.Answers
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class Tab(val label: String) { Today("오늘"), AnswerBook("해답서"), Alarm("알람"), Favorites("보관함"), Settings("설정") }

@Composable
fun DailyQuoteApp(
    prefs: Prefs,
    onShare: (Quote) -> Unit,
    onReminderChanged: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var favorites by remember { mutableStateOf(prefs.favoriteIds) }
    val toggleFavorite: (Quote) -> Unit = { q ->
        favorites = if (q.id in favorites) favorites - q.id else favorites + q.id
        prefs.favoriteIds = favorites
    }
    val context = LocalContext.current
    var savedAnswers by remember { mutableStateOf(AnswerPolicy.savedAnswerIds(context)) }
    val toggleSaved: (Answer) -> Unit = { a ->
        savedAnswers = if (a.id in savedAnswers) savedAnswers - a.id else savedAnswers + a.id
        AnswerPolicy.setSaved(context, savedAnswers)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = {
                            Icon(
                                when (t) {
                                    Tab.Today -> Icons.Filled.FormatQuote
                                    Tab.AnswerBook -> Icons.Filled.AutoStories
                                    Tab.Alarm -> Icons.Filled.Alarm
                                    Tab.Favorites -> Icons.Filled.Favorite
                                    Tab.Settings -> Icons.Filled.Settings
                                },
                                contentDescription = null,
                            )
                        },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                Tab.Today -> TodayScreen(favorites, toggleFavorite, onShare)
                Tab.AnswerBook -> AnswerBookScreen(savedAnswers, toggleSaved)
                Tab.Alarm -> AlarmScreen()
                Tab.Favorites -> FavoritesScreen(favorites, toggleFavorite, onShare, savedAnswers, toggleSaved)
                Tab.Settings -> SettingsScreen(prefs, onReminderChanged)
            }
        }
    }
}

@Composable
private fun TodayScreen(
    favorites: Set<Int>,
    toggleFavorite: (Quote) -> Unit,
    onShare: (Quote) -> Unit,
) {
    val today = remember { LocalDate.now() }
    val todayQuote = remember(today, Quotes.all) { Quotes.forDay(today.toEpochDay()) }
    // null이면 오늘의 글을 보여 줍니다.
    var shownId by rememberSaveable { mutableStateOf<Int?>(null) }
    val quote = shownId?.let { Quotes.byId(it) } ?: todayQuote
    val dateText = remember(today) {
        today.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN))
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(dateText, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(
            if (quote.id == todayQuote.id) "오늘의 글" else "다른 글",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(28.dp))

        AnimatedContent(
            targetState = quote,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "quote",
        ) { q -> QuoteCard(q) }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { toggleFavorite(quote) }) {
                Icon(
                    if (quote.id in favorites) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "즐겨찾기",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = { onShare(quote) }) {
                Icon(Icons.Filled.Share, contentDescription = "공유")
            }
            FilledTonalButton(onClick = {
                var next = Quotes.all.random().id
                while (next == quote.id && Quotes.all.size > 1) next = Quotes.all.random().id
                shownId = next
            }) {
                Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("다른 글")
            }
        }
        if (quote.id != todayQuote.id) {
            TextButton(onClick = { shownId = null }) { Text("오늘의 글로 돌아가기") }
        }
    }
}

@Composable
private fun QuoteCard(quote: Quote) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Filled.FormatQuote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                quote.text,
                fontSize = 22.sp,
                lineHeight = 34.sp,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Text(
                "— ${quote.author}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FavoritesScreen(
    favorites: Set<Int>,
    toggleFavorite: (Quote) -> Unit,
    onShare: (Quote) -> Unit,
    savedAnswers: Set<Int>,
    toggleSaved: (Answer) -> Unit,
) {
    var showAnswers by rememberSaveable { mutableStateOf(false) }
    val list = Quotes.all.filter { it.id in favorites }
    val answers = Answers.all.filter { it.id in savedAnswers }
    Column(Modifier.fillMaxSize().padding(top = 32.dp)) {
        Text(
            "보관함",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !showAnswers, onClick = { showAnswers = false }, label = { Text("♥ 글 ${list.size}") })
            FilterChip(selected = showAnswers, onClick = { showAnswers = true }, label = { Text("💖 해답 ${answers.size}") })
        }
        Spacer(Modifier.height(8.dp))
        val empty = if (showAnswers) answers.isEmpty() else list.isEmpty()
        if (empty) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (showAnswers) "해답서에서 '마음에 새기기'를 누르면 여기에 모여요."
                    else "마음에 드는 글에 ♥를 눌러 모아 보세요.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (showAnswers) {
            LazyColumn {
                items(answers, key = { "a" + it.id }) { a ->
                    ListItem(
                        headlineContent = { Text(a.text, fontFamily = FontFamily.Serif) },
                        supportingContent = { Text("🔮 오글 처방전 · #${a.tone.label}") },
                        trailingContent = {
                            IconButton(onClick = { toggleSaved(a) }) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    contentDescription = "보관 해제",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                }
            }
        } else {
            LazyColumn {
                items(list, key = { it.id }) { q ->
                    ListItem(
                        headlineContent = { Text(q.text, fontFamily = FontFamily.Serif) },
                        supportingContent = { Text("— ${q.author}") },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { onShare(q) }) {
                                    Icon(Icons.Filled.Share, contentDescription = "공유")
                                }
                                IconButton(onClick = { toggleFavorite(q) }) {
                                    Icon(
                                        Icons.Filled.Favorite,
                                        contentDescription = "즐겨찾기 해제",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        },
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(prefs: Prefs, onReminderChanged: () -> Unit) {
    var enabled by remember { mutableStateOf(prefs.reminderEnabled) }
    var hour by remember { mutableIntStateOf(prefs.reminderHour) }
    var minute by remember { mutableIntStateOf(prefs.reminderMinute) }
    var showPicker by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(top = 32.dp)) {
        Text(
            "설정",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(16.dp))
        ListItem(
            headlineContent = { Text("매일 글 알림") },
            supportingContent = { Text("정한 시간에 오늘의 글을 알림으로 보내드려요") },
            trailingContent = {
                Switch(checked = enabled, onCheckedChange = {
                    enabled = it
                    prefs.reminderEnabled = it
                    onReminderChanged()
                })
            },
        )
        ListItem(
            modifier = Modifier.padding(0.dp),
            headlineContent = { Text("알림 시간") },
            supportingContent = { Text(formatTime(hour, minute)) },
            trailingContent = {
                TextButton(onClick = { showPicker = true }, enabled = enabled) { Text("변경") }
            },
        )
        HorizontalDivider(Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        ListItem(
            headlineContent = { Text("글 ${Quotes.all.size}개") },
            supportingContent = {
                Text(
                    syncMessage ?: (if (Quotes.updatedLabel.isNotEmpty()) "목록 업데이트: ${Quotes.updatedLabel} · " else "") +
                        "매일 자동으로 새 글을 받아와요"
                )
            },
            trailingContent = {
                TextButton(
                    enabled = !syncing,
                    onClick = {
                        syncing = true
                        scope.launch {
                            val before = Quotes.all.size
                            Quotes.refresh(context)
                            val added = Quotes.all.size - before
                            syncMessage = if (added > 0) "새 글 ${added}개를 받았어요" else "이미 최신 목록이에요"
                            syncing = false
                        }
                    },
                ) { Text(if (syncing) "받는 중…" else "지금 받기") }
            },
        )
    }

    if (showPicker) {
        val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("알림 시간") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    hour = state.hour
                    minute = state.minute
                    prefs.reminderHour = hour
                    prefs.reminderMinute = minute
                    onReminderChanged()
                    showPicker = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("취소") } },
        )
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    val ampm = if (hour < 12) "오전" else "오후"
    val h = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "%s %d:%02d".format(ampm, h, minute)
}
