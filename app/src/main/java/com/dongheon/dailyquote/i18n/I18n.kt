package com.dongheon.dailyquote.i18n

import com.dongheon.dailyquote.data.AppStore

/**
 * 다국어 사전. 키마다 [한국어, 영어, 일본어] 순서로 적습니다.
 * 새 언어를 추가하려면 LANGUAGES에 코드를 넣고 각 배열 끝에 번역을 덧붙이면 됩니다.
 */
object I18n {
    val LANGUAGES = listOf("ko" to "한국어", "en" to "English", "ja" to "日本語")

    private fun idx(locale: String) = LANGUAGES.indexOfFirst { it.first == locale }.coerceAtLeast(0)

    fun get(locale: String, key: String, vararg args: Any): String {
        val arr = dict[key] ?: return key
        val s = arr.getOrNull(idx(locale)) ?: arr[0]
        return if (args.isEmpty()) s else String.format(s, *args)
    }

    private val dict: Map<String, Array<String>> = mapOf(
        // 공통 / 브랜드
        "app_name" to arrayOf("오글", "Ogeul", "オグル"),
        "slogan" to arrayOf("하루 한 번, 기분 좋게 오글거리는 시간", "Once a day, a little cheesy, a lot cozy", "一日一回、ほっこり照れくさい時間"),
        "brand_line" to arrayOf("오글 · 아침마다 배달되는 기분 좋은 오글거림", "Ogeul · Cozy words delivered every morning", "オグル・毎朝届く、ちょっと照れくさい言葉"),
        "cancel" to arrayOf("취소", "Cancel", "キャンセル"),
        "save" to arrayOf("저장", "Save", "保存"),
        "close" to arrayOf("닫기", "Close", "閉じる"),
        "delete" to arrayOf("삭제", "Delete", "削除"),
        "remove" to arrayOf("빼기", "Remove", "外す"),
        "change" to arrayOf("변경", "Change", "変更"),
        "am" to arrayOf("오전", "AM", "午前"),
        "pm" to arrayOf("오후", "PM", "午後"),

        // 탭
        "tab_today" to arrayOf("오늘", "Today", "今日"),
        "tab_answers" to arrayOf("해답서", "Answers", "答えの本"),
        "tab_confess" to arrayOf("고백소", "Confess", "告白所"),
        "tab_library" to arrayOf("내 서재", "Library", "本棚"),

        // 홈
        "home_dj" to arrayOf(
            "오늘도 오글 라디오에 주파수 맞춰 주셨네요 📻",
            "Thanks for tuning in to Ogeul Radio today 📻",
            "今日もオグルラジオにチューニングありがとう 📻",
        ),
        "streak" to arrayOf("🔥 %d일째 오글거리는 중", "🔥 Day %d of cozy vibes", "🔥 %d日連続でほっこり中"),
        "alarm_preview" to arrayOf("🔔 알람 미리보기", "🔔 Alarm preview", "🔔 アラームのプレビュー"),
        "today_label" to arrayOf("오늘의 오글", "Today's Ogeul", "今日のオグル"),
        "my_quote_label" to arrayOf("나만의 오글", "My Ogeul", "わたしのオグル"),
        "act_save" to arrayOf("마음 서랍", "Save", "心の引き出し"),
        "act_saved" to arrayOf("담았어요", "Saved", "保存済み"),
        "act_copy" to arrayOf("복사", "Copy", "コピー"),
        "act_share" to arrayOf("공유 카드", "Share card", "シェアカード"),
        "copied" to arrayOf("글을 복사했어요. 어디든 붙여 넣어 보세요!", "Copied! Paste it anywhere.", "コピーしました。どこにでも貼ってね！"),
        "saved_toast" to arrayOf("마음 서랍에 쏙 담았어요 💖", "Tucked into your drawer 💖", "心の引き出しにしまいました 💖"),
        "unsaved_toast" to arrayOf("마음 서랍에서 꺼냈어요", "Removed from your drawer", "引き出しから取り出しました"),
        "share_preview_title" to arrayOf("SNS 공유 카드 미리보기", "Share card preview", "シェアカードのプレビュー"),
        "share_now" to arrayOf("공유하기", "Share", "シェアする"),
        "save_image" to arrayOf("이미지 저장", "Save image", "画像を保存"),
        "gallery_saved" to arrayOf("갤러리 '오글' 앨범에 저장했어요", "Saved to the 'Ogeul' album", "ギャラリーの「オグル」に保存しました"),
        "gallery_failed" to arrayOf("이 기기에서는 저장할 수 없어서 공유 창을 열게요", "Can't save on this device, opening share instead", "この端末では保存できないので共有を開きます"),
        "share_chooser" to arrayOf("공유하기", "Share", "シェア"),
        "share_title_today" to arrayOf("☀ 오늘의 오글", "☀ Today's Ogeul", "☀ 今日のオグル"),

        // 기분 체크
        "mood_title" to arrayOf("10초 기분 체크", "10-second mood check", "10秒きもちチェック"),
        "mood_question" to arrayOf("오늘 마음 날씨는 어때요?", "What's the weather in your heart today?", "今日の心のお天気は？"),
        "mood_happy" to arrayOf("설렘/행복", "Happy", "ときめき"),
        "mood_calm" to arrayOf("평온함", "Calm", "おだやか"),
        "mood_tired" to arrayOf("피곤함", "Tired", "おつかれ"),
        "mood_sad" to arrayOf("위로필요", "Need a hug", "なぐさめて"),
        "mood_fired" to arrayOf("의욕충만", "Fired up", "やる気満々"),
        "mood_note_hint" to arrayOf("한 줄로 남겨 볼까요? (50자)", "Leave a one-liner? (50 chars)", "ひとことどうぞ（50字）"),
        "mood_save" to arrayOf("기록하기", "Save", "記録する"),
        "mood_update" to arrayOf("고쳐 쓰기", "Update", "書き直す"),
        "mood_saved" to arrayOf("오늘의 마음이 기록됐어요 📝", "Today's mood is saved 📝", "今日の気持ちを記録しました 📝"),
        "mood_pick_first" to arrayOf("먼저 기분 이모지를 골라 주세요", "Pick a mood first", "まず気分を選んでね"),
        "morning_title" to arrayOf("좋은 아침! 오늘 기분은 어때요?", "Good morning! How are you feeling?", "おはよう！今日の気分は？"),
        "later" to arrayOf("나중에", "Later", "あとで"),

        // 해답서
        "ab_title" to arrayOf("🔮 오글 해답서", "🔮 Ogeul Book of Answers", "🔮 オグル答えの本"),
        "ab_badge_free" to arrayOf("✨ 오늘 무료 해답 %d회 남음", "✨ %d free answer(s) left today", "✨ 今日の無料回答 残り%d回"),
        "ab_badge_ad" to arrayOf("🎬 %d회차부터 광고 시청 후 열람", "🎬 From answer #%d, watch an ad to open", "🎬 %d回目から広告視聴で閲覧"),
        "ab_badge_ad_always" to arrayOf("🎬 광고 시청 후 열람", "🎬 Watch an ad to open", "🎬 広告視聴で閲覧"),
        "ab_prompt" to arrayOf(
            "눈을 감고 마음속 고민을 떠올린 뒤,\n아래 책을 꾹 눌러주세요.",
            "Close your eyes and think of your worry,\nthen press and hold the book below.",
            "目を閉じて悩みを思い浮かべたら、\n下の本を長押ししてね。",
        ),
        "ab_book_title" to arrayOf("오글\n해답서", "Book of\nAnswers", "答えの\n本"),
        "ab_too_short" to arrayOf("조금만 더 진심을 담아 꾹 눌러주세요!", "Hold a little longer, with all your heart!", "もう少し心をこめて長押ししてね！"),
        "ab_release" to arrayOf("이제 손을 떼 보세요 ✨", "Now let go ✨", "さあ、手を離して ✨"),
        "ab_flipping" to arrayOf("책장이 넘어가는 중…", "Pages are turning…", "ページをめくっています…"),
        "ab_result_title" to arrayOf("🔮 오글 처방전", "🔮 Ogeul prescription", "🔮 オグル処方箋"),
        "ab_share" to arrayOf("📸 처방전 이미지로 저장/공유", "📸 Save / share as image", "📸 画像で保存・シェア"),
        "ab_save" to arrayOf("💖 마음 서랍에 저장", "💖 Save to my drawer", "💖 心の引き出しに保存"),
        "ab_saved" to arrayOf("💖 마음 서랍에 저장됨 (누르면 빼기)", "💖 Saved (tap to remove)", "💖 保存済み（タップで外す）"),
        "ab_retry" to arrayOf("🔄 다른 고민 다시 묻기", "🔄 Ask about another worry", "🔄 別の悩みを聞いてみる"),
        "tone_action" to arrayOf("실행", "Action", "行動"),
        "tone_comfort" to arrayOf("위로", "Comfort", "なぐさめ"),
        "tone_playful" to arrayOf("오글", "Cheesy", "ほっこり"),
        "tone_relation" to arrayOf("관계", "People", "人間関係"),
        "ad_title" to arrayOf("🎬 보상형 광고", "🎬 Rewarded ad", "🎬 リワード広告"),
        "ad_intro" to arrayOf(
            "오늘의 무료 해답(%d회)을 다 사용했어요! 짧은 광고를 보고 다음 오글 해답을 받아보세요.",
            "You've used today's %d free answers! Watch a short ad to get your next Ogeul answer.",
            "今日の無料回答（%d回）を使い切りました！短い広告を見て次の答えを受け取ってね。",
        ),
        "ad_watch" to arrayOf("광고 보고 해답 받기", "Watch ad & get answer", "広告を見て答えをもらう"),
        "ad_loading" to arrayOf("광고를 불러오는 중…", "Loading the ad…", "広告を読み込み中…"),
        "ad_closed_toast" to arrayOf("광고를 끝까지 보셔야 오글 해답서가 열립니다!", "Watch the whole ad to open the book!", "広告を最後まで見ると答えの本が開きます！"),
        "ad_closed_info" to arrayOf("아쉽지만 해답 책장이 닫혔어요. 다시 도전해 볼까요?", "The book closed for now. Want to try again?", "残念、本が閉じちゃった。もう一度やってみる？"),
        "ad_fail_toast" to arrayOf("광고를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.", "Couldn't load the ad. Please try again soon.", "広告を読み込めませんでした。少ししてからもう一度。"),
        "ad_fail_info" to arrayOf("광고를 불러오지 못했어요. 인터넷 연결을 확인하고 다시 꾹 눌러 주세요.", "Couldn't load the ad. Check your connection and hold the book again.", "広告を読み込めませんでした。接続を確認してもう一度長押ししてね。"),
        "ad_picking" to arrayOf("오글 해답서가 당신을 위한 문장을 고르는 중...", "The book is choosing words just for you...", "答えの本があなたのための言葉を選んでいます..."),
        "mock_ad_title" to arrayOf("🎬 테스트 광고", "🎬 Test ad", "🎬 テスト広告"),
        "mock_ad_end" to arrayOf("광고 끝!", "Ad finished!", "広告終了！"),
        "mock_ad_done" to arrayOf("시청 완료 · 해답 열기", "Done · Open answer", "視聴完了・答えを開く"),
        "mock_ad_watching" to arrayOf("시청 중…", "Watching…", "視聴中…"),

        // 고백소
        "cf_title" to arrayOf("💌 오글 고백소", "💌 Ogeul Confession Booth", "💌 オグル告白所"),
        "cf_sub" to arrayOf(
            "가족·친구·나에게 낯간지러워 못 했던 말, 여기선 익명으로 살짝 꺼내 봐요.",
            "Words too cheesy to say to family, friends, or yourself? Say them here, anonymously.",
            "家族や友だち、自分に照れくさくて言えなかった言葉。ここでは匿名でそっと。",
        ),
        "cf_hint" to arrayOf("응원이나 다짐을 적어 주세요 (150자)", "Write some cheer or a promise (150 chars)", "応援や決意をどうぞ（150字）"),
        "cf_as" to arrayOf("닉네임: %s", "As: %s", "ニックネーム：%s"),
        "cf_reroll" to arrayOf("🎲 바꾸기", "🎲 Shuffle", "🎲 変える"),
        "cf_post" to arrayOf("병에 담아 띄우기", "Send in a bottle", "ボトルに入れて流す"),
        "cf_posted" to arrayOf(
            "당신의 진심이 병 속 편지처럼 등록되었어요. 공감을 많이 받으면 내일 누군가의 아침 알람으로 배달됩니다!",
            "Your words are afloat like a message in a bottle. If they get lots of love, they'll be delivered as someone's morning alarm tomorrow!",
            "あなたの真心がボトルメールのように届けられました。共感が集まれば、明日だれかの朝のアラームで届きます！",
        ),
        "cf_banned" to arrayOf("앗, 상처 주는 단어가 있어요. 따뜻한 말로 다시 써 볼까요?", "Oops, there's a hurtful word. Try warmer words?", "あっ、傷つける言葉があります。やさしい言葉で書き直そう？"),
        "cf_empty" to arrayOf("한 글자라도 적어 주세요 :)", "Write at least a little something :)", "ひとことでも書いてね :)"),
        "react_0" to arrayOf("😳 오글거리지만 좋네요", "😳 Cheesy but nice", "😳 照れるけどいいね"),
        "react_1" to arrayOf("💘 오늘 딱 필요했어요", "💘 Needed this today", "💘 今日ちょうど必要だった"),
        "react_2" to arrayOf("💪 힘이 나요", "💪 Gives me strength", "💪 元気が出る"),
        "cf_hide" to arrayOf("이 글 숨기기", "Hide this post", "この投稿を非表示"),
        "cf_report" to arrayOf("신고하기", "Report", "通報する"),
        "cf_hidden_toast" to arrayOf("글을 숨겼어요", "Post hidden", "非表示にしました"),
        "cf_reported_toast" to arrayOf("신고가 접수됐어요. 따뜻한 고백소를 지켜 주셔서 고마워요.", "Reported. Thanks for keeping this place warm.", "通報を受け付けました。あたたかい場所を守ってくれてありがとう。"),
        "cf_mine" to arrayOf("내 글", "Mine", "自分の投稿"),
        "cf_just_now" to arrayOf("방금", "just now", "たった今"),
        "cf_min_ago" to arrayOf("%d분 전", "%dm ago", "%d分前"),
        "cf_hour_ago" to arrayOf("%d시간 전", "%dh ago", "%d時間前"),
        "cf_day_ago" to arrayOf("%d일 전", "%dd ago", "%d日前"),
        "cf_local_note" to arrayOf(
            "지금은 이 기기 안에서만 보이는 체험판 고백소예요.",
            "For now, this booth is a preview that lives only on this device.",
            "今はこの端末の中だけで見られる体験版です。",
        ),
        "cf_unhide" to arrayOf("숨긴 글 %d개 다시 보기", "Show %d hidden post(s)", "非表示の投稿%d件を表示"),

        // 내 서재
        "lib_title" to arrayOf("📚 내 서재", "📚 My Library", "📚 わたしの本棚"),
        "lib_alarm" to arrayOf("알람", "Alarms", "アラーム"),
        "lib_calendar" to arrayOf("감정 캘린더", "Mood calendar", "きもちカレンダー"),
        "lib_drawer" to arrayOf("마음 서랍", "Drawer", "心の引き出し"),
        "lib_my" to arrayOf("나만의 문장", "My quotes", "わたしの言葉"),
        "lib_widget" to arrayOf("위젯", "Widget", "ウィジェット"),
        "lib_settings" to arrayOf("설정", "Settings", "設定"),

        // 알람
        "al_header" to arrayOf("⏰ 오글 알람", "⏰ Ogeul alarms", "⏰ オグルアラーム"),
        "al_sub" to arrayOf("일어나면 오늘의 글이 함께해요", "Today's words greet you when you wake", "起きたら今日の言葉がお出迎え"),
        "al_next" to arrayOf("다음 알람: %s 후", "Next alarm in %s", "次のアラームまで %s"),
        "al_hm" to arrayOf("%d시간 %d분", "%dh %dm", "%d時間%d分"),
        "al_m" to arrayOf("%d분", "%dm", "%d分"),
        "al_add" to arrayOf("알람 추가", "Add alarm", "アラームを追加"),
        "al_new" to arrayOf("새 알람", "New alarm", "新しいアラーム"),
        "al_edit" to arrayOf("알람 수정", "Edit alarm", "アラームを編集"),
        "al_label" to arrayOf("라벨", "Label", "ラベル"),
        "al_sound_ring" to arrayOf("🔔 알람음", "🔔 Sound", "🔔 アラーム音"),
        "al_sound_vibe" to arrayOf("📳 진동만", "📳 Vibrate only", "📳 バイブのみ"),
        "al_once" to arrayOf("한 번만 울려요", "Rings once", "一回だけ"),
        "al_daily" to arrayOf("매일", "Every day", "毎日"),
        "al_weekdays" to arrayOf("평일마다", "Weekdays", "平日"),
        "al_weekend" to arrayOf("주말마다", "Weekends", "週末"),
        "al_days" to arrayOf("%s 반복", "Every %s", "%s に繰り返し"),
        "al_empty" to arrayOf("아직 알람이 없어요. 내일 아침을 예약해 볼까요?", "No alarms yet. Book tomorrow morning?", "まだアラームがありません。明日の朝を予約しよう？"),
        "al_fullscreen" to arrayOf(
            "잠금화면에 알람 화면을 띄우려면 여기를 눌러 '전체 화면 알림'을 허용해 주세요",
            "Tap here to allow full-screen alerts so the alarm shows on your lock screen",
            "ロック画面にアラームを表示するには、ここから全画面通知を許可してね",
        ),
        "day_1" to arrayOf("월", "Mo", "月"),
        "day_2" to arrayOf("화", "Tu", "火"),
        "day_3" to arrayOf("수", "We", "水"),
        "day_4" to arrayOf("목", "Th", "木"),
        "day_5" to arrayOf("금", "Fr", "金"),
        "day_6" to arrayOf("토", "Sa", "土"),
        "day_7" to arrayOf("일", "Su", "日"),

        // 알람 울림
        "ring_title" to arrayOf("☀️ 좋은 아침이에요", "☀️ Good morning", "☀️ おはようございます"),
        "ring_today" to arrayOf("오늘의 문장", "Today's words", "今日の言葉"),
        "ring_hold" to arrayOf("2초 꾹 눌러 오늘의 문장 마음에 새기기", "Hold 2s to keep today's words in your heart", "2秒長押しで今日の言葉を心に刻む"),
        "ring_holding" to arrayOf("마음에 새기는 중…", "Keeping it in your heart…", "心に刻んでいます…"),
        "ring_snooze" to arrayOf("%d분만 더 잘래요", "%d more minutes, please", "あと%d分だけ"),
        "ring_preview" to arrayOf("미리보기 · 소리 없이 보여 드려요", "Preview · no sound", "プレビュー・音なし"),
        "notif_dismiss" to arrayOf("일어났어요", "I'm up", "起きた"),
        "notif_snooze" to arrayOf("%d분 뒤 다시", "Snooze %dm", "%d分後に再通知"),
        "notif_daily_title" to arrayOf("☀ 오늘의 오글", "☀ Today's Ogeul", "☀ 今日のオグル"),
        "channel_alarm" to arrayOf("기상 알람", "Wake-up alarm", "目覚ましアラーム"),

        // 감정 캘린더
        "cal_pattern" to arrayOf("yyyy년 M월", "MMMM yyyy", "yyyy年M月"),
        "cal_day_pattern" to arrayOf("M월 d일 EEEE", "EEEE, MMM d", "M月d日 EEEE"),
        "cal_empty_day" to arrayOf("이날은 기록이 없어요", "No record for this day", "この日の記録はありません"),
        "cal_quote" to arrayOf("그날의 글", "That day's words", "その日の言葉"),
        "cal_stats" to arrayOf("이달의 마음 날씨", "This month's mood weather", "今月の心のお天気"),
        "cal_stats_none" to arrayOf("이번 달 기록이 아직 없어요", "No records this month yet", "今月の記録はまだありません"),
        "cal_top" to arrayOf("이번 달엔 '%s' 마음이 가장 많았어요", "Most often this month: '%s'", "今月いちばん多かったのは「%s」"),
        "cal_days" to arrayOf("%d일", "%d days", "%d日"),
        "cal_sample" to arrayOf("샘플", "sample", "サンプル"),

        // 마음 서랍
        "dr_empty" to arrayOf("아직 비어 있어요. 마음에 드는 글을 💖 담아 보세요.", "Empty for now. Save words you love 💖", "まだ空っぽ。好きな言葉を💖保存してね。"),
        "dr_quote" to arrayOf("오늘의 글", "Today's words", "今日の言葉"),
        "dr_answer" to arrayOf("해답서", "Answer", "答えの本"),
        "dr_custom" to arrayOf("나만의 문장", "My quote", "わたしの言葉"),
        "dr_count" to arrayOf("담긴 글 %d개", "%d saved", "保存 %d件"),

        // 나만의 문장
        "my_header" to arrayOf("✍️ 나만의 오글 문장 덱", "✍️ My Ogeul deck", "✍️ わたしのオグル言葉デッキ"),
        "my_sub" to arrayOf("직접 적은 문장이 홈의 오늘의 글과 번갈아 나와요.", "Your own lines rotate with today's words on Home.", "書いた言葉はホームで今日の言葉と交互に表示されます。"),
        "my_text_hint" to arrayOf("문장", "Your line", "言葉"),
        "my_author_hint" to arrayOf("출처 (선택)", "Source (optional)", "出典（任意）"),
        "my_add" to arrayOf("덱에 추가", "Add to deck", "デッキに追加"),
        "my_added" to arrayOf("덱에 추가했어요. 홈에서 만나요!", "Added! See it on Home.", "追加しました。ホームで会おうね！"),
        "my_empty" to arrayOf("아직 문장이 없어요. 나를 웃게 하는 한 줄을 적어 보세요.", "No lines yet. Write one that makes you smile.", "まだありません。自分を笑顔にする一行を書いてみて。"),
        "my_me" to arrayOf("나", "Me", "わたし"),

        // 위젯
        "wg_header" to arrayOf("📱 위젯 미리보기", "📱 Widget preview", "📱 ウィジェットのプレビュー"),
        "wg_sub" to arrayOf("내 배경화면 위에 '오늘의 오글'이 이렇게 보여요.", "Here's how Today's Ogeul looks on your wallpaper.", "壁紙の上で「今日のオグル」はこう見えます。"),
        "wg_theme" to arrayOf("색 테마", "Color theme", "カラーテーマ"),
        "wg_font" to arrayOf("글꼴", "Font", "フォント"),
        "wg_serif" to arrayOf("명조", "Serif", "明朝"),
        "wg_sans" to arrayOf("고딕", "Sans", "ゴシック"),
        "wg_note" to arrayOf("실제 홈 화면 위젯은 다음 업데이트에서 이 테마 그대로 추가될 예정이에요.", "A real home-screen widget with this theme is coming in a future update.", "このテーマのままのホーム画面ウィジェットは次回アップデートで追加予定です。"),

        // 설정
        "st_language" to arrayOf("🌐 언어 선택 (Language)", "🌐 Language", "🌐 言語 (Language)"),
        "st_daily" to arrayOf("매일 글 알림", "Daily words notification", "毎日の言葉の通知"),
        "st_daily_sub" to arrayOf("정한 시간에 오늘의 글을 살짝 보내드려요", "We'll gently send today's words at your time", "決めた時間に今日の言葉をそっと届けます"),
        "st_time" to arrayOf("알림 시간", "Notification time", "通知時間"),
        "st_quotes" to arrayOf("글 %d개", "%d quotes", "言葉 %d件"),
        "st_quotes_sub" to arrayOf("한국어 글은 매일 자동으로 새로 받아와요", "Korean quotes update automatically every day", "韓国語の言葉は毎日自動で更新されます"),
        "st_sync" to arrayOf("지금 받기", "Update now", "今すぐ更新"),
        "st_syncing" to arrayOf("받는 중…", "Updating…", "更新中…"),
        "st_sync_new" to arrayOf("새 글 %d개를 받았어요", "Got %d new quotes", "新しい言葉を%d件受け取りました"),
        "st_sync_same" to arrayOf("이미 최신 목록이에요", "Already up to date", "すでに最新です"),
        "st_samples" to arrayOf("샘플 감정 기록 지우기", "Clear sample mood records", "サンプルの記録を消す"),
        "st_samples_done" to arrayOf("샘플 기록을 지웠어요", "Sample records cleared", "サンプル記録を消しました"),
        "st_about" to arrayOf("오글 %s", "Ogeul %s", "オグル %s"),
    )
}

/** 현재 언어로 문구를 가져옵니다. Compose 안에서 부르면 언어가 바뀔 때 화면이 자동으로 다시 그려집니다. */
fun t(key: String, vararg args: Any): String = I18n.get(AppStore.locale, key, *args)
