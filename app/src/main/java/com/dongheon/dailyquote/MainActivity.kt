package com.dongheon.dailyquote

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.dongheon.dailyquote.alarm.WakeAlarms
import com.dongheon.dailyquote.answers.AdConfig
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.ui.DailyQuoteApp
import com.dongheon.dailyquote.ui.DailyQuoteTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_MOOD = "open_mood"
    }

    private var showMorningMood by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Quotes.ensureLoaded(this)
        AppStore.init(this)
        AppStore.recordVisit()
        Quotes.scheduleDailySync(this)
        lifecycleScope.launch { Quotes.refresh(this@MainActivity) }
        Reminder.createChannel(this)
        Reminder.schedule(this)
        WakeAlarms.createChannel(this)
        WakeAlarms.rescheduleAll(this)
        if (!AdConfig.USE_MOCK_AD) {
            Thread { MobileAds.initialize(this) {} }.start()
        }
        showMorningMood = intent.getBooleanExtra(EXTRA_OPEN_MOOD, false)

        setContent {
            DailyQuoteTheme {
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { }
                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 33) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                DailyQuoteApp(
                    prefs = Prefs(this),
                    showMorningMood = showMorningMood,
                    onMorningMoodClosed = { showMorningMood = false },
                    onReminderChanged = { Reminder.schedule(this) },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_MOOD, false)) showMorningMood = true
    }

    override fun onResume() {
        super.onResume()
        AppStore.recordVisit()
    }
}
