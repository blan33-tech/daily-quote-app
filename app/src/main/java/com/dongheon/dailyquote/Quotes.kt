package com.dongheon.dailyquote

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

data class Quote(val id: Int, val text: String, val author: String)

/**
 * 글 목록. 앱에 들어 있는 기본 목록(assets/quotes.json)으로 시작하고,
 * 하루에 한 번 GitHub 저장소의 최신 quotes.json을 받아 와서 바꿔 끼웁니다.
 * 새 글을 추가하려면 저장소의 quotes/quotes.json에 항목을 덧붙이기만 하면 됩니다.
 */
object Quotes {
    const val REMOTE_URL =
        "https://raw.githubusercontent.com/blan33-tech/daily-quote-app/main/quotes/quotes.json"
    private const val CACHE_FILE = "quotes.json"
    private const val TAG = "Quotes"

    var all: List<Quote> by mutableStateOf(emptyList())
        private set
    var updatedLabel: String by mutableStateOf("")
        private set
    private var byIdMap: Map<Int, Quote> = emptyMap()

    /** 저장된 최신 목록이 있으면 그것을, 없으면 앱 기본 목록을 불러옵니다. */
    @Synchronized
    fun ensureLoaded(context: Context) {
        if (all.isNotEmpty()) return
        val cached = File(context.filesDir, CACHE_FILE)
        val fromCache = if (cached.exists()) runCatching { parse(cached.readText()) }.getOrNull() else null
        val bundled = parse(context.assets.open(CACHE_FILE).bufferedReader().use { it.readText() })
        apply(if (fromCache != null && fromCache.second.size >= bundled.second.size) fromCache else bundled)
    }

    /** 원격 목록을 받아 와 저장합니다. 새 글이 생겼으면 true. */
    suspend fun refresh(context: Context): Boolean = withContext(Dispatchers.IO) {
        ensureLoaded(context)
        try {
            val conn = (URL(REMOTE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                useCaches = false
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val parsed = parse(body)
            if (parsed.second.isEmpty()) return@withContext false
            File(context.filesDir, CACHE_FILE).writeText(body)
            val changed = parsed.second.size != all.size || parsed.first != updatedLabel
            withContext(Dispatchers.Main) { apply(parsed) }
            changed
        } catch (e: Exception) {
            Log.w(TAG, "새 글 목록을 받지 못했어요", e)
            false
        }
    }

    private fun parse(json: String): Pair<String, List<Quote>> {
        val root = JSONObject(json)
        val arr = root.getJSONArray("quotes")
        val list = (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Quote(o.getInt("id"), o.getString("text"), o.optString("author", "작자 미상"))
        }
        return root.optString("updated", "") to list
    }

    private fun apply(data: Pair<String, List<Quote>>) {
        byIdMap = data.second.associateBy { it.id }
        updatedLabel = data.first
        all = data.second.sortedBy { it.id }
    }

    fun byId(id: Int): Quote? = byIdMap[id]

    /**
     * 날짜마다 정해진 글을 돌려줍니다. 같은 날에는 언제 열어도 같은 글이고,
     * 순서는 섞여 있어서 목록 순서대로 나오지 않습니다.
     */
    fun forDay(epochDay: Long): Quote {
        val list = all
        val n = list.size
        var step = 7919L
        while (gcd(step, n.toLong()) != 1L) step++
        val idx = Math.floorMod(epochDay * step + 13, n.toLong()).toInt()
        return list[idx]
    }

    private tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)

    /** 하루에 한 번, 인터넷이 될 때 새 글 목록을 받아 오도록 예약합니다. */
    fun scheduleDailySync(context: Context) {
        val request = PeriodicWorkRequestBuilder<QuoteSyncWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork("quote-sync", ExistingPeriodicWorkPolicy.KEEP, request)
    }
}

class QuoteSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        Quotes.refresh(applicationContext)
        return Result.success()
    }
}
