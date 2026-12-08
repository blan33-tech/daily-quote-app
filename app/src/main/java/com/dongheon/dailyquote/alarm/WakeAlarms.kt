package com.dongheon.dailyquote.alarm

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.dongheon.dailyquote.MainActivity
import com.dongheon.dailyquote.Quotes
import com.dongheon.dailyquote.R
import com.dongheon.dailyquote.data.AppStore
import com.dongheon.dailyquote.data.Content
import com.dongheon.dailyquote.i18n.t
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * 기상 알람 한 개.
 * @param days 반복 요일 (1=월 … 7=일). 비어 있으면 한 번만 울립니다.
 */
data class WakeAlarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val days: Set<Int> = emptySet(),
    val enabled: Boolean = true,
    val label: String = "",
    /** "ring" = 알람음, "vibrate" = 진동만 */
    val soundType: String = "ring",
)

/** 알람 목록 저장·예약·울림을 담당합니다. */
object WakeAlarms {
    const val CHANNEL_ID = "wake_alarm_v1"
    const val CHANNEL_VIBE_ID = "wake_alarm_vibe_v1"
    const val EXTRA_PREVIEW = "preview"
    const val EXTRA_LABEL = "label"
    const val EXTRA_ALARM_ID = "alarm_id"
    const val EXTRA_SNOOZE = "snooze"
    const val SNOOZE_MINUTES = 5L
    private const val NOTIFICATION_BASE = 5000
    private const val SNOOZE_REQUEST_OFFSET = 100_000
    private const val PREFS = "wake_alarms"
    private const val KEY = "alarms"

    var list: List<WakeAlarm> by mutableStateOf(emptyList())
        private set
    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]")!!
        val arr = JSONArray(json)
        list = (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val d = o.getJSONArray("days")
            WakeAlarm(
                id = o.getInt("id"),
                hour = o.getInt("hour"),
                minute = o.getInt("minute"),
                days = (0 until d.length()).map { d.getInt(it) }.toSet(),
                enabled = o.getBoolean("enabled"),
                label = o.optString("label"),
                soundType = o.optString("soundType", "ring"),
            )
        }.sortedWith(compareBy({ it.hour }, { it.minute }))
        loaded = true
    }

    private fun save(context: Context, newList: List<WakeAlarm>) {
        list = newList.sortedWith(compareBy({ it.hour }, { it.minute }))
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject()
                    .put("id", a.id).put("hour", a.hour).put("minute", a.minute)
                    .put("days", JSONArray(a.days.sorted())).put("enabled", a.enabled)
                    .put("label", a.label).put("soundType", a.soundType)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }

    fun byId(context: Context, id: Int): WakeAlarm? {
        load(context); return list.firstOrNull { it.id == id }
    }

    fun add(context: Context, hour: Int, minute: Int, days: Set<Int>, label: String = "", soundType: String = "ring"): WakeAlarm {
        load(context)
        val a = WakeAlarm((list.maxOfOrNull { it.id } ?: 0) + 1, hour, minute, days, true, label, soundType)
        save(context, list + a)
        schedule(context, a)
        return a
    }

    fun update(context: Context, alarm: WakeAlarm) {
        load(context)
        save(context, list.map { if (it.id == alarm.id) alarm else it })
        if (alarm.enabled) schedule(context, alarm) else cancel(context, alarm.id)
    }

    fun delete(context: Context, id: Int) {
        load(context)
        cancel(context, id)
        save(context, list.filterNot { it.id == id })
    }

    fun rescheduleAll(context: Context) {
        load(context)
        list.forEach { if (it.enabled) schedule(context, it) else cancel(context, it.id) }
    }

    /** 다음에 울릴 시각 */
    fun nextTrigger(a: WakeAlarm, now: LocalDateTime = LocalDateTime.now()): LocalDateTime {
        val t = LocalTime.of(a.hour, a.minute)
        for (d in 0..7L) {
            val date = now.toLocalDate().plusDays(d)
            val dt = date.atTime(t)
            if (!dt.isAfter(now)) continue
            if (a.days.isEmpty() || date.dayOfWeek.value in a.days) return dt
        }
        return now.toLocalDate().plusDays(1).atTime(t)
    }

    private fun fireIntent(context: Context, id: Int, snooze: Boolean): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            if (snooze) id + SNOOZE_REQUEST_OFFSET else id,
            Intent(context, WakeAlarmReceiver::class.java)
                .putExtra(EXTRA_ALARM_ID, id)
                .putExtra(EXTRA_SNOOZE, snooze),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun setAt(context: Context, at: LocalDateTime, pi: PendingIntent) {
        val am = context.getSystemService(AlarmManager::class.java)
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (canExact) {
            val show = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            am.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show), pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    fun schedule(context: Context, a: WakeAlarm) {
        setAt(context, nextTrigger(a), fireIntent(context, a.id, snooze = false))
    }

    fun snooze(context: Context, id: Int) {
        setAt(context, LocalDateTime.now().plusMinutes(SNOOZE_MINUTES), fireIntent(context, id, snooze = true))
    }

    fun cancel(context: Context, id: Int) {
        val am = context.getSystemService(AlarmManager::class.java)
        am.cancel(fireIntent(context, id, snooze = false))
        am.cancel(fireIntent(context, id, snooze = true))
    }

    fun createChannel(context: Context) {
        AppStore.init(context)
        val vibe = NotificationChannel(CHANNEL_VIBE_ID, t("channel_alarm") + " (📳)", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 800, 600, 800, 600)
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(vibe)
        val channel = NotificationChannel(CHANNEL_ID, t("channel_alarm"), NotificationManager.IMPORTANCE_HIGH).apply {
            description = t("al_sub")
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 800, 600, 800, 600)
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun notificationId(alarmId: Int) = NOTIFICATION_BASE + alarmId

    /** 알람을 울립니다: 소리가 끝날 때까지 반복되는 알림 + 잠금화면 위 전체 화면. */
    fun ring(context: Context, alarmId: Int) {
        createChannel(context)
        Quotes.ensureLoaded(context)
        val quote = Content.todayQuote(AppStore.locale, LocalDate.now().toEpochDay())
        val alarm = byId(context, alarmId)

        val ringIntent = Intent(context, AlarmRingActivity::class.java)
            .putExtra(EXTRA_ALARM_ID, alarmId)
            .putExtra(EXTRA_LABEL, alarm?.label ?: "")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
        val fullScreen = PendingIntent.getActivity(
            context, alarmId, ringIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        fun action(kind: String, code: Int) = PendingIntent.getBroadcast(
            context, alarmId * 10 + code,
            Intent(context, WakeAlarmActionReceiver::class.java)
                .setAction(kind).putExtra(EXTRA_ALARM_ID, alarmId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val channelId = if (alarm?.soundType == "vibrate") CHANNEL_VIBE_ID else CHANNEL_ID
        val n = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_quote)
            .setContentTitle(alarm?.label?.takeIf { it.isNotBlank() }?.let { "⏰ $it" } ?: t("ring_title"))
            .setContentText(quote.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${quote.text}\n— ${quote.author}"))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setFullScreenIntent(fullScreen, true)
            .setContentIntent(fullScreen)
            .addAction(0, t("notif_dismiss"), action(ACTION_DISMISS, 1))
            .addAction(0, t("notif_snooze", SNOOZE_MINUTES), action(ACTION_SNOOZE, 2))
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT // 끌 때까지 소리 반복
        runCatching { NotificationManagerCompat.from(context).notify(notificationId(alarmId), n) }
    }

    fun stopRinging(context: Context, alarmId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId(alarmId))
    }

    const val ACTION_DISMISS = "com.dongheon.dailyquote.alarm.DISMISS"
    const val ACTION_SNOOZE = "com.dongheon.dailyquote.alarm.SNOOZE"
}

/** 예약된 시각이 되면 호출됩니다. */
class WakeAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(WakeAlarms.EXTRA_ALARM_ID, -1)
        val snooze = intent.getBooleanExtra(WakeAlarms.EXTRA_SNOOZE, false)
        val alarm = WakeAlarms.byId(context, id)
        if (id != -1 && (snooze || alarm?.enabled == true)) {
            WakeAlarms.ring(context, id)
        }
        if (!snooze && alarm != null) {
            if (alarm.days.isEmpty()) {
                WakeAlarms.update(context, alarm.copy(enabled = false)) // 한 번만 울리는 알람은 끕니다
            } else {
                WakeAlarms.schedule(context, alarm) // 다음 반복 예약
            }
        }
    }
}

/** 알림에 붙은 '일어났어요' / '5분 뒤 다시' 버튼 */
class WakeAlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(WakeAlarms.EXTRA_ALARM_ID, -1)
        WakeAlarms.stopRinging(context, id)
        if (intent.action == WakeAlarms.ACTION_SNOOZE) WakeAlarms.snooze(context, id)
    }
}
