plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.dongheon.dailyquote"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dongheon.dailyquote"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "2.1"

        val admobAppId = providers.gradleProperty("ogeul.admob.appId").get()
        val admobRewardedId = providers.gradleProperty("ogeul.admob.rewardedId").get()
        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobRewardedId\"")
    }

    // 구글 플레이 업로드 키. CI에서는 GitHub Secrets로 받은 값이 환경 변수로 들어옵니다.
    // 키가 없으면(예: 외부 PR, 로컬 빌드) 예전처럼 디버그 키로 서명합니다.
    val uploadKeystore = System.getenv("OGEUL_UPLOAD_KEYSTORE_FILE")?.let { file(it) }?.takeIf { it.exists() }
    signingConfigs {
        if (uploadKeystore != null) {
            create("upload") {
                storeFile = uploadKeystore
                storePassword = System.getenv("OGEUL_UPLOAD_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("OGEUL_UPLOAD_KEY_ALIAS")
                keyPassword = System.getenv("OGEUL_UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (uploadKeystore != null) signingConfigs.getByName("upload")
            else signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // 저장소의 quotes/quotes.json을 앱에 기본 글 목록으로 함께 넣습니다.
    sourceSets["main"].assets.srcDir(rootProject.file("quotes"))
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
