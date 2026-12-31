import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing is read from keystore.properties (git-ignored) or from SPIDER_* environment
// variables (used by CI). Nothing secret is stored in the repository. When no key is configured,
// builds fall back to Android's default debug key, so anyone can still build and run the app.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun signingValue(prop: String, env: String): String? =
    (keystoreProps.getProperty(prop) ?: System.getenv(env))?.takeIf { it.isNotBlank() }

val spiderStoreFile = signingValue("storeFile", "SPIDER_KEYSTORE_FILE")
val spiderStorePassword = signingValue("storePassword", "SPIDER_STORE_PASSWORD")
val spiderKeyAlias = signingValue("keyAlias", "SPIDER_KEY_ALIAS")
val spiderKeyPassword = signingValue("keyPassword", "SPIDER_KEY_PASSWORD")
val hasSpiderSigning = spiderStoreFile != null && spiderStorePassword != null &&
    spiderKeyAlias != null && spiderKeyPassword != null

android {
    namespace = "com.spider.browser"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.spider.browser"
        minSdk = 26
        targetSdk = 35
        versionCode = 7
        versionName = "3.1.0"
        // Strip ~70 unused library locales (Spider translates all 36 app languages on-device via MLKit).
        resourceConfigurations += listOf("en")
        // Lean 64-bit ARM64-only build (drops 32-bit armeabi-v7a & x86 native libs for maximum size reduction).
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
        vectorDrawables.useSupportLibrary = true
        manifestPlaceholders["appLabel"] = "Spider Browser"
    }

    // Disabled ABI splits: produces one single universal spider-browser.apk for GitHub Releases & Orion Store.
    splits {
        abi {
            isEnable = false
        }
    }

    // Use one fixed signing key for every official build (v1 + v2 + v3). An APK that is unsigned, or
    // signed with v1 only, is rejected as "package invalid" on Android 11+, and the in-app updater only
    // works when new builds are signed with the same key as the installed app.
    signingConfigs {
        if (hasSpiderSigning) {
            create("spider") {
                storeFile = rootProject.file(spiderStoreFile!!)
                storePassword = spiderStorePassword
                keyAlias = spiderKeyAlias
                keyPassword = spiderKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }
    val buildSigning = if (hasSpiderSigning) signingConfigs.getByName("spider") else signingConfigs.getByName("debug")
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            signingConfig = buildSigning
            manifestPlaceholders["appLabel"] = "spider debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isCrunchPngs = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = buildSigning
        }
    }
    
    // Output a single fixed-name release APK: spider-browser.apk
    applicationVariants.all {
        if (buildType.name == "release") {
            outputs.all {
                val outputImpl = this as com.android.build.gradle.internal.api.ApkVariantOutputImpl
                outputImpl.outputFileName = "spider-browser.apk"
            }
        }
    }

    // A lint finding must never stop the APK from being produced.
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    buildFeatures {
        compose = true
        buildConfig = false
        resValues = false
        aidl = false
        renderScript = false
        shaders = false
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Omit Google Play encrypted dependency signing block from APK
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}",
            "/META-INF/DEPENDENCIES",
            "/META-INF/INDEX.LIST",
            "/META-INF/CHANGES*",
            "/META-INF/*.kotlin_module",
            "/META-INF/*.{DSA,RSA,SF,txt,md}",
            "/META-INF/MANIFEST.MF.old",
            "/META-INF/web-fragment.xml",
            "/META-INF/eclipse.inf",
            "/META-INF/spring.*",
            "/META-INF/versions/**",
            "/META-INF/maven/**",
            "/META-INF/proguard/**",
            "/META-INF/licenses/**",
            "/META-INF/native/**",
            "/META-INF/native-image/**",
            "/META-INF/androidx.*",
            "/META-INF/com.android.tools/**",
            "/META-INF/com/android/**",
            "/META-INF/com/google/**",
            "/META-INF/com.google.*",
            "/META-INF/com.google.*/**",
            "/META-INF/kotlin-project-structure-metadata.json",
            "/META-INF/services/javax.**",
            "/META-INF/services/org.apache.**",
            "/META-INF/services/org.slf4j.**",
            "/META-INF/services/org.jetbrains.**",
            "/META-INF/services/com.fasterxml.**",
            "/META-INF/services/com.sun.**",
            "/META-INF/services/com.google.**",
            "/META-INF/services/reactor.**",
            "/META-INF/services/io.grpc.**",
            "/META-INF/services/kotlin.reflect.**",
            "/META-INF/services/kotlinx.coroutines.CoroutineExceptionHandler",
            "**/README*",
            "**/LICENSE*",
            "**/NOTICE*",
            "**/*.version",
            "**/*.proto",
            "**/*.kotlin_builtins",
            "**/.DS_Store",
            "**/desktop.ini",
            "**/attach_hotspot_windows.dll",
            "DebugProbesKt.bin",
            "kotlin-tooling-metadata.json",
            "androidsupportmultidexversion.txt",
            "kotlin/**/*.kotlin_metadata",
            "kotlin/{annotation,collections,coroutines,internal,jvm,ranges,reflect}/**",
            "jsr305_annotations/**",
            "error_prone/**",
            "third_party/**",
            "google/{protobuf,api}/**",
            "com/google/{protobuf,errorprone,auto}/**",
            "org/jetbrains/annotations/**",
            "javax/annotation/**",
            "okhttp3/internal/publicsuffix/publicsuffixes.gz",
            "mozilla/public-suffix-list.txt",
            "{play-services,firebase,transport,vision,ads,language-id,mlkit,protolite}-*.properties",
            "{common,translate}.properties",
            "assets/dexopt/**",
            "assets/mlkit_barcode_models/**",
            "org/apache/commons/compress/compressors/**",
            "org/apache/commons/compress/archivers/{tar,sevenz,cpio,ar,arj,dump,jar}/**",
            "org/apache/commons/compress/{harmony,changes}/**"
        )
        // Compress DEX inside APK (cuts ~2-4 MB off spider-browser.apk with zero runtime penalty).
        dex {
            useLegacyPackaging = true
        }
        // The engine runs bundled executables from the native lib dir, so the libs must be
        // extracted to disk instead of being mmapped from the APK.
        jniLibs {
            useLegacyPackaging = true
            pickFirsts += "**/libpython.zip.so"
            excludes += setOf("**/x86/**", "**/x86_64/**", "**/armeabi-v7a/**", "**/armeabi/**")
        }
    }
}

android.testOptions.unitTests {
    isIncludeAndroidResources = true
    all {
        it.maxHeapSize = "3g"
        // Spider WebView's core for this computer: spiderwebview/build.sh host
        it.jvmArgs("-Djava.library.path=" + rootProject.file("build/host").path)
        it.systemProperty("lists", System.getProperty("lists") ?: "")
        System.getProperty("robolectric.dependency.dir")?.let { dir ->
            it.systemProperty("robolectric.offline", "true")
            it.systemProperty("robolectric.dependency.dir", dir)
        }
        it.systemProperty("pages", System.getProperty("pages") ?: "")
        it.systemProperty("shots", System.getProperty("shots") ?: "")
        it.systemProperty("media", System.getProperty("media") ?: "")
        it.testLogging { showStandardStreams = true; exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-Xno-param-assertions",
            "-Xno-call-assertions",
            "-Xno-receiver-assertions"
        )
    }
}

composeCompiler {
    includeSourceInformation.set(false)
    includeTraceMarkers.set(false)
}

configurations.all {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk7")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk8")
    exclude(group = "com.google.guava", module = "listenablefuture")
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.browser:browser:1.8.0")
    implementation("androidx.webkit:webkit:1.13.0")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.window:window:1.3.0")
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.3.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.3.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Universal downloader engine (yt-dlp + Python), used internally. Our own files stand in for three of its parts:
    // res/raw/ytdlp (the newest yt-dlp), libpython.zip.so (trimmed, tools/trim-python.sh) and, instead of the
    // library's 35 MB ffmpeg package, libffmpeg.so + libffprobe.so (tools/build-ffmpeg.sh).
    implementation("io.github.junkfood02.youtubedl-android:library:0.18.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    // App language: on-device translation of the menus and messages (language packs are downloaded once)
    implementation("com.google.mlkit:translate:17.0.3")

    // Runs the core on the build machine (see SpiderCoreTest).
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}
