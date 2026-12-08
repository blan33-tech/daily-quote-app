package com.dongheon.dailyquote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Confession
import com.dongheon.dailyquote.data.Content
import com.dongheon.dailyquote.i18n.t

private const val MAX_LEN = 150

@Composable
fun ConfessionScreen() {
    val context = LocalContext.current
    val locale = AppStore.locale
    var text by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable(locale) { mutableStateOf(Content.randomNickname(locale)) }
    val all = AppStore.confessions
    val visible = all.filter { !it.hidden }
    val hiddenCount = all.size - visible.size

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionTitle(t("cf_title"), Modifier.padding(horizontal = 4.dp))
            Spacer(Modifier.height(4.dp))
            Text(t("cf_sub"), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
        }
        item {
            OgeulCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(MAX_LEN) },
                        placeholder = { Text(t("cf_hint")) },
                        minLines = 3,
                        supportingText = { Text("${text.length}/$MAX_LEN") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            t("cf_as", nickname),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { nickname = Content.randomNickname(locale) }) { Text(t("cf_reroll")) }
                    }
                    Button(
                        onClick = {
                            when {
                                text.isBlank() -> toast(context, t("cf_empty"))
                                Content.hasBannedWord(text) -> toast(context, t("cf_banned"))
                                else -> {
                                    AppStore.addConfession(nickname, text)
                                    text = ""
                                    nickname = Content.randomNickname(locale)
                                    android.widget.Toast.makeText(context, t("cf_posted"), android.widget.Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("💌 " + t("cf_post")) }
                }
            }
        }
        item {
            Text(
                "ℹ️ " + t("cf_local_note"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        items(visible, key = { it.id }) { c -> ConfessionCard(c, locale) }
        if (hiddenCount > 0) {
            item {
                TextButton(onClick = { AppStore.unhideAll() }) { Text(t("cf_unhide", hiddenCount)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfessionCard(c: Confession, locale: String) {
    val context = LocalContext.current
    val (text, nick) = if (c.sampleIndex != null) Content.sampleConfession(locale, c.sampleIndex)
    else c.text to c.nickname
    var menu by remember { mutableStateOf(false) }

    OgeulCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💌 $nick", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (c.mine) {
                    AssistChip(onClick = {}, label = { Text(t("cf_mine")) })
                    Spacer(Modifier.padding(4.dp))
                }
                Text(ago(c.createdAt), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = null) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        if (c.mine) {
                            DropdownMenuItem(text = { Text(t("delete")) }, onClick = { menu = false; AppStore.deleteConfession(c.id) })
                        }
                        DropdownMenuItem(text = { Text(t("cf_hide")) }, onClick = {
                            menu = false; AppStore.hideConfession(c.id, report = false); toast(context, t("cf_hidden_toast"))
                        })
                        if (!c.mine) {
                            DropdownMenuItem(text = { Text(t("cf_report")) }, onClick = {
                                menu = false; AppStore.hideConfession(c.id, report = true); toast(context, t("cf_reported_toast"))
                            })
                        }
                    }
                }
            }
            Text(text, fontFamily = FontFamily.Serif, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(end = 12.dp))
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..2).forEach { i ->
                    FilterChip(
                        selected = i in c.myReactions,
                        onClick = { AppStore.toggleReaction(c.id, i) },
                        label = { Text(t("react_$i") + "  " + c.reactions[i]) },
                    )
                }
            }
        }
    }
}

private fun ago(at: Long): String {
    val min = (System.currentTimeMillis() - at) / 60_000
    return when {
        min < 1 -> t("cf_just_now")
        min < 60 -> t("cf_min_ago", min.toInt())
        min < 60 * 24 -> t("cf_hour_ago", (min / 60).toInt())
        else -> t("cf_day_ago", (min / 60 / 24).toInt())
    }
}
