package com.dongheon.dailyquote.data

import com.dongheon.dailyquote.Quote
import com.dongheon.dailyquote.Quotes

/** 언어별 내장 콘텐츠: 오늘의 글, 해답서 문구, 고백소 샘플, 닉네임, 알람 프리셋 등. */
object Content {

    // ---------------- 오늘의 글 ----------------
    // 한국어는 저장소의 quotes.json(매일 업데이트)을 쓰고, 영어·일본어는 아래 목록을 씁니다.
    // id가 한국어 글과 겹치지 않도록 영어는 100000번대, 일본어는 200000번대를 씁니다.
    private val enQuotes = listOf(
        "The journey of a thousand miles begins with a single step." to "Lao Tzu",
        "It does not matter how slowly you go as long as you do not stop." to "Confucius",
        "Whether you think you can or you think you can't, you're right." to "Henry Ford",
        "The best time to plant a tree was 20 years ago. The second best time is now." to "Proverb",
        "Be yourself; everyone else is already taken." to "Oscar Wilde",
        "In the middle of difficulty lies opportunity." to "Albert Einstein",
        "Life is like riding a bicycle. To keep your balance you must keep moving." to "Albert Einstein",
        "Happiness is not something ready made. It comes from your own actions." to "Dalai Lama",
        "Keep your face always toward the sunshine, and shadows will fall behind you." to "Walt Whitman",
        "You are braver than you believe, stronger than you seem, and smarter than you think." to "A. A. Milne",
        "What lies behind us and what lies before us are tiny matters compared to what lies within us." to "Henry S. Haskins",
        "Act as if what you do makes a difference. It does." to "William James",
        "Success is not final, failure is not fatal: it is the courage to continue that counts." to "Winston Churchill",
        "The only way to do great work is to love what you do." to "Steve Jobs",
        "Do what you can, with what you have, where you are." to "Theodore Roosevelt",
        "Comparison is the thief of joy." to "Theodore Roosevelt",
        "No act of kindness, no matter how small, is ever wasted." to "Aesop",
        "Slow and steady wins the race." to "Aesop",
        "Darkness cannot drive out darkness; only light can do that." to "Martin Luther King Jr.",
        "It always seems impossible until it's done." to "Nelson Mandela",
        "What is essential is invisible to the eye." to "Antoine de Saint-Exupéry",
        "Tomorrow is another day." to "Margaret Mitchell",
        "Write it on your heart that every day is the best day in the year." to "Ralph Waldo Emerson",
        "Simplicity is the ultimate sophistication." to "Leonardo da Vinci",
        "Not all those who wander are lost." to "J. R. R. Tolkien",
        "Happiness can be found even in the darkest of times, if one only remembers to turn on the light." to "J. K. Rowling",
        "Hope is the thing with feathers that perches in the soul." to "Emily Dickinson",
        "The wound is the place where the Light enters you." to "Rumi",
        "If you want to go fast, go alone. If you want to go far, go together." to "African proverb",
        "Fall seven times, stand up eight." to "Japanese proverb",
    ).mapIndexed { i, (t, a) -> Quote(100000 + i, t, a) }

    private val jaQuotes = listOf(
        "千里の道も一歩から。" to "老子",
        "七転び八起き。" to "ことわざ",
        "継続は力なり。" to "ことわざ",
        "石の上にも三年。" to "ことわざ",
        "笑う門には福来る。" to "ことわざ",
        "明日は明日の風が吹く。" to "ことわざ",
        "急がば回れ。" to "ことわざ",
        "雨降って地固まる。" to "ことわざ",
        "塵も積もれば山となる。" to "ことわざ",
        "一期一会。" to "茶道の言葉",
        "止まりさえしなければ、どんなにゆっくりでも進めばよい。" to "孔子",
        "学びて時にこれを習う、また説ばしからずや。" to "孔子",
        "己の欲せざる所は人に施すこと勿れ。" to "孔子",
        "足るを知る者は富む。" to "老子",
        "あなたがやろうとしてできないことはない。" to "作者不詳",
        "人生は自転車に乗るようなもの。倒れないためには走り続けなければならない。" to "アインシュタイン",
        "失敗したのではない。うまくいかない方法を一万通り見つけただけだ。" to "エジソン",
        "大切なものは、目に見えない。" to "サン＝テグジュペリ『星の王子さま』",
        "明日はまた別の日。" to "マーガレット・ミッチェル",
        "あなたの同意なしに、誰もあなたを劣っていると感じさせることはできない。" to "エレノア・ルーズベルト",
        "やってみせ、言って聞かせて、させてみせ、ほめてやらねば人は動かじ。" to "山本五十六",
        "為せば成る、為さねば成らぬ何事も。" to "上杉鷹山",
        "雨ニモマケズ、風ニモマケズ。" to "宮沢賢治",
        "自分の感受性くらい、自分で守れ。" to "茨木のり子",
        "急がなくていい。自分のペースで咲けばいい。" to "作者不詳",
        "今日という日は、残りの人生の最初の日。" to "作者不詳",
        "小さなことを積み重ねることが、とんでもないところへ行くただ一つの道。" to "イチロー",
        "夢は逃げない。逃げるのはいつも自分だ。" to "作者不詳",
        "比べるなら、昨日の自分と。" to "作者不詳",
        "優しさは、誰にでも話せる言葉。" to "作者不詳",
    ).mapIndexed { i, (t, a) -> Quote(200000 + i, t, a) }

    fun quotesFor(locale: String): List<Quote> = when (locale) {
        "en" -> enQuotes
        "ja" -> jaQuotes
        else -> Quotes.all.ifEmpty { enQuotes }
    }

    /** 날짜마다 정해진 오늘의 글 (언어별) */
    fun todayQuote(locale: String, epochDay: Long): Quote =
        if (locale == "ko" && Quotes.all.isNotEmpty()) Quotes.forDay(epochDay)
        else {
            val list = quotesFor(locale)
            list[Math.floorMod(epochDay * 7 + 3, list.size.toLong()).toInt()]
        }

    // ---------------- 해답서 (ko는 answers/Answers.kt) ----------------
    val answersEn = listOf(
        "Stop overthinking and just start. You'll do better than you think.",
        "Now is the time. A more perfect moment isn't coming.",
        "You already know the answer. Take one step toward it.",
        "Break it into tiny pieces. Today, just the first one.",
        "Trying and regretting hurts less. Go for it.",
        "It's okay to say no. This time, really.",
        "Send that message you've been putting off. Today.",
        "The plan is good enough. Just press start.",
        "Not their pace. Yours. Keep going.",
        "Wait a little longer. The timing is ripening.",
        "Today you don't have to try so hard. Be gentle with yourself.",
        "You're doing well enough. Truly.",
        "Taking a break won't make the road disappear.",
        "Your worry is proof that you care.",
        "The answer tonight is: go to bed early.",
        "You don't have to be perfect to be loved.",
        "Have something warm to drink, then think again.",
        "This too shall pass. Faster than you think.",
        "It's okay to cry. You'll feel lighter after.",
        "You don't have to solve everything today.",
        "The universe is getting ready to take your side. Hang in there!",
        "Fate just winked at you. Did you miss it?",
        "That worry shrinks by half after a good meal.",
        "You're already the main character. Main characters win in the end.",
        "The stars held a meeting. Unanimous vote: yes.",
        "Look in the mirror. The answer is smiling back.",
        "Today's lucky item: your courage.",
        "A worry doll will worry for you. You can clock out.",
        "Next episode preview: a plot twist. A good one.",
        "It will work out. This book guarantees it. (The universe takes responsibility.)",
        "Sincerity always finds its way. Reach out first.",
        "They won't know unless you say it. Be honest today.",
        "If a relationship drains you, it's okay to step back.",
        "Don't pile up hurt feelings. Let them out, gently.",
        "Smile first. They might be waiting for it.",
        "The sooner the apology, the warmer it is.",
        "Watch what they do. It's more accurate than words.",
        "If you like them, say so. It's simpler than you think.",
        "Take care of yourself first. Happy alone, happier together.",
        "Text someone you're grateful for today. You'll see the answer.",
    )

    val answersJa = listOf(
        "悩む時間があったら、まず始めてみて。思ったよりずっとうまくいくよ。",
        "今です。もっと完璧なタイミングは来ません。",
        "答えはもう知っているはず。そっちへ一歩だけ。",
        "小さく分けよう。今日は最初のひとかけらだけ。",
        "やって後悔するほうが痛くない。行っておいで。",
        "「いいえ」と言っても大丈夫。今回こそは。",
        "後回しにしていたあの連絡、今日送ろう。",
        "計画はもう十分。あとはスタートボタンを押すだけ。",
        "人のペースじゃなく、あなたのペースで。",
        "もう少し待とう。タイミングが熟している最中です。",
        "今日は無理にがんばらなくていい日。自分に優しく。",
        "十分よくやってるよ。本当に。",
        "少し休んでも、道は消えません。",
        "その不安は、あなたが本気だという証拠。",
        "今夜の正解は、早く寝ること。",
        "完璧じゃなくても、愛される資格はあるよ。",
        "温かいものを一杯飲んでから、もう一度考えよう。",
        "これもきっと過ぎていく。思ったより早く。",
        "泣いてもいいよ。そのあと少し軽くなるから。",
        "全部を今日解決しなくていい。",
        "宇宙が今、あなたの味方をする準備中。もう少しだけ踏ん張って！",
        "運命がさっきあなたにウインクしたよ。見逃した？",
        "その悩み、おいしいものを食べたら半分になります。",
        "あなたはもう主人公。主人公は最後に勝つものです。",
        "星たちの会議の結果、満場一致で「うまくいく」。",
        "鏡を見てみて。答えが笑っているよ。",
        "今日のラッキーアイテムは、あなたの勇気。",
        "心配人形が代わりに心配してくれるって。あなたは定時退社を。",
        "人生ドラマ次回予告：どんでん返しあり。いい方向に。",
        "それはうまくいきます。この本が保証します。（責任は宇宙が）",
        "真心はきっと伝わる。先に手を差し伸べてみて。",
        "言わなきゃ伝わらない。今日は素直になってもいい日。",
        "疲れる関係なら、距離を置いても大丈夫。",
        "寂しさはためこまずに、やさしく伝えよう。",
        "先に笑ってみて。相手も待っているかも。",
        "謝るのは早いほど温かい。",
        "その人の行動を見て。言葉より正確だから。",
        "好きなら、好きと言おう。思ったより簡単だよ。",
        "まず自分を大切に。ひとりで幸せな人は、ふたりでも幸せ。",
        "今日、感謝している人に一行メッセージを。答えが見えるはず。",
    )

    // ---------------- 고백소 ----------------
    private val confessionsKo = listOf(
        "엄마, 매일 아침 챙겨 준 도시락 덕분에 버텼어. 말은 못 했지만 진짜 고마워." to "새벽감성 고양이",
        "오늘 회의에서 떨렸지만 끝까지 말했다. 나 자신 칭찬해." to "용기낸 직장인",
        "친구야, 연락 자주 못 해도 늘 네 편이야. 시험 꼭 붙자!" to "퇴근길 아메리카노",
        "1년 전의 나에게. 그때 포기하지 않아 줘서 고마워. 지금 꽤 괜찮아." to "햇살 모으는 다람쥐",
        "아빠 말투가 무뚝뚝해도 다 알아요. 이번 주말엔 제가 먼저 전화할게요." to "주말기다리는 펭귄",
        "취준 8개월 차. 오늘도 떨어졌지만 내일 또 쓴다. 우리 다 잘될 거야." to "밤산책하는 여우",
        "동생아, 언니가 잔소리 많이 해서 미안. 사실 너 엄청 자랑스러워." to "라디오 듣는 곰",
        "오늘 처음 달리기 3km 성공! 별거 아니지만 나한텐 큰일이야." to "새벽 러너 토끼",
    )
    private val confessionsEn = listOf(
        "Mom, your lunchboxes got me through every morning. I never said it, but thank you." to "Midnight Cat",
        "I was shaking in today's meeting, but I spoke up till the end. Proud of me." to "Brave Office Worker",
        "Friend, even when I don't text, I'm always on your side. Let's pass that exam!" to "Commute Americano",
        "To me a year ago: thanks for not giving up. Things are pretty okay now." to "Sunshine Squirrel",
        "Dad, I know you care even when you sound gruff. I'll call you first this weekend." to "Weekend Penguin",
        "Eight months of job hunting. Rejected again today, applying again tomorrow. We'll all make it." to "Night-walk Fox",
        "Sis, sorry for nagging so much. Honestly, I'm so proud of you." to "Radio Bear",
        "Ran 3km for the first time today! Small thing, big deal for me." to "Dawn Runner Bunny",
    )
    private val confessionsJa = listOf(
        "お母さん、毎朝のお弁当のおかげで頑張れた。言えなかったけど本当にありがとう。" to "夜更かし猫",
        "今日の会議、震えたけど最後まで話せた。自分をほめたい。" to "勇気を出した会社員",
        "友よ、なかなか連絡できなくてもいつも味方だよ。試験、絶対受かろう！" to "帰り道のアメリカーノ",
        "一年前の私へ。あのとき諦めないでくれてありがとう。今けっこう大丈夫。" to "陽だまりリス",
        "お父さん、ぶっきらぼうでも分かってるよ。今週末は私から電話するね。" to "週末待ちペンギン",
        "就活8か月目。今日も落ちたけど明日また出す。みんなきっとうまくいく。" to "夜散歩のキツネ",
        "妹へ、口うるさくてごめん。本当はすごく誇りに思ってる。" to "ラジオを聴くクマ",
        "今日初めて3km走れた！小さなことだけど、私には大事件。" to "早朝ランナーうさぎ",
    )

    fun sampleConfession(locale: String, index: Int): Pair<String, String> =
        when (locale) { "en" -> confessionsEn; "ja" -> confessionsJa; else -> confessionsKo }[index]

    private val nickA = mapOf(
        "ko" to listOf("새벽감성", "퇴근길", "용기낸", "햇살 모으는", "밤산책하는", "라디오 듣는", "주말기다리는", "커피 한 잔", "포근한", "반짝이는"),
        "en" to listOf("Midnight", "Commute", "Brave", "Sunny", "Night-walk", "Radio", "Weekend", "Coffee", "Cozy", "Sparkly"),
        "ja" to listOf("夜更かし", "帰り道の", "勇気を出した", "陽だまり", "夜散歩の", "ラジオ好きの", "週末待ちの", "コーヒー好きの", "ぽかぽか", "きらきら"),
    )
    private val nickB = mapOf(
        "ko" to listOf("고양이", "아메리카노", "직장인", "다람쥐", "여우", "곰", "펭귄", "토끼", "고래", "해바라기"),
        "en" to listOf("Cat", "Americano", "Worker", "Squirrel", "Fox", "Bear", "Penguin", "Bunny", "Whale", "Sunflower"),
        "ja" to listOf("猫", "アメリカーノ", "会社員", "リス", "キツネ", "クマ", "ペンギン", "うさぎ", "クジラ", "ひまわり"),
    )

    fun randomNickname(locale: String): String {
        val a = (nickA[locale] ?: nickA["ko"]!!).random()
        val b = (nickB[locale] ?: nickB["ko"]!!).random()
        return "$a $b"
    }

    /** 기본 금칙어 (부분 일치). 실제 서비스에서는 서버 쪽 필터가 함께 필요합니다. */
    private val bannedWords = listOf(
        "시발", "씨발", "ㅅㅂ", "병신", "ㅂㅅ", "개새", "좆", "존나", "미친놈", "미친년", "닥쳐", "죽어",
        "fuck", "shit", "bitch", "asshole", "bastard", "kill yourself",
        "死ね", "クソ", "バカ野郎", "殺す",
    )

    fun hasBannedWord(text: String): Boolean {
        val t = text.lowercase().replace(" ", "")
        return bannedWords.any { t.contains(it.replace(" ", "")) }
    }

    // ---------------- 알람 라벨 프리셋 ----------------
    fun alarmPresets(locale: String): List<String> = when (locale) {
        "en" -> listOf("To me, who'll make it through today", "Lunch refresh", "Pat on the back for today")
        "ja" -> listOf("今日も乗り切る私へ", "ランチでリフレッシュ", "今日もおつかれさま")
        else -> listOf("오늘도 버텨낼 나에게", "점심 리프레시", "수고한 오늘 토닥토닥")
    }

    // ---------------- 샘플 기분 메모 ----------------
    fun sampleMoodNote(locale: String, i: Int): String = when (locale) {
        "en" -> listOf("Finished the report early. Let's go!", "Too many meetings…", "Quiet walk after lunch", "Got a sweet message from a friend", "Long day. Need a hug.")[i]
        "ja" -> listOf("報告書を早めに終わらせた！", "会議が多すぎた…", "昼休みの静かな散歩", "友だちから嬉しいメッセージ", "長い一日。ぎゅっとしてほしい。")[i]
        else -> listOf("보고서 일찍 끝냈다! 가보자고", "회의가 너무 많았던 날…", "점심 먹고 조용히 산책", "친구한테 다정한 문자 받음", "길었던 하루. 토닥토닥이 필요해")[i]
    }
}
