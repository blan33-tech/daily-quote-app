package com.dongheon.dailyquote.answers

import android.app.Activity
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dongheon.dailyquote.BuildConfig
import com.dongheon.dailyquote.i18n.t
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.delay

/** 광고 설정. 실제 ID는 gradle.properties의 ogeul.admob.* 값으로 바꿉니다. */
object AdConfig {
    /** true면 AdMob 대신 3초짜리 테스트 광고 화면을 씁니다. */
    const val USE_MOCK_AD = false
    val REWARDED_AD_UNIT_ID: String = BuildConfig.ADMOB_REWARDED_ID
}

/**
 * 보상형 광고 호출을 한곳에 모은 인터페이스.
 * 화면은 이 인터페이스만 알고, 어떤 광고(AdMob, 테스트용 Mock)인지는 모릅니다.
 */
interface RewardedAdLauncher {
    /** 미리 광고를 불러 둡니다. (선택) */
    fun preload() {}

    /**
     * 해답을 열기 전에 보상형 광고를 보여 줍니다.
     * @param onRewarded 광고를 끝까지 봤을 때 (해답 공개)
     * @param onDismissed 광고를 중간에 닫았거나(failedToLoad=false) 불러오지 못했을 때(true). 해답 미공개.
     */
    fun showRewardedAdForAnswer(onRewarded: () -> Unit, onDismissed: (failedToLoad: Boolean) -> Unit)
}

/** Google AdMob 보상형 광고 */
class AdMobRewardedAdLauncher(private val activity: Activity) : RewardedAdLauncher {
    private var ad: RewardedAd? = null
    private var loading = false
    private var onLoaded: (() -> Unit)? = null
    private var onLoadFailed: (() -> Unit)? = null

    override fun preload() {
        if (ad != null || loading) return
        loading = true
        RewardedAd.load(
            activity,
            AdConfig.REWARDED_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(loaded: RewardedAd) {
                    ad = loaded
                    loading = false
                    onLoaded?.invoke()
                    onLoaded = null; onLoadFailed = null
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                    loading = false
                    onLoadFailed?.invoke()
                    onLoaded = null; onLoadFailed = null
                }
            },
        )
    }

    override fun showRewardedAdForAnswer(onRewarded: () -> Unit, onDismissed: (Boolean) -> Unit) {
        val current = ad
        if (current == null) {
            // 아직 광고가 없으면 불러온 뒤 바로 보여 줍니다.
            onLoaded = { showRewardedAdForAnswer(onRewarded, onDismissed) }
            onLoadFailed = { onDismissed(true) }
            preload()
            return
        }
        ad = null
        var earned = false
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                if (earned) onRewarded() else onDismissed(false)
                preload() // 다음 번을 위해 미리 불러 두기
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                onDismissed(true)
                preload()
            }
        }
        current.show(activity) { earned = true }
    }
}

/** 테스트용 가짜 광고. 3초 카운트다운이 끝나야 '시청 완료'를 누를 수 있습니다. */
class MockRewardedAdLauncher : RewardedAdLauncher {
    private var request by mutableStateOf<Pair<() -> Unit, (Boolean) -> Unit>?>(null)

    override fun showRewardedAdForAnswer(onRewarded: () -> Unit, onDismissed: (Boolean) -> Unit) {
        request = onRewarded to onDismissed
    }

    @Composable
    fun Host() {
        val req = request ?: return
        MockRewardedAdDialog(
            onCompleted = { request = null; req.first() },
            onClosedEarly = { request = null; req.second(false) },
        )
    }
}

private const val MOCK_AD_SECONDS = 3

@Composable
private fun MockRewardedAdDialog(onCompleted: () -> Unit, onClosedEarly: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }
    val finished = progress >= 1f

    LaunchedEffect(Unit) {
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        t("mock_ad_title"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { if (finished) onCompleted() else onClosedEarly() }) {
                        Icon(Icons.Filled.Close, contentDescription = t("close"))
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF3F5A47), Color(0xFF5E7D8F))),
                            RoundedCornerShape(16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (finished) t("mock_ad_end")
                        else "AD · ${(MOCK_AD_SECONDS - (progress * MOCK_AD_SECONDS).toInt()).coerceAtLeast(1)}",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Text(t("ad_picking"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onCompleted, enabled = finished) {
                        Text(if (finished) t("mock_ad_done") else t("mock_ad_watching"))
                    }
                }
            }
        }
    }
}
