package com.dongheon.dailyquote.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dongheon.dailyquote.alarm.WakeAlarms
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

enum class Mood(val key: String, val emoji: String) {
    Happy("happy", "🥰"),
    Calm("calm", "😌"),
    Tired("tired", "🥱"),
    Sad("sad", "🥹"),
    Fired("fired", "🔥");

    companion object {
        fun of(key: String) = entries.firstOrNull { it.key == key } ?: Calm
    }
}

data class MoodLog(val mood: Mood, val note: String, val quoteText: String, val sample: Boolean = false)

/** 마음 서랍에 담긴 글. key는 "q:<id>" (오늘의 글), "a:<id>" (해답), "c:<id>" (나만의 문장) */
data class SavedItem(val key: String, val kind: String, val text: String, val author: String, val savedAt: Long)

data class CustomQuote(val id: Long, val text: String, val author: String)

/**
 * 고백소 글. sampleIndex가 있으면 내장 샘플이고, 글·닉네임은 언어에 맞춰 사전에서 가져옵니다.
 * reactions: [😳 오글거리지만 좋네요, 💘 오늘 딱 필요했어요, 💪 힘이 나요]
 */
data class Confession(
    val id: String,
    val sampleIndex: Int?,
    val nickname: String,
    val text: String,
    val createdAt: Long,
    val reactions: List<Int>,
    val myReactions: Set<Int>,
    val hidden: Boolean = false,
    val reported: Boolean = false,
    val mine: Boolean = false,
)

/**
 * 앱 전체 상태. 화면은 여기 값을 읽고(Compose 상태라 바뀌면 자동 갱신), 바꿀 때는 함수를 부릅니다.
 * 모든 값은 기기(SharedPreferences)에 저장되어 앱을 껐다 켜도 유지됩니다.
 */
object AppStore {
    private lateinit var sp: SharedPreferences

    var locale: String by mutableStateOf("ko")
        private set
    var visitDates: Set<String> by mutableStateOf(emptySet())
        private set
    var moodLogs: Map<String, MoodLog> by mutableStateOf(emptyMap())
        private set
    var saved: List<SavedItem> by mutableStateOf(emptyList())
        private set
    var customQuotes: List<CustomQuote> by mutableStateOf(emptyList())
        private set
    var confessions: List<Confession> by mutableStateOf(emptyList())
        private set
    var widgetTheme: Int by mutableStateOf(0)
        private set
    var widgetSerif: Boolean by mutableStateOf(true)
        private set

    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        sp = context.applicationContext.getSharedPreferences("ogeul_store", Context.MODE_PRIVATE)
        locale = sp.getString("locale", null) ?: defaultLocale()
        visitDates = sp.getStringSet("visitDates", emptySet())!!.toSet()
        moodLogs = readMoods()
        saved = readSaved()
        customQuotes = readCustom()
        confessions = readConfessions()
        widgetTheme = sp.getInt("widgetTheme", 0)
        widgetSerif = sp.getBoolean("widgetSerif", true)
        initialized = true
        if (!sp.getBoolean("seeded", false)) seed(context)
    }

    private fun defaultLocale(): String = when (java.util.Locale.getDefault().language) {
        "en" -> "en"
        "ja" -> "ja"
        else -> "ko"
    }

    // ---------- 언어 ----------
    fun changeLocale(value: String) {
        locale = value
        sp.edit().putString("locale", value).apply()
    }

    // ---------- 출석 스트릭 ----------
    fun recordVisit() {
        val today = LocalDate.now().toString()
        if (today in visitDates) return
        visitDates = visitDates + today
        sp.edit().putStringSet("visitDates", visitDates).apply()
    }

    /** 오늘까지 며칠 연속으로 들어왔는지 */
    fun streak(): Int {
        var d = LocalDate.now()
        var n = 0
        while (d.toString() in visitDates) { n++; d = d.minusDays(1) }
        return n
    }

    // ---------- 기분 기록 ----------
    fun saveMood(date: LocalDate, mood: Mood, note: String, quoteText: String) {
        moodLogs = moodLogs + (date.toString() to MoodLog(mood, note.take(50), quoteText))
        writeMoods()
    }

    private fun readMoods(): Map<String, MoodLog> {
        val o = JSONObject(sp.getString("moodLogs", "{}")!!)
        return o.keys().asSequence().associateWith { k ->
            val m = o.getJSONObject(k)
            MoodLog(Mood.of(m.getString("mood")), m.optString("note"), m.optString("quoteText"), m.optBoolean("sample"))
        }
    }

    private fun writeMoods() {
        val o = JSONObject()
        moodLogs.forEach { (k, v) ->
            o.put(k, JSONObject().put("mood", v.mood.key).put("note", v.note).put("quoteText", v.quoteText).put("sample", v.sample))
        }
        sp.edit().putString("moodLogs", o.toString()).apply()
    }

    // ---------- 마음 서랍 ----------
    fun isSaved(key: String) = saved.any { it.key == key }

    fun toggleSaved(key: String, kind: String, text: String, author: String) {
        saved = if (isSaved(key)) saved.filterNot { it.key == key }
        else listOf(SavedItem(key, kind, text, author, System.currentTimeMillis())) + saved
        writeSaved()
    }

    fun removeSaved(key: String) {
        saved = saved.filterNot { it.key == key }
        writeSaved()
    }

    private fun readSaved(): List<SavedItem> {
        val a = JSONArray(sp.getString("saved", "[]")!!)
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            SavedItem(o.getString("key"), o.getString("kind"), o.getString("text"), o.optString("author"), o.getLong("savedAt"))
        }
    }

    private fun writeSaved() {
        val a = JSONArray()
        saved.forEach {
            a.put(JSONObject().put("key", it.key).put("kind", it.kind).put("text", it.text).put("author", it.author).put("savedAt", it.savedAt))
        }
        sp.edit().putString("saved", a.toString()).apply()
    }

    // ---------- 나만의 문장 ----------
    fun addCustomQuote(text: String, author: String) {
        customQuotes = customQuotes + CustomQuote(System.currentTimeMillis(), text.trim(), author.trim())
        writeCustom()
    }

    fun deleteCustomQuote(id: Long) {
        customQuotes = customQuotes.filterNot { it.id == id }
        writeCustom()
    }

    private fun readCustom(): List<CustomQuote> {
        val a = JSONArray(sp.getString("custom", "[]")!!)
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            CustomQuote(o.getLong("id"), o.getString("text"), o.optString("author"))
        }
    }

    private fun writeCustom() {
        val a = JSONArray()
        customQuotes.forEach { a.put(JSONObject().put("id", it.id).put("text", it.text).put("author", it.author)) }
        sp.edit().putString("custom", a.toString()).apply()
    }

    // ---------- 고백소 ----------
    fun addConfession(nickname: String, text: String) {
        val c = Confession(
            id = "u" + System.currentTimeMillis(), sampleIndex = null, nickname = nickname, text = text.trim(),
            createdAt = System.currentTimeMillis(), reactions = listOf(0, 0, 0), myReactions = emptySet(), mine = true,
        )
        confessions = listOf(c) + confessions
        writeConfessions()
    }

    fun toggleReaction(id: String, index: Int) {
        confessions = confessions.map { c ->
            if (c.id != id) c else {
                val on = index in c.myReactions
                c.copy(
                    reactions = c.reactions.mapIndexed { i, n -> if (i == index) (n + if (on) -1 else 1).coerceAtLeast(0) else n },
                    myReactions = if (on) c.myReactions - index else c.myReactions + index,
                )
            }
        }
        writeConfessions()
    }

    fun hideConfession(id: String, report: Boolean) {
        confessions = confessions.map { if (it.id == id) it.copy(hidden = true, reported = it.reported || report) else it }
        writeConfessions()
    }

    fun deleteConfession(id: String) {
        confessions = confessions.filterNot { it.id == id }
        writeConfessions()
    }

    fun unhideAll() {
        confessions = confessions.map { it.copy(hidden = false) }
        writeConfessions()
    }

    private fun readConfessions(): List<Confession> {
        val a = JSONArray(sp.getString("confessions", "[]")!!)
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            val r = o.getJSONArray("reactions")
            val m = o.getJSONArray("my")
            Confession(
                id = o.getString("id"),
                sampleIndex = if (o.has("sample")) o.getInt("sample") else null,
                nickname = o.optString("nickname"),
                text = o.optString("text"),
                createdAt = o.getLong("createdAt"),
                reactions = (0 until r.length()).map { i -> r.getInt(i) },
                myReactions = (0 until m.length()).map { i -> m.getInt(i) }.toSet(),
                hidden = o.optBoolean("hidden"),
                reported = o.optBoolean("reported"),
                mine = o.optBoolean("mine"),
            )
        }
    }

    private fun writeConfessions() {
        val a = JSONArray()
        confessions.forEach { c ->
            val o = JSONObject()
                .put("id", c.id).put("nickname", c.nickname).put("text", c.text).put("createdAt", c.createdAt)
                .put("reactions", JSONArray(c.reactions)).put("my", JSONArray(c.myReactions.toList()))
                .put("hidden", c.hidden).put("reported", c.reported).put("mine", c.mine)
            c.sampleIndex?.let { o.put("sample", it) }
            a.put(o)
        }
        sp.edit().putString("confessions", a.toString()).apply()
    }

    // ---------- 위젯 테마 ----------
    fun setWidget(theme: Int, serif: Boolean) {
        widgetTheme = theme
        widgetSerif = serif
        sp.edit().putInt("widgetTheme", theme).putBoolean("widgetSerif", serif).apply()
    }

    // ---------- 첫 실행 샘플 데이터 ----------
    private fun seed(context: Context) {
        val today = LocalDate.now()
        // 최근 5일치 샘플 감정 기록 + 출석
        val sampleMoods = listOf(Mood.Fired, Mood.Tired, Mood.Calm, Mood.Happy, Mood.Sad)
        val logs = moodLogs.toMutableMap()
        val visits = visitDates.toMutableSet()
        sampleMoods.forEachIndexed { i, mood ->
            val d = today.minusDays((i + 1).toLong())
            logs.putIfAbsent(
                d.toString(),
                MoodLog(mood, Content.sampleMoodNote(locale, i), Content.quotesFor(locale)[i].text, sample = true),
            )
            visits += d.toString()
        }
        moodLogs = logs; writeMoods()
        visitDates = visits; sp.edit().putStringSet("visitDates", visitDates).apply()

        // 고백소 샘플 8개
        val now = System.currentTimeMillis()
        val reactionSeeds = listOf(
            listOf(12, 30, 8), listOf(5, 18, 22), listOf(27, 9, 4), listOf(3, 41, 17),
            listOf(19, 6, 25), listOf(8, 14, 33), listOf(22, 11, 9), listOf(6, 28, 15),
        )
        confessions = (0 until 8).map { i ->
            Confession(
                id = "s$i", sampleIndex = i, nickname = "", text = "",
                createdAt = now - (i + 1) * 47L * 60_000, reactions = reactionSeeds[i], myReactions = emptySet(),
            )
        } + confessions
        writeConfessions()

        // 예전 버전의 즐겨찾기를 마음 서랍으로 옮기기
        val oldFavs = context.getSharedPreferences("daily_quote", Context.MODE_PRIVATE)
            .getStringSet("favorites", emptySet())!!.mapNotNull { it.toIntOrNull() }
        if (oldFavs.isNotEmpty()) {
            com.dongheon.dailyquote.Quotes.ensureLoaded(context)
            oldFavs.mapNotNull { com.dongheon.dailyquote.Quotes.byId(it) }.forEach { q ->
                if (!isSaved("q:${q.id}")) {
                    saved = saved + SavedItem("q:${q.id}", "quote", q.text, q.author, now)
                }
            }
            writeSaved()
        }

        // 기본 알람 1개 (놀라지 않도록 꺼진 상태로 제공)
        WakeAlarms.load(context)
        if (WakeAlarms.list.isEmpty()) {
            val a = WakeAlarms.add(context, 7, 0, (1..5).toSet(), Content.alarmPresets(locale)[0])
            WakeAlarms.update(context, a.copy(enabled = false))
        }
        sp.edit().putBoolean("seeded", true).apply()
    }

    /** 샘플 감정 기록/출석을 지웁니다. (고백소 샘플 글은 남겨 둡니다) */
    fun clearSamples() {
        val sampleDates = moodLogs.filterValues { it.sample }.keys
        moodLogs = moodLogs.filterValues { !it.sample }
        writeMoods()
        visitDates = visitDates - sampleDates
        sp.edit().putStringSet("visitDates", visitDates).apply()
    }
}
