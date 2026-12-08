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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.dongheon.dailyquote.alarm.WakeAlarms
import com.dongheon.dailyquote.answers.AdConfig
import com.google.android.gms.ads.MobileAds
import com.dongheon.dailyquote.ui.DailyQuoteApp
import com.dongheon.dailyquote.ui.DailyQuoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Quotes.ensureLoaded(this)
        Quotes.scheduleDailySync(this)
        lifecycleScope.launch { Quotes.refresh(this@MainActivity) }
        Reminder.createChannel(this)
        WakeAlarms.createChannel(this)
        WakeAlarms.rescheduleAll(this)
        if (!AdConfig.USE_MOCK_AD) {
            Thread { MobileAds.initialize(this) {} }.start()
        }
        Reminder.schedule(this)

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
                    onShare = ::shareQuote,
                    onReminderChanged = { Reminder.schedule(this) },
                )
            }
        }
    }

    private fun shareQuote(quote: Quote) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "\"${quote.text}\"\n— ${quote.author}")
        }
        startActivity(Intent.createChooser(send, "글 공유하기"))
    }
}
