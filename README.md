# 오늘의 글귀 (Daily Quote)

매일 좋은 글귀를 하나씩 보여주는 안드로이드 앱입니다.

- **오늘의 글귀**: 날짜마다 정해진 글귀가 첫 화면에 나옵니다. "다른 글귀" 버튼으로 다른 글귀도 볼 수 있어요.
- **매일 알림**: 설정한 시간(기본 오전 8시)에 오늘의 글귀를 알림으로 보내 줍니다.
- **즐겨찾기 / 공유**: ♥로 모아 두고, 카카오톡 등으로 공유할 수 있어요.

## APK 받기
`main` 브랜치에 올릴 때마다 GitHub Actions가 APK를 빌드합니다.
저장소 **Actions → Build APK → 최근 실행 → Artifacts → daily-quote-apk** 에서 받을 수 있어요.

## 글귀 추가하기
`app/src/main/java/com/dongheon/dailyquote/Quotes.kt`의 목록 끝에 `"글귀" to "출처",` 한 줄을 추가하면 됩니다.

## 직접 빌드
Android Studio로 이 폴더를 열고 실행하거나, `./gradlew assembleRelease`.
