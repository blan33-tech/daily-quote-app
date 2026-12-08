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
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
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

/** 편지지 느낌의 아이보리 카드: 둥근 모서리 + 아주 옅은 그림자 + 옅은 테두리 */
@Composable
fun OgeulCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content,
    )
}

/** 세이지 → 안개빛 블루의 은은한 알약 배지 (글자가 길면 줄바꿈) */
@Composable
fun CalmBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(CalmBrush)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * 한 줄에 다 들어가지 않으면 글자 크기를 조금씩 줄여 맞추는 텍스트.
 * 버튼 라벨·이모지 이름처럼 좁은 칸에 들어가는 짧은 글에만 씁니다.
 */
@Composable
fun FitText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    minScale: Float = 0.6f,
) {
    val base = if (style.fontSize.isSpecified) style.fontSize else 14.sp
    var scale by remember(text, base) { mutableFloatStateOf(1f) }
    var ready by remember(text, base) { mutableStateOf(false) }
    Text(
        text,
        modifier = modifier.drawWithContent { if (ready) drawContent() },
        style = style.copy(fontSize = base * scale, lineHeight = TextUnit.Unspecified),
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        onTextLayout = { r ->
            if (r.hasVisualOverflow && scale > minScale) scale = (scale - 0.08f).coerceAtLeast(minScale)
            else ready = true
        },
    )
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
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            Mood.entries.forEach { m ->
                val selected = mood == m
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            RoundedCornerShape(16.dp),
                        )
                        .clickable { mood = m }
                        .padding(horizontal = 2.dp, vertical = 8.dp),
                ) {
                    // 이모지는 그림이므로 시스템 글자 크기와 상관없이 같은 크기로 둡니다.
                    Text(m.emoji, fontSize = with(LocalDensity.current) { 28.dp.toSp() })
                    Spacer(Modifier.height(2.dp))
                    FitText(moodLabel(m), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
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
                Text(t("share_preview_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
                    ) { FitText(t("save_image")) }
                    Button(
                        onClick = { ShareImage.share(context, bmp, "\"$body\"\n— $footer") },
                        modifier = Modifier.weight(1f),
                    ) { FitText(t("share_now")) }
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
