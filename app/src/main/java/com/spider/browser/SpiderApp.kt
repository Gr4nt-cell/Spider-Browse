package com.spider.browser

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper

/** App-scoped services shared by the browser UI, PlayerActivity and DownloadService. */
class SpiderApp : Application() {
    lateinit var downloads: DownloadManager
        private set

    /** The phone's language can change while the app lives: "Auto" (app and website language) follows it. */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        AppLang.onSystemLocaleChanged()
    }

    override fun onCreate() {
        StartupTimer.markAppStart()
        super.onCreate()
        PerfTier.init(this)
        NotifIsland.init(this)
        AppLog.init(this)
        AppLang.init(this)   // app language + website language (Lang.kt)
        AppLang.onReady = {
            // notifications are not Compose: redraw them once the language / its translations are ready
            runCatching { DownloadService.update(this, DownloadManager.current?.items?.toList().orEmpty()) }
            runCatching { BrowserMediaService.live?.refresh() }
        }
        Haptics.init(this)
        VideoDl.load(this)
        downloads = DownloadManager(this)
        // Warm the shared AdBlocker off the UI thread immediately so EasyList/hosts are ready before first navigation!
        AdBlocker.shared(this)
        // Offload cold-start disk house-keeping (stale cookie cleanup + .nomedia sync) + boot DNS prewarm off UI thread.
        Thread({
            // Versions before 2.0 kept another engine's sign-ins and cache here; nothing reads them any more.
            java.io.File(filesDir, "obscura").deleteRecursively()
            java.io.File(cacheDir, "obscura").deleteRecursively()
            val spBoot = getSharedPreferences("liquid", MODE_PRIVATE)
            if (NetworkAdvisor.isOnline(this)) {
                val engIdx = spBoot.getInt("engine", 0)
                val engHost = when (engIdx) {
                    1 -> "duckduckgo.com"
                    2 -> "www.bing.com"
                    3 -> "search.brave.com"
                    4 -> "search.yahoo.com"
                    else -> "www.google.com"
                }
                SpiderDns.prewarm(engHost)
                SpiderDns.prewarm("m.youtube.com")
                SpiderDns.prewarm("i.ytimg.com")
                SpiderDns.prewarm("image.tmdb.org")
                SpiderDns.prewarm("blogger.googleusercontent.com")
                SpiderDns.prewarm("m.media-amazon.com")
            }
            runCatching { cacheDir.listFiles { f -> f.name.startsWith("ytdlp_cookies_") }?.forEach { it.delete() } }
            runCatching { CacheManager.autoTrimIfNeeded(this) }
            runCatching { MediaVisibility.sync(this) }
            runCatching { VideoVault.clearShareCache(this) }
            runCatching { PlayerStore.dropOldHistory(this) }
            runCatching { Favicons.cleanLegacyCaches(this) }
        }, "spider-boot-io").apply { isDaemon = true; start() }
        // Tier-aware cold-start warmup:
        //  - LOW-end phones: skip eager warmup completely (yt-dlp unpacks on-demand when a video is downloaded).
        //  - BALANCED: defer 4s so startup & first page render stay silky smooth.
        //  - HIGH: defer 800ms to avoid competing with Frame 1 UI draw.
        if (VideoDl.enabled && !PerfTier.low) {
            val delayMs = if (PerfTier.balanced) 4_500L else 1_200L
            Handler(Looper.getMainLooper()).postDelayed({
                val netAware = getSharedPreferences("liquid", MODE_PRIVATE).getBoolean("networkAware", true)
                if (VideoDl.enabled && !PerfTier.low && NetworkAdvisor.shouldPrefetch(this, netAware)) {
                    YtDlpEngine.warmUpAsync(this)
                }
            }, delayMs)
        }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        val aggressive = level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_MODERATE ||
            level == ComponentCallbacks2.TRIM_MEMORY_COMPLETE
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN || aggressive) {
            GlassBackdrop.trimAll()
            if (aggressive) StartWallpaper.trim()
            Favicons.trim(aggressive)
            PlayerStore.trimCaches(aggressive)
            YtDlpEngine.trimCache(aggressive)
            SearchSuggestions.trim(aggressive)
            SpiderHttp.trim(); OkHttpStreamDataSource.trim()
            DownloadManager.trimSockets()
            BrowserState.onMemoryPressure(aggressive)
        }
    }

    @Suppress("DEPRECATION")
    override fun onLowMemory() {
        super.onLowMemory()
        GlassBackdrop.trimAll()
        StartWallpaper.trim()
        Favicons.trim(aggressive = true)
        PlayerStore.trimCaches(aggressive = true)
        YtDlpEngine.trimCache(aggressive = true)
        SearchSuggestions.trim(aggressive = true)
        SpiderHttp.trim(); OkHttpStreamDataSource.trim()
        DownloadManager.trimSockets()
        BrowserState.onMemoryPressure(aggressive = true)
    }
}
