package com.dongheon.dailyquote.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dongheon.dailyquote.Quotes
import com.dongheon.dailyquote.alarm.AlarmRingActivity
import com.dongheon.dailyquote.alarm.WakeAlarms
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Content
import com.dongheon.dailyquote.i18n.t
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 홈 카드에 보여 줄 글 한 장 (오늘의 글 또는 나만의 문장) */
private data class HomeCard(val key: String, val kind: String, val text: String, val author: String, val mine: Boolean)

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val locale = AppStore.locale
    val today = remember { LocalDate.now() }
    // Quotes.all을 읽어서, 새 글 목록을 받으면 오늘의 글도 다시 계산되게 합니다.
    val quotesVersion = Quotes.all.size
    val todayQuote = remember(locale, quotesVersion) { Content.todayQuote(locale, today.toEpochDay()) }
    val cards = listOf(HomeCard("q:${todayQuote.id}", "quote", todayQuote.text, todayQuote.author, false)) +
        AppStore.customQuotes.map { HomeCard("c:${it.id}", "custom", it.text, it.author.ifBlank { t("my_me") }, true) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    if (index >= cards.size) index = 0
    val card = cards[index]
    var sharing by remember { mutableStateOf(false) }
    val dateText = today.format(DateTimeFormatter.ofPattern(t("cal_day_pattern"), Locale.forLanguageTag(locale)))

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
        // 헤더: 날짜 + 알람 미리보기(아이콘), 그 아래 연속 방문 배지
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                dateText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            FilledTonalIconButton(
                onClick = {
                    context.startActivity(
                        Intent(context, AlarmRingActivity::class.java)
                            .putExtra(WakeAlarms.EXTRA_PREVIEW, true)
                    )
                },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Icon(Icons.Outlined.Alarm, contentDescription = t("alarm_preview"))
            }
        }
        Spacer(Modifier.height(6.dp))
        CalmBadge(t("streak", AppStore.streak()))
        Spacer(Modifier.height(10.dp))
        Text(t("home_dj"), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        // 오늘의 오글 카드
        OgeulCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (card.mine) "✍️ " + t("my_quote_label") else "☀ " + t("today_label"),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Icon(
                    Icons.Filled.FormatQuote, contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(36.dp),
                )
                AnimatedContent(
                    targetState = card,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "homeCard",
                ) { c ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            c.text, fontSize = 21.sp, lineHeight = 36.sp,
                            fontFamily = FontFamily.Serif, textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "— ${c.author}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                if (cards.size > 1) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { index = (index - 1 + cards.size) % cards.size }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        }
                        cards.indices.take(8).forEach { i ->
                            Box(
                                Modifier
                                    .padding(3.dp)
                                    .size(if (i == index) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i == index) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                        IconButton(onClick = { index = (index + 1) % cards.size }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                // 저장·복사·공유: 같은 너비의 세 칸, 아이콘 위 짧은 라벨 (큰 글자에서도 세로로 깨지지 않음)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val saved = AppStore.isSaved(card.key)
                    CardAction(
                        icon = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        label = if (saved) t("act_saved") else t("act_save"),
                        modifier = Modifier.weight(1f),
                    ) {
                        AppStore.toggleSaved(card.key, card.kind, card.text, card.author)
                        toast(context, if (saved) t("unsaved_toast") else t("saved_toast"))
                    }
                    CardAction(Icons.Filled.ContentCopy, t("act_copy"), Modifier.weight(1f)) {
                        val cm = context.getSystemService(ClipboardManager::class.java)
                        cm.setPrimaryClip(ClipData.newPlainText("ogeul", "\"${card.text}\"\n— ${card.author}"))
                        toast(context, t("copied"))
                    }
                    CardAction(Icons.Filled.IosShare, t("act_share"), Modifier.weight(1f)) { sharing = true }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        // 10초 기분 체크
        OgeulCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("⏱ " + t("mood_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                MoodCheck(quoteText = todayQuote.text)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            t("slogan"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }

    if (sharing) {
        ShareCardDialog(
            title = if (card.mine) "✍️ " + t("my_quote_label") else t("share_title_today"),
            body = card.text,
            footer = card.author,
            onDismiss = { sharing = false },
        )
    }
}

/** 카드 아래 작은 동작 버튼: 아이콘 + 한 줄 라벨(넘치면 글자를 줄여 맞춤) */
@Composable
private fun CardAction(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        FitText(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
        )
    }
}
