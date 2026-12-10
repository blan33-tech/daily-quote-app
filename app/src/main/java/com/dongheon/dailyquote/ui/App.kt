package com.dongheon.dailyquote.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.dongheon.dailyquote.Prefs
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Content
import com.dongheon.dailyquote.i18n.t
import java.time.LocalDate

/** 하단 3탭: ☀ 오늘의 오글 / 🔮 해답서 / 📚 내 서재 */
private val tabs = listOf("☀" to "tab_today", "🔮" to "tab_answers", "📚" to "tab_library")

@Composable
fun DailyQuoteApp(
    prefs: Prefs,
    showMorningMood: Boolean,
    onMorningMoodClosed: () -> Unit,
    onReminderChanged: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
                tabs.forEachIndexed { i, (emoji, key) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Text(emoji, fontSize = with(LocalDensity.current) { 22.dp.toSp() }) },
                        label = { FitText(t(key), fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen()
                1 -> AnswerBookScreen()
                else -> LibraryScreen(prefs, onReminderChanged)
            }
        }
    }

    // 알람을 해제하고 들어오면 바로 10초 기분 체크
    if (showMorningMood) {
        val quote = Content.todayQuote(AppStore.locale, LocalDate.now().toEpochDay())
        Dialog(onDismissRequest = onMorningMoodClosed) {
            OgeulCard {
                Column(Modifier.padding(20.dp)) {
                    SectionTitle("☀️ " + t("morning_title"))
                    MoodCheck(quoteText = quote.text, onSaved = onMorningMoodClosed)
                    TextButton(onClick = onMorningMoodClosed) { Text(t("later")) }
                }
            }
        }
    }
}
