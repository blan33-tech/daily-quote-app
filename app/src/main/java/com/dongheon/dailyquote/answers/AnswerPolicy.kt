package com.dongheon.dailyquote.answers

import android.content.Context
import java.time.LocalDate

/**
 * 오글 해답서 이용 정책.
 * - 하루 FREE_DAILY_ANSWERS회는 광고 없이 바로 해답을 봅니다.
 * - 그 이후에는 보상형 광고를 끝까지 봐야 해답이 열립니다.
 * - 날짜가 바뀌면(매일 0시) 사용 횟수가 0으로 돌아갑니다.
 */
object AnswerPolicy {
    /** 하루 무료 해답 횟수 */
    const val FREE_DAILY_ANSWERS = 2

    /** true면 무료 횟수와 상관없이 첫 회부터 광고를 봐야 합니다. (테스트·정책 변경용) */
    const val ALWAYS_REQUIRE_AD = false

    /** 해답을 꾹 눌러야 하는 최소 시간 */
    const val MIN_PRESS_MILLIS = 1500L

    private const val PREFS = "answer_book"
    private const val KEY_COUNT = "dailyAnswerCount"
    private const val KEY_DATE = "lastAnswerDate"
    private const val KEY_SAVED = "savedAnswerIds"

    private fun sp(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** 오늘 사용한 해답 횟수. 저장된 날짜가 오늘이 아니면 0입니다. */
    fun dailyAnswerCount(context: Context): Int {
        val sp = sp(context)
        val last = sp.getString(KEY_DATE, null)
        return if (last == LocalDate.now().toString()) sp.getInt(KEY_COUNT, 0) else 0
    }

    fun freeRemaining(context: Context): Int =
        if (ALWAYS_REQUIRE_AD) 0 else (FREE_DAILY_ANSWERS - dailyAnswerCount(context)).coerceAtLeast(0)

    fun needsAd(context: Context): Boolean = freeRemaining(context) == 0

    /** 해답이 공개될 때 한 번 호출합니다. */
    fun recordAnswer(context: Context) {
        val count = dailyAnswerCount(context) + 1
        sp(context).edit()
            .putInt(KEY_COUNT, count)
            .putString(KEY_DATE, LocalDate.now().toString())
            .apply()
    }

    fun savedAnswerIds(context: Context): Set<Int> =
        sp(context).getStringSet(KEY_SAVED, emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()

    fun setSaved(context: Context, ids: Set<Int>) {
        sp(context).edit().putStringSet(KEY_SAVED, ids.map { it.toString() }.toSet()).apply()
    }
}
