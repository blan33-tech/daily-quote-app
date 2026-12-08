package com.dongheon.dailyquote.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.dongheon.dailyquote.ShareImage
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Mood
import com.dongheon.dailyquote.i18n.t
import java.time.LocalDate

tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("Activity not found")
}

fun toast(context: Context, text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

/** 편지지 느낌의 흰 카드: 둥근 모서리 + 부드러운 그림자 + 옅은 테두리 */
@Composable
fun OgeulCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content,
    )
}

/** 코랄 그라데이션 알약 배지 */
@Composable
fun SunsetBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(SunsetBrush)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(text, color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = modifier)
}

fun moodLabel(m: Mood): String = t("mood_" + m.key)

/** 10초 기분 체크: 이모지 5개 + 50자 메모 → 오늘 날짜로 저장 */
@Composable
fun MoodCheck(quoteText: String, onSaved: () -> Unit = {}) {
    val context = LocalContext.current
    val todayKey = LocalDate.now().toString()
    val existing = AppStore.moodLogs[todayKey]
    var mood by remember(existing) { mutableStateOf(existing?.takeIf { !it.sample }?.mood) }
    var note by remember(existing) { mutableStateOf(existing?.takeIf { !it.sample }?.note ?: "") }

    Column {
        Text(t("mood_question"), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Mood.entries.forEach { m ->
                val selected = mood == m
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                            RoundedCornerShape(16.dp),
                        )
                        .clickable { mood = m }
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Text(m.emoji, fontSize = 28.sp)
                    Text(moodLabel(m), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(50) },
            placeholder = { Text(t("mood_note_hint")) },
            singleLine = true,
            supportingText = { Text("${note.length}/50") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                val m = mood
                if (m == null) {
                    toast(context, t("mood_pick_first"))
                } else {
                    AppStore.saveMood(LocalDate.now(), m, note, quoteText)
                    toast(context, t("mood_saved"))
                    onSaved()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (existing != null && !existing.sample) t("mood_update") else t("mood_save")) }
    }
}

/** SNS 공유 카드 미리보기: 실제로 공유될 이미지를 먼저 보여 줍니다. */
@Composable
fun ShareCardDialog(title: String, body: String, footer: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val bmp = remember(title, body, footer) { ShareImage.render(title, body, footer) }
    Dialog(onDismissRequest = onDismiss) {
        OgeulCard {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(t("share_preview_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            if (ShareImage.saveToGallery(context, bmp)) toast(context, t("gallery_saved"))
                            else { toast(context, t("gallery_failed")); ShareImage.share(context, bmp, "\"$body\"\n— $footer") }
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text(t("save_image")) }
                    Button(
                        onClick = { ShareImage.share(context, bmp, "\"$body\"\n— $footer") },
                        modifier = Modifier.weight(1f),
                    ) { Text(t("share_now")) }
                }
                TextButton(onClick = onDismiss) { Text(t("close")) }
            }
        }
    }
}

fun clockText(hour: Int, minute: Int): String {
    val h = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "%s %d:%02d".format(if (hour < 12) t("am") else t("pm"), h, minute)
}
