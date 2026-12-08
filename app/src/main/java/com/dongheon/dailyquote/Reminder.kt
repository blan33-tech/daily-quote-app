package com.dongheon.dailyquote

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object Reminder {
    const val CHANNEL_ID = "daily_quote"
    private const val NOTIFICATION_ID = 1001
    private const val REQUEST_CODE = 2001

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.channel_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** 설정에 맞춰 다음 알림을 예약하거나 취소합니다. */
    fun schedule(context: Context) {
        val prefs = Prefs(context)
        val alarm = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context)
        alarm.cancel(pi)
        if (!prefs.reminderEnabled) return

        val now = LocalDateTime.now()
        var next = LocalDateTime.of(LocalDate.now(), LocalTime.of(prefs.reminderHour, prefs.reminderMinute))
        if (!next.isAfter(now)) next = next.plusDays(1)
        val triggerAt = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        // 정확한 알람 권한 없이도 동작하도록, 정한 시각부터 10분 안에 울리게 합니다.
        alarm.setWindow(AlarmManager.RTC_WAKEUP, triggerAt, 10 * 60 * 1000L, pi)
    }

    private fun pendingIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, DailyReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    fun showTodayNotification(context: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        createChannel(context)
        Quotes.ensureLoaded(context)
        com.dongheon.dailyquote.data.AppStore.init(context)
        val quote = com.dongheon.dailyquote.data.Content.todayQuote(
            com.dongheon.dailyquote.data.AppStore.locale, LocalDate.now().toEpochDay(),
        )
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_quote)
            .setContentTitle(com.dongheon.dailyquote.i18n.t("notif_daily_title"))
            .setContentText(quote.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${quote.text}\n— ${quote.author}"))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminder.showTodayNotification(context)
        Reminder.schedule(context) // 내일 알림 예약
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminder.schedule(context)
        com.dongheon.dailyquote.alarm.WakeAlarms.rescheduleAll(context)
    }
}
