import java.io.File
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * versionCode 与版本号对齐：`major*10000 + minor*100 + patch`，每段各占两位十进制
 * （所以 minor / patch 必须 ≤ 99，否则会挤进高一段的位置）。
 *
 * 这么写的好处是「版本号的先后顺序」永远等于「数字的大小顺序」，Android 判断
 * 升级 / 降级不会出错，而且从 versionCode 能直接读出是哪个版本。
 *
 * 写成函数而不是一行字面量，是为了避开 lint 的 `AccidentalOctal`——
 * 表达式以 `0 *` 开头时它会把那个 0 当成八进制前缀。
 */
fun tallyVersionCode(major: Int, minor: Int, patch: Int): Int = major * 10000 + minor * 100 + patch

/**
 * 正式签名只读本机私有配置，仓库里不再携带任何 keystore：
 * - `local.properties` 的 `tally.release.*` 四项；
 * - 或同名环境变量（点换成下划线并大写，如 `TALLY_RELEASE_KEYSTORE`）。
 *
 * 配置了私钥时 debug/release 共用它，方便本机两个变体互相覆盖；没配置时 debug 走 AGP
 * 默认调试钥匙、release 产出 unsigned APK。CI 不持有正式私钥，因此不会产出可发布的签名包。
 */
val tallyLocalProps = Properties().apply {
    val propsFile = rootProject.file("local.properties")
    if (propsFile.exists()) propsFile.inputStream().use { load(it) }
}

fun tallySigningProp(key: String): String? =
    tallyLocalProps.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: System.getenv(key.uppercase().replace('.', '_'))?.takeIf { it.isNotBlank() }

val tallyReleaseKeystore: File? = tallySigningProp("tally.release.keystore")?.let { path ->
    file(path).also {
        if (!it.exists()) {
            error("找不到私有签名文件 $path；请检查 local.properties 的 tally.release.keystore")
        }
    }
}
val tallyReleaseStorePassword = tallySigningProp("tally.release.storePassword")
val tallyReleaseKeyAlias = tallySigningProp("tally.release.keyAlias")
val tallyReleaseKeyPassword = tallySigningProp("tally.release.keyPassword")

if (tallyReleaseKeystore != null) {
    require(!tallyReleaseStorePassword.isNullOrBlank()) {
        "已配置 tally.release.keystore，但缺少 tally.release.storePassword"
    }
    require(!tallyReleaseKeyAlias.isNullOrBlank()) {
        "已配置 tally.release.keystore，但缺少 tally.release.keyAlias"
    }
    require(!tallyReleaseKeyPassword.isNullOrBlank()) {
        "已配置 tally.release.keystore，但缺少 tally.release.keyPassword"
    }
}

plugins {
    id("com.android.application")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "io.github.guohangbk.tally"
    compileSdk = 37
    compileSdkMinor = 0

    signingConfigs {
        if (tallyReleaseKeystore != null) {
            create("tallyRelease") {
                storeFile = tallyReleaseKeystore
                storePassword = tallyReleaseStorePassword
                keyAlias = tallyReleaseKeyAlias
                keyPassword = tallyReleaseKeyPassword
            }
        }
    }

    defaultConfig {
        applicationId = "io.github.guohangbk.tally"
        minSdk = 28
        targetSdk = 37
        // 0.2.0 → 200。已发布的 0.1.0 是 versionCode 1、0.1.1 是 101、
        // 0.1.2 是 102、0.1.3 是 103、0.1.4 是 104、0.1.5 是 105、0.1.6 是 106、0.1.7 是 107、
        // 0.1.8 是 108、0.1.9 是 109（0.1.0 当年没走公式，属历史事实，不再改）。
        versionCode = tallyVersionCode(major = 0, minor = 3, patch = 0)
        versionName = "0.3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // 库瘦身：ML Kit 等依赖默认带多套 ABI 的 .so，真机只保留 arm64-v8a
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    /**
     * 同一套代码，两条发布线：
     * - `free`：公仓源码与 GitHub Release 用的免费版；
     * - `pro`：只在私仓存在，站点与付费包用。
     *
     * 公仓同步时不会带 `src/pro/`，所以公开仓库里根本不会声明 `pro` 变体，
     * `:tally-app:build` 仍然只构建免费版；私仓则两个变体都构建。
     */
    flavorDimensions += "edition"
    productFlavors {
        create("free") {
            dimension = "edition"
        }
        if (file("src/pro").exists()) {
            create("pro") {
                dimension = "edition"
            }
        }
    }

    buildTypes {
        debug {
            if (tallyReleaseKeystore != null) {
                signingConfig = signingConfigs.getByName("tallyRelease")
            }
        }
        release {
            isMinifyEnabled = false
            if (tallyReleaseKeystore != null) {
                signingConfig = signingConfigs.getByName("tallyRelease")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.activity:activity-ktx:1.9.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // M6-00：小莉自写薄客户端的协议层与端侧 OCR，不引入任何 AI 框架。
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation("com.google.mlkit:text-recognition-chinese:16.0.1")
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    debugImplementation("androidx.compose.ui:ui-tooling")

    // 纯 JVM 单测：JUnit 5 + org.json 的可运行实现。
    // 断言只用 kotlin.test，不引 mock 框架——数据层测试靠内存 fixture，不靠打桩。
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.json:json:20240303")
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("failed", "skipped")
        showStandardStreams = false
    }
}

