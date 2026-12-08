package com.dongheon.dailyquote.answers

enum class AnswerTone(val label: String) {
    Action("실행"),
    Comfort("위로"),
    Playful("오글"),
    Relation("관계"),
}

data class Answer(val id: Int, val text: String, val tone: AnswerTone)

/** 오글 해답서에 들어 있는 해답 문구. 새 문구는 목록 끝에 추가하세요. (id는 순서로 매겨집니다) */
object Answers {
    private val raw = listOf(
        // 실행/단호
        AnswerTone.Action to "고민할 시간에 일단 시작하세요. 생각보다 훨씬 잘할 거예요.",
        AnswerTone.Action to "지금입니다. 더 완벽한 때는 오지 않아요.",
        AnswerTone.Action to "답은 이미 알고 있잖아요. 그쪽으로 한 걸음만.",
        AnswerTone.Action to "작게 쪼개세요. 오늘은 딱 첫 조각만.",
        AnswerTone.Action to "해 보고 후회하는 쪽이 덜 아파요. 가세요.",
        AnswerTone.Action to "'아니요'라고 말해도 괜찮습니다. 이번엔 꼭요.",
        AnswerTone.Action to "미루던 그 연락, 오늘 보내세요.",
        AnswerTone.Action to "계획은 충분해요. 이제 실행 버튼만 누르면 됩니다.",
        AnswerTone.Action to "남의 속도 말고, 당신의 속도로 밀고 나가세요.",
        AnswerTone.Action to "조금 더 기다리세요. 타이밍이 무르익는 중이에요.",
        // 위로/휴식
        AnswerTone.Comfort to "오늘은 억지로 애쓰지 않아도 되는 날입니다. 스스로에게 관대해지세요.",
        AnswerTone.Comfort to "충분히 잘하고 있어요. 정말로요.",
        AnswerTone.Comfort to "잠깐 쉬어 가도 길은 사라지지 않아요.",
        AnswerTone.Comfort to "지금 느끼는 불안은 당신이 진심이라는 증거예요.",
        AnswerTone.Comfort to "오늘 밤은 일찍 자는 것이 정답입니다.",
        AnswerTone.Comfort to "완벽하지 않아도 괜찮아요. 그래도 사랑받을 자격이 있어요.",
        AnswerTone.Comfort to "따뜻한 거 한 잔 마시고 다시 생각해 봐요.",
        AnswerTone.Comfort to "이 또한 지나갑니다. 생각보다 빨리요.",
        AnswerTone.Comfort to "울어도 돼요. 그다음엔 조금 가벼워질 거예요.",
        AnswerTone.Comfort to "모든 걸 오늘 해결하지 않아도 됩니다.",
        // 유쾌한 오글
        AnswerTone.Playful to "우주가 지금 당신 편을 들려고 준비 중입니다. 조금만 더 버텨요!",
        AnswerTone.Playful to "운명이 방금 당신에게 윙크했어요. 못 보셨죠?",
        AnswerTone.Playful to "그 고민, 맛있는 거 먹고 나면 반으로 줄어듭니다.",
        AnswerTone.Playful to "당신은 이미 주인공이에요. 주인공은 결국 이깁니다.",
        AnswerTone.Playful to "별들이 회의한 결과, 만장일치로 '된다'입니다.",
        AnswerTone.Playful to "지금 거울을 보세요. 해답이 웃고 있네요.",
        AnswerTone.Playful to "오늘의 행운 아이템은 당신의 용기입니다.",
        AnswerTone.Playful to "걱정 인형이 대신 걱정해 준대요. 당신은 퇴근하세요.",
        AnswerTone.Playful to "인생 드라마 다음 화 예고: 반전 있음. 좋은 쪽으로.",
        AnswerTone.Playful to "그 일은 잘 풀립니다. 이 책이 보증해요. (책임은 우주가)",
        // 연애/관계
        AnswerTone.Relation to "진심은 결국 통하게 되어 있어요. 먼저 손을 내밀어 보세요.",
        AnswerTone.Relation to "말하지 않으면 몰라요. 오늘은 솔직해져도 좋아요.",
        AnswerTone.Relation to "당신을 지치게 하는 관계라면, 거리를 두어도 괜찮아요.",
        AnswerTone.Relation to "서운함은 쌓지 말고 꺼내세요. 부드럽게요.",
        AnswerTone.Relation to "먼저 웃어 주세요. 그 사람도 기다리고 있을지 몰라요.",
        AnswerTone.Relation to "사과는 빠를수록 따뜻합니다.",
        AnswerTone.Relation to "그 사람의 행동을 보세요. 말보다 정확해요.",
        AnswerTone.Relation to "좋아한다면, 좋아한다고. 생각보다 간단해요.",
        AnswerTone.Relation to "혼자여도 괜찮은 사람이 함께여도 행복해요. 나부터 아껴 주세요.",
        AnswerTone.Relation to "오늘 고마운 사람에게 한 줄 문자를 보내 보세요. 답이 보일 거예요.",
    )

    val all: List<Answer> = raw.mapIndexed { i, (tone, text) -> Answer(i, text, tone) }

    fun byId(id: Int): Answer? = all.getOrNull(id)

    /** 선택한 언어의 해답 문구 */
    fun textOf(answer: Answer, locale: String): String = when (locale) {
        "en" -> com.dongheon.dailyquote.data.Content.answersEn.getOrNull(answer.id)
        "ja" -> com.dongheon.dailyquote.data.Content.answersJa.getOrNull(answer.id)
        else -> null
    } ?: answer.text

    fun random(exceptId: Int? = null): Answer {
        var a = all.random()
        while (a.id == exceptId && all.size > 1) a = all.random()
        return a
    }
}
