package com.dongheon.dailyquote.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dongheon.dailyquote.ShareImage
import com.dongheon.dailyquote.answers.Answer
import com.dongheon.dailyquote.answers.AnswerPolicy
import com.dongheon.dailyquote.answers.Answers
import com.dongheon.dailyquote.answers.AdConfig
import com.dongheon.dailyquote.answers.AdMobRewardedAdLauncher
import com.dongheon.dailyquote.answers.MockRewardedAdLauncher
import com.dongheon.dailyquote.answers.RewardedAdLauncher
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import kotlinx.coroutines.delay
import kotlin.math.sin

private val CoverDark = Color(0xFF6B3F27)
private val CoverLight = Color(0xFF9A5F3A)
private val Gold = Color(0xFFE9C27A)

@Composable
fun AnswerBookScreen(
    savedAnswers: Set<Int>,
    toggleSaved: (Answer) -> Unit,
) {
    val context = LocalContext.current
    val mockAd = remember { MockRewardedAdLauncher() }
    val adLauncher: RewardedAdLauncher = remember {
        if (AdConfig.USE_MOCK_AD) mockAd else AdMobRewardedAdLauncher(context.findActivity())
    }
    var showAdIntro by remember { mutableStateOf(false) }
    var adLoading by remember { mutableStateOf(false) }
    // null이면 고민 집중 화면, 값이 있으면 해답 카드
    var answerId by rememberSaveable { mutableStateOf<Int?>(null) }
    var usedToday by remember { mutableIntStateOf(AnswerPolicy.dailyAnswerCount(context)) }
    var info by remember { mutableStateOf<String?>(null) }

    fun reveal() {
        answerId = Answers.random(exceptId = answerId).id
        AnswerPolicy.recordAnswer(context)
        usedToday = AnswerPolicy.dailyAnswerCount(context)
        info = null
    }

    fun requestAnswer() {
        usedToday = AnswerPolicy.dailyAnswerCount(context) // 자정이 지났으면 여기서 0으로 돌아옵니다
        if (AnswerPolicy.needsAd(context)) {
            showAdIntro = true
        } else {
            reveal()
        }
    }

    fun watchAd() {
        showAdIntro = false
        adLoading = true
        info = "광고를 불러오는 중…"
        adLauncher.showRewardedAdForAnswer(
            onRewarded = {
                adLoading = false
                reveal()
            },
            onDismissed = { failedToLoad ->
                adLoading = false
                if (failedToLoad) {
                    Toast.makeText(context, "광고를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.", Toast.LENGTH_SHORT).show()
                    info = "광고를 불러오지 못했어요. 인터넷 연결을 확인하고 다시 꾹 눌러 주세요."
                } else {
                    Toast.makeText(context, "광고를 끝까지 보셔야 오글 해답서가 열립니다!", Toast.LENGTH_SHORT).show()
                    info = "아쉽지만 해답 책장이 닫혔어요. 다시 도전해 볼까요?"
                }
            },
        )
    }

    // 무료 횟수를 다 쓴 상태면 광고를 미리 불러 둡니다.
    LaunchedEffect(usedToday) {
        if (AnswerPolicy.needsAd(context)) adLauncher.preload()
    }

    mockAd.Host()

    if (showAdIntro) {
        AlertDialog(
            onDismissRequest = { showAdIntro = false },
            title = { Text("🎬 보상형 광고") },
            text = {
                Text(
                    "오늘의 무료 해답(${AnswerPolicy.FREE_DAILY_ANSWERS}회)을 이미 사용했어요! " +
                        "짧은 광고를 보고 다음 오글 해답을 받아보세요."
                )
            },
            confirmButton = { Button(onClick = ::watchAd) { Text("광고 보고 해답 받기") } },
            dismissButton = { TextButton(onClick = { showAdIntro = false }) { Text("다음에") } },
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StatusBadge(usedToday)
        Spacer(Modifier.height(12.dp))
        Text("🔮 오글 해답서", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        AnimatedContent(
            targetState = answerId,
            transitionSpec = {
                (fadeIn(tween(400)) + scaleIn(tween(500), initialScale = 0.85f)) togetherWith fadeOut(tween(200))
            },
            label = "answerBook",
        ) { id ->
            val answer = id?.let { Answers.byId(it) }
            if (answer == null) {
                AskPhase(info = info, enabled = !adLoading, onAnswerRequested = ::requestAnswer)
            } else {
                ResultPhase(
                    answer = answer,
                    saved = answer.id in savedAnswers,
                    onRetry = { answerId = null },
                    onToggleSave = { toggleSaved(answer) },
                    onShare = {
                        val bmp = ShareImage.render("🔮 오글 처방전", answer.text, "오글 해답서")
                        if (ShareImage.saveToGallery(context, bmp)) {
                            Toast.makeText(context, "갤러리의 '오글' 앨범에 저장했어요", Toast.LENGTH_SHORT).show()
                        }
                        ShareImage.share(context, bmp, "🔮 오글 처방전\n\"${answer.text}\"")
                    },
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(usedToday: Int) {
    val remaining =
        if (AnswerPolicy.ALWAYS_REQUIRE_AD) 0 else (AnswerPolicy.FREE_DAILY_ANSWERS - usedToday).coerceAtLeast(0)
    val text = when {
        remaining > 0 -> "✨ 오늘 무료 해답 ${remaining}회 남음"
        AnswerPolicy.ALWAYS_REQUIRE_AD -> "🎬 광고 시청 후 열람"
        else -> "🎬 ${AnswerPolicy.FREE_DAILY_ANSWERS + 1}회차부터 광고 시청 후 열람"
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun AskPhase(info: String?, enabled: Boolean, onAnswerRequested: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var pressing by remember { mutableStateOf(false) }
    val charge = remember { Animatable(0f) }
    val onRelease by rememberUpdatedState { heldMillis: Long ->
        if (!enabled) {
            // 광고를 불러오는 중에는 무시합니다.
        } else if (heldMillis >= AnswerPolicy.MIN_PRESS_MILLIS) {
            onAnswerRequested()
        } else {
            Toast.makeText(context, "조금만 더 진심을 담아 꾹 눌러주세요!", Toast.LENGTH_SHORT).show()
        }
    }

    // 누르는 동안 게이지가 차오르고, 손을 떼면 0으로 돌아갑니다.
    LaunchedEffect(pressing) {
        if (pressing) {
            charge.animateTo(1f, tween(AnswerPolicy.MIN_PRESS_MILLIS.toInt(), easing = LinearEasing))
        } else {
            charge.animateTo(0f, tween(250))
        }
    }
    // 누르는 동안 짧은 진동, 충분히 누르면 한 번 더 묵직한 진동
    LaunchedEffect(pressing) {
        if (!pressing) return@LaunchedEffect
        val start = System.currentTimeMillis()
        var buzzedFull = false
        while (true) {
            if (!buzzedFull && System.currentTimeMillis() - start >= AnswerPolicy.MIN_PRESS_MILLIS) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                buzzedFull = true
            } else if (!buzzedFull) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            delay(120)
        }
    }

    val infinite = rememberInfiniteTransition(label = "book")
    val flip by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(260, easing = LinearEasing), RepeatMode.Restart),
        label = "flip",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(120, easing = LinearEasing), RepeatMode.Restart),
        label = "shake",
    )
    val glow by animateFloatAsState(if (pressing) 1f else 0.25f, tween(400), label = "glow")

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "눈을 감고 마음속 고민을 조용히 떠올려 보세요.\n준비가 되면 아래 책을 꾹 눌러주세요.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(300.dp)) {
            // 책 뒤로 모이는 빛
            Box(
                Modifier
                    .size(300.dp)
                    .scale(0.8f + 0.25f * glow + 0.1f * charge.value)
                    .alpha(glow)
                    .background(
                        Brush.radialGradient(listOf(Gold.copy(alpha = 0.85f), Color.Transparent)),
                        RoundedCornerShape(50),
                    )
            )
            Box(
                Modifier
                    .offset(x = if (pressing) (sin(pulse) * 2.5f).dp else 0.dp)
                    .scale(if (pressing) 1.03f else 1f)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            val start = System.currentTimeMillis()
                            pressing = true
                            val up = waitForUpOrCancellation()
                            pressing = false
                            if (up != null) onRelease(System.currentTimeMillis() - start)
                        }
                    },
            ) {
                Book(pressing = pressing, flip = flip)
            }
        }

        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { charge.value },
            modifier = Modifier.width(180.dp).alpha(if (pressing || charge.value > 0f) 1f else 0f),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                charge.value >= 1f -> "이제 손을 떼 보세요 ✨"
                pressing -> "책장이 넘어가는 중…"
                else -> info ?: " "
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Book(pressing: Boolean, flip: Float) {
    Box(Modifier.size(width = 190.dp, height = 250.dp)) {
        // 책 페이지 단면
        Box(
            Modifier
                .offset(x = 8.dp, y = 6.dp)
                .size(width = 184.dp, height = 244.dp)
                .background(Color(0xFFFFFBF0), RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
                .border(1.dp, Color(0xFFE5D6BF), RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
        )
        // 표지
        Box(
            Modifier
                .size(width = 184.dp, height = 244.dp)
                .background(
                    Brush.linearGradient(listOf(CoverLight, CoverDark)),
                    RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp, topStart = 4.dp, bottomStart = 4.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .padding(14.dp)
                    .fillMaxSize()
                    .border(1.5.dp, Gold.copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
            )
            // 책등
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .width(12.dp)
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.18f))
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔮", fontSize = 34.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "오글\n해답서",
                    color = Gold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        // 누르는 동안 빠르게 넘어가는 책장
        if (pressing) {
            for (i in 0 until 3) {
                val p = (flip + i / 3f) % 1f
                Box(
                    Modifier
                        .size(width = 184.dp, height = 244.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            rotationY = -180f * p
                            cameraDistance = 14f * density
                            alpha = if (p < 0.5f) 0.9f * (1f - p) else 0f
                        }
                        .background(
                            Color(0xFFFFF6E6),
                            RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp),
                        )
                        .border(1.dp, Color(0xFFE5D6BF), RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
                )
            }
        }
    }
}

@Composable
private fun ResultPhase(
    answer: Answer,
    saved: Boolean,
    onRetry: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
) {
    // 책이 펼쳐지듯 카드가 옆으로 열립니다.
    val open = remember(answer.id) { Animatable(90f) }
    LaunchedEffect(answer.id) { open.animateTo(0f, tween(650)) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    rotationY = open.value
                    cameraDistance = 14f * density
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
            Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "🔮 오글 처방전",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "#${answer.tone.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    answer.text,
                    fontSize = 23.sp,
                    lineHeight = 35.sp,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
                Text("📸 처방전 이미지로 저장/공유")
            }
            FilledTonalButton(onClick = onToggleSave, modifier = Modifier.fillMaxWidth()) {
                Text(if (saved) "💖 마음에 새겼어요 (누르면 해제)" else "💖 이 해답 마음에 새기기")
            }
            OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                Text("🔄 다른 고민 다시 묻기")
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("Activity를 찾을 수 없어요")
}
