# Spider Browser

An Android browser with the features of [Aurex Browser](https://github.com/aman-nitb-cse/Aurex-Browser), running on its own web view: **Spider WebView**.

- **Interface** (start page, bar, search, tabs, page settings, share, privacy report): written in [Blood](https://github.com/anomalyco/blood) after the "Liquid Glass" design. Blood keeps the state, lays out every screen and decides what a touch does; a small Kotlin painter puts that picture on the screen and does the live glass blur.
- **Features** (ad blocker, downloads, video screen, file viewers, passwords, settings, history): from Aurex Browser by AMAN, renamed, adapted and restyled, in Kotlin. GPL-3.0.
- **Spider WebView**: a small core written in Blood that decides what a page may load, on top of the web engine that is already on the phone (Android System WebView, which is Chromium). No engine is shipped in the APK.

## Spider WebView

The core is `spiderwebview/`, about 0.9 MB for a phone with the interface in it. It is handed every request a page makes and answers with blocked, allowed or unknown, from about 100,000 filter rules. It also holds the lists of ad and dangerous hosts, makes the styles that hide ad boxes, and removes tracking parameters from links. The phone's engine loads, runs and paints the pages.

| Where | Job |
|---|---|
| `spiderwebview/filters.blood` | Reads EasyList and uBlock Origin rules and host lists |
| `spiderwebview/requests.blood` | Judges one request |
| `spiderwebview/pages.blood` | Page styles and clean links |
| `spiderwebview/ui_state.blood` | What the interface knows, and what taps and events change |
| `spiderwebview/ui_screens.blood`, `ui_scene.blood` | Every screen, and the picture format it is handed over in |
| `spiderwebview/ui_look.blood`, `ui_words.blood` | Colours, icons, and how addresses are read and suggested |
| `app/.../BloodPainter.kt`, `BloodUi.kt`, `Walls.kt` | Paint that picture and the backgrounds; pass events to Blood |
| `spiderwebview/exports.blood`, `ui_exports.blood` | The functions the app calls |
| `spiderwebview/bridge/jni.c` | Passes Java calls to them |
| `app/.../engine/SpiderCore.kt` | The core as a Kotlin class |
| `app/.../engine/WebView.java`, `SystemPage.kt` | The view: the core and the phone's engine together |
| `app/.../engine/MicrophoneWatch.kt`, `MicrophoneService.kt` | Keep calls alive while the app is in the background |

`app/src/main/java/com/spider/browser/engine` has the same classes as `android.webkit`, so the rest of the browser uses it like a WebView.

## Limits

- Android System WebView must be on the phone and up to date. It is on nearly all of them; phones without Google apps can have an old one.
- Filter rules with a regular expression that Blood's `regex` package cannot read (look-ahead, for example) are skipped.
- Aurex's stand-alone media library is left out; there is no second app icon and the app does not open videos from other apps.
- arm64 phones with Android 8.0 or newer only.

## Build

Needs JDK 17, Android SDK 35, an Android NDK (r26c was used) and Blood 0.0.28.

1. `ANDROID_NDK_HOME=<ndk> spiderwebview/build.sh phone` puts the core in `app/src/main/jniLibs/arm64-v8a`.
2. `tools/build-ffmpeg.sh` and `tools/trim-python.sh` make the small `libffmpeg.so`, `libffprobe.so` and `libpython.zip.so` in the same folder. They are only needed again for a new version of FFmpeg or of the youtubedl-android library.
3. `gradle :app:assembleRelease`

GitHub builds the signed APK on every push to the `spider-browser` branch (`.github/workflows/build.yml`); it is under the run's artifacts.

Tests: `blood test` in `spiderwebview`, and `spiderwebview/build.sh host` followed by `gradle :app:testDebugUnitTest`.

## License

GNU GPL v3.0, see [LICENSE](LICENSE). Also uses yt-dlp, youtubedl-android, FFmpeg, AndroidX Media3 and OkHttp. Blood is MIT licensed.
