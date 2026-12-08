package com.dongheon.dailyquote.answers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

/**
 * 보상형 광고 호출을 한곳에 모은 인터페이스.
 * 실제 광고(예: Google AdMob Rewarded Ad)를 붙일 때는 이 인터페이스를 구현한 클래스를 만들어
 * [rememberRewardedAdLauncher]에서 Mock 대신 돌려주면 됩니다.
 */
interface RewardedAdLauncher {
    /**
     * 해답을 열기 전에 보상형 광고를 보여 줍니다.
     * @param onRewarded 광고를 끝까지 봤을 때 (해답 공개)
     * @param onDismissed 광고를 중간에 닫았거나 불러오지 못했을 때 (해답 미공개)
     */
    fun showRewardedAdForAnswer(onRewarded: () -> Unit, onDismissed: () -> Unit)
}

/** 테스트용 가짜 광고. 3초 카운트다운이 끝나야 '시청 완료'를 누를 수 있습니다. */
class MockRewardedAdLauncher : RewardedAdLauncher {
    internal var request by mutableStateOf<Pair<() -> Unit, () -> Unit>?>(null)

    override fun showRewardedAdForAnswer(onRewarded: () -> Unit, onDismissed: () -> Unit) {
        request = onRewarded to onDismissed
    }

    @Composable
    fun Host() {
        val req = request ?: return
        MockRewardedAdDialog(
            onCompleted = { request = null; req.first() },
            onClosedEarly = { request = null; req.second() },
        )
    }
}

@Composable
fun rememberRewardedAdLauncher(): MockRewardedAdLauncher = remember { MockRewardedAdLauncher() }

private const val MOCK_AD_SECONDS = 3

@Composable
private fun MockRewardedAdDialog(onCompleted: () -> Unit, onClosedEarly: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    val finished = progress >= 1f

    LaunchedEffect(started) {
        if (!started) return@LaunchedEffect
        val steps = MOCK_AD_SECONDS * 20
        for (i in 1..steps) {
            delay(50)
            progress = i / steps.toFloat()
        }
    }

    Dialog(
        onDismissRequest = { if (finished) onCompleted() else onClosedEarly() },
        properties = DialogProperties(dismissOnClickOutside = false),
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (started) "🎬 광고 시청 중" else "🎬 보상형 광고",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { if (finished) onCompleted() else onClosedEarly() }) {
                        Icon(Icons.Filled.Close, contentDescription = "닫기")
                    }
                }
                if (!started) {
                    Text(
                        "오늘의 무료 해답(${AnswerPolicy.FREE_DAILY_ANSWERS}회)을 이미 사용했어요! " +
                            "짧은 광고를 보고 다음 오글 해답을 받아보세요.",
                        textAlign = TextAlign.Start,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("광고 보고 해답 받기")
                    }
                } else {
                    // 가짜 광고 화면
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF3E2C23), Color(0xFF8C5A3C))),
                                RoundedCornerShape(16.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (finished) "광고 끝!" else "AD · ${(MOCK_AD_SECONDS - (progress * MOCK_AD_SECONDS).toInt()).coerceAtLeast(1)}",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "오글 해답서가 당신을 위한 문장을 고르는 중...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onCompleted, enabled = finished) {
                            Text(if (finished) "시청 완료 · 해답 열기" else "시청 중…")
                        }
                    }
                }
            }
        }
    }
}
