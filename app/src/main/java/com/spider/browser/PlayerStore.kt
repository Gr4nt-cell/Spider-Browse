package com.spider.browser

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.util.Locale

/** Small pictures of online videos, shown while one plays in the floating window. */
internal object MediaThumbCache {
    private fun maxThumbBytes(): Int = when (PerfTier.tier) {
        PerfTier.TIER_LOW -> 4 * 1024 * 1024
        PerfTier.TIER_BALANCED -> 9 * 1024 * 1024
        else -> 14 * 1024 * 1024
    }

    private val cache: LruCache<String, Bitmap> by lazy {
        object : LruCache<String, Bitmap>(maxThumbBytes()) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
        }
    }

    fun peek(key: String): Bitmap? = cache.get(key)

    fun trim(aggressive: Boolean) {
        runCatching {
            if (aggressive) cache.evictAll()
            else cache.trimToSize(if (PerfTier.low) 2 * 1024 * 1024 else 4 * 1024 * 1024)
        }
    }

    private val ytThumbExec by lazy {
        val threads = if (PerfTier.low) 1 else 3
        java.util.concurrent.Executors.newFixedThreadPool(threads) { r ->
            Thread(r, "spider-yt-thumb").apply { isDaemon = true; priority = Thread.NORM_PRIORITY }
        }
    }

    private val inflightYt = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    private fun ytDiskFile(ctx: Context, ytId: String): File {
        val dir = File(ctx.applicationContext.cacheDir, "yt_thumbs")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$ytId.jpg")
    }

    private fun pruneYtDiskCache(dir: File) {
        val files = dir.listFiles() ?: return
        val maxFiles = if (PerfTier.low) 24 else 48
        val keepFiles = if (PerfTier.low) 18 else 36
        if (files.size <= maxFiles) return
        files.sortBy { it.lastModified() }
        for (i in 0 until (files.size - keepFiles)) {
            runCatching { files[i].delete() }
        }
    }

    private fun loadOnlineThumbBlocking(ctx: Context, ytId: String, diskOnly: Boolean = false): Bitmap? {
        val key = "yt:$ytId"
        cache.get(key)?.takeIf { !it.isRecycled }?.let { return it }
        val disk = runCatching { ytDiskFile(ctx, ytId) }.getOrNull()
        if (disk != null && disk.isFile && disk.length() >= 1_200L) {
            val fromDisk = runCatching {
                val bytes = disk.readBytes()
                YtThumb.decodeCardBitmap(bytes)
            }.getOrNull()
            if (fromDisk != null && !fromDisk.isRecycled) {
                cache.put(key, fromDisk)
                return fromDisk
            }
        }
        if (diskOnly || !NetworkAdvisor.isOnline(ctx)) return null
        val netBytes = runCatching { YtThumb.downloadCardBytes(ytId) }.getOrNull() ?: return null
        val bmp = YtThumb.decodeCardBitmap(netBytes) ?: return null
        if (!bmp.isRecycled) {
            cache.put(key, bmp)
            if (disk != null) {
                runCatching {
                    val tmp = File(disk.parentFile, ".${ytId}.tmp")
                    tmp.writeBytes(netBytes)
                    if (!tmp.renameTo(disk)) {
                        disk.writeBytes(netBytes)
                        tmp.delete()
                    }
                    disk.parentFile?.let { pruneYtDiskCache(it) }
                }
            }
        }
        return bmp
    }

    /** Warms RAM + disk cache in parallel over pooled HTTP/2 (falls back to disk-only on slow/data-saver links). */
    fun prefetchOnlineThumbs(ctx: Context, urls: List<String>, diskOnly: Boolean = false) {
        val app = ctx.applicationContext
        val maxItems = if (PerfTier.low) 4 else 8
        val ids = urls.mapNotNull { YtThumb.idOf(it) }.distinct().take(maxItems)
        for (ytId in ids) {
            val key = "yt:$ytId"
            if (cache.get(key)?.isRecycled == false) continue
            if (inflightYt.putIfAbsent(ytId, true) != null) continue
            runCatching {
                ytThumbExec.execute {
                    try {
                        loadOnlineThumbBlocking(app, ytId, diskOnly = diskOnly)
                    } finally {
                        inflightYt.remove(ytId)
                    }
                }
            }.onFailure { inflightYt.remove(ytId) }
        }
    }
}

/** What the in-app player remembers between videos, and the rules for what counts as a video. */
internal object PlayerStore {
    private const val PREF_FILE = "liquid"
    private const val KEY_FAV_AUDIO = "mh_fav_audio_v1"

    var favoritesVersion by mutableIntStateOf(0)
        private set

    private fun sp(ctx: Context) = ctx.applicationContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)

    fun trimCaches(aggressive: Boolean) = MediaThumbCache.trim(aggressive)

    /** Canonical SharedPreferences resume key shared by PlayerActivity, and LocalVideoPip. */
    fun localPosKey(uri: String, sizeBytes: Long): String {
        val sz = if (sizeBytes > 0L) sizeBytes
        else if (uri.startsWith("file:", true)) {
            runCatching { File(Uri.parse(uri).path.orEmpty()).length() }.getOrDefault(0L)
        } else 0L
        return "pos2_" + "$uri|$sz".hashCode()
    }

    /** Persists or clears the exact video resume timestamp (works identically across PlayerActivity & LocalVideoPip). */
    fun saveResumePos(ctx: Context, key: String, posMs: Long, durMs: Long) {
        if (key.isBlank()) return
        val prefs = sp(ctx)
        if (!PlayerPrefs.resumePlayback(ctx)) {
            prefs.edit().remove(key).apply()
            return
        }
        if (durMs > 0L && posMs > 1_500L && posMs < durMs - 4_000L) {
            prefs.edit().putLong(key, posMs).apply()
        } else if (durMs > 0L && posMs >= durMs - 4_000L) {
            // Reached the end of the video -> clear saved position so next play starts cleanly from 0:00
            prefs.edit().remove(key).apply()
        }
    }

    private val NON_VIDEO_HOSTS = setOf(
        "accounts.google.com", "accounts.youtube.com", "myaccount.google.com",
        "consent.google.com", "ogs.google.com", "mail.google.com", "contacts.google.com",
        "calendar.google.com", "docs.google.com", "sheets.google.com", "slides.google.com",
        "drive.google.com", "docs.googleusercontent.com", "drive.usercontent.google.com",
        "classroom.google.com", "meet.google.com", "chat.google.com", "photos.google.com",
        "gemini.google.com", "aistudio.google.com", "colab.research.google.com",
        "forms.google.com", "keep.google.com", "translate.google.com", "maps.google.com",
        "play.google.com", "support.google.com", "policies.google.com", "chrome.google.com",
        "chromewebstore.google.com", "login.microsoftonline.com", "login.live.com",
        "account.microsoft.com", "appleid.apple.com", "idmsa.apple.com", "auth0.com",
        "okta.com", "onelogin.com", "challenges.cloudflare.com", "hcaptcha.com",
        "recaptcha.net", "id.twitch.tv", "passport.yandex.ru", "nid.naver.com",
        "claude.ai", "chatgpt.com", "chat.openai.com", "perplexity.ai",
        "github.com", "gist.github.com", "gitlab.com", "stackoverflow.com",
        "notion.so", "figma.com", "canva.com", "dropbox.com", "onedrive.live.com",
        "tenor.com", "media.tenor.com", "c.tenor.com", "giphy.com", "media.giphy.com",
        "imgflip.com", "lottiefiles.com", "lordicon.com", "gifer.com", "makeagif.com",
        "ezgif.com", "gifdb.com", "music.youtube.com", "spotify.com", "open.spotify.com",
        "soundcloud.com", "music.apple.com", "jiosaavn.com", "gaana.com", "wynk.in",
        "tidal.com", "deezer.com", "pandora.com", "bandcamp.com", "mixcloud.com",
        "pocketcasts.com", "overcast.fm"
    )
    private val NON_VIDEO_HOST_PREFIXES = arrayOf(
        "accounts.", "account.", "signin.", "sign-in.", "login.", "auth.", "oauth.",
        "sso.", "identity.", "consent.", "captcha.", "verify.", "checkout.",
        "pay.", "payments.", "billing.", "banking."
    )
    private val NON_VIDEO_PATH_RE = Regex(
        """/(?:signin|sign-in|sign_in|login|log-in|log_in|logout|log-out|signup|sign-up|sign_up|register|oauth|oauth2|authorize|servicelogin|accountchooser|checkcookie|reset-password|forgot-password|2fa|two-factor|mfa|verify|verification|captcha|challenge|checkpoint|consent|checkout|cart|payment|billing|privacy-policy|terms-of-service|cookie-policy|gifs?|stickers?)(?:/|$|\?)""",
        RegexOption.IGNORE_CASE
    )
    private val NON_VIDEO_DOC_EXT_RE = Regex(
        """\.(?:pdf|md|txt|rtf|docx?|xlsx?|pptx?|csv|tsv|json|xml|ya?ml|zip|rar|7z|tar|gz|apk|xapk|exe|dmg|iso|py|kt|java|cpp|js|ts|css|sh|sql)(?:[?#\s]|$)""",
        RegexOption.IGNORE_CASE
    )
    private val GIF_OR_STICKER_RE = Regex(
        """(?:twimg\.com/tweet_video|tenor\.com|giphy\.com|lottiefiles\.com|lordicon\.com|gifer\.com|makeagif\.com|ezgif\.com|gifdb\.com|\.(?:gif|gifv|apng)(?:[?#]|$))""",
        RegexOption.IGNORE_CASE
    )
    private val NON_VIDEO_TITLES = setOf(
        "sign in - google accounts", "google accounts", "choose an account", "sign in",
        "sign-in", "log in", "login", "sign up", "create account", "create your google account",
        "just a moment...", "just a moment", "attention required", "checking your browser",
        "one moment, please", "access denied", "403 forbidden", "404 not found",
        "page not found", "error", "google", "before you continue",
        "before you continue to youtube", "before you continue to google",
        "verify you are human", "security check", "captcha", "about:blank", "new tab"
    )

    private fun isBlockedNonVideoHost(rawHost: String): Boolean {
        val h = rawHost.lowercase(Locale.US).removePrefix("www.").removePrefix("m.")
        if (h.isBlank()) return true
        if (h in NON_VIDEO_HOSTS) return true
        if (NON_VIDEO_HOSTS.any { h.endsWith(".$it") }) return true
        if (NON_VIDEO_HOST_PREFIXES.any { h.startsWith(it) }) return true
        if (h.startsWith("music.amazon.") || h.startsWith("audible.")) return true
        return false
    }

    /**
     * Gate for finding videos to play and to download:
     * Rejects auth/login pages, search engines, pure-audio apps, GIF/sticker hosts, and YouTube home/search feeds.
     */
    fun isAllowedVideoPage(pageUrl: String?, streamUrl: String?, title: String?): Boolean {
        val cleanPage = pageUrl.orEmpty().trim().takeIf { it.startsWith("http://", true) || it.startsWith("https://", true) }.orEmpty()
        val cleanStream = streamUrl.orEmpty().trim().takeIf { it.startsWith("http://", true) || it.startsWith("https://", true) }.orEmpty()
        if (cleanPage.isEmpty() && cleanStream.isEmpty()) return false

        val primaryUrl = cleanPage.ifBlank { cleanStream }
        val parsed = runCatching { Uri.parse(primaryUrl) }.getOrNull() ?: return false
        val host = parsed.host.orEmpty().lowercase(Locale.US)
        val path = parsed.path.orEmpty().lowercase(Locale.US)
        val isYtWatch = cleanPage.isNotEmpty() && YtDlpEngine.isYoutubeUrl(cleanPage) && YtThumb.idOf(cleanPage) != null

        // 1. YouTube: allow ONLY actual videos/shorts/live/embeds (never home/feed/search/sign-in)
        if (cleanPage.isNotEmpty() && YtDlpEngine.isYoutubeUrl(cleanPage) && !isYtWatch) return false

        // 2. Block auth, account, captcha, utility, GIF, and pure-audio hosts on the primary URL
        if (isBlockedNonVideoHost(host)) return false

        // 3. Block Google / Bing / DuckDuckGo search & utility pages (while still allowing real Drive/Photos videos)
        val bareHost = host.removePrefix("www.").removePrefix("m.")
        val isGoogleSearchHost = bareHost == "google.com" || bareHost.startsWith("google.")
        if (isGoogleSearchHost && !isDirectPlayableMediaUrl(primaryUrl)) {
            if (path.isBlank() || path == "/" || path.startsWith("/search") || path.startsWith("/webhp") ||
                path.startsWith("/imghp") || path.startsWith("/maps") || path.startsWith("/url") ||
                path.startsWith("/sorry") || path.startsWith("/preferences") || path.startsWith("/policies") ||
                path.startsWith("/intl/") || path.startsWith("/about")
            ) return false
        }
        if ((bareHost == "bing.com" || bareHost == "duckduckgo.com" || bareHost == "search.yahoo.com") &&
            !isDirectPlayableMediaUrl(primaryUrl)
        ) return false

        // 4. Block login / OAuth / checkout / captcha / GIF paths, non-video document files & auth/error titles
        if (!isYtWatch) {
            if (NON_VIDEO_PATH_RE.containsMatchIn(path)) return false
            if (GIF_OR_STICKER_RE.containsMatchIn(primaryUrl)) return false
            if (NON_VIDEO_DOC_EXT_RE.containsMatchIn(path)) return false
            val tLow = VideoPage.clean(title).trim().lowercase(Locale.US)
            if (tLow.isNotEmpty()) {
                if (tLow in NON_VIDEO_TITLES) return false
                if (NON_VIDEO_DOC_EXT_RE.containsMatchIn(tLow)) return false
                if (tLow.endsWith(" - google drive") || tLow == "google drive" ||
                    tLow.endsWith(" - google docs") || tLow.endsWith(" - google sheets") ||
                    tLow.endsWith(" - google accounts") || tLow.contains("google accounts") ||
                    tLow.startsWith("sign in -") || tLow.startsWith("sign in to ") ||
                    tLow.startsWith("log in to ") || tLow.startsWith("login -")
                ) return false
            }
        }
        return true
    }

    /**
     * Unified Smart Video Classifier (Single Source of Truth for Player Detection + MediaFab):
     * Keeps irrelevant noise (UI animations, GIFs, tiny loops, silent marketing banners, login/search pages)
     * completely OUT of the player, while reliably detecting every real movie, stream, YouTube/Reel, and tapped video!
     */
    fun isRealPlayerVideo(
        pageUrl: String?,
        title: String?,
        width: Int = 0,
        height: Int = 0,
        durSec: Int = 0,
        audible: Boolean = true,
        recentTouch: Boolean = false
    ): Boolean {
        if (!isAllowedVideoPage(pageUrl, null, title)) return false
        val cleanPage = pageUrl.orEmpty().trim()
        val parsed = runCatching { Uri.parse(cleanPage) }.getOrNull()
        val host = parsed?.host.orEmpty().lowercase(Locale.US).removePrefix("www.").removePrefix("m.")
        val path = parsed?.path.orEmpty().lowercase(Locale.US)
        val dedicated = YtDlpEngine.isQualitySite(cleanPage) || YtDlpEngine.isOkVideoPage(cleanPage)
        val isShortForm = path.contains("/shorts/") || path.contains("/reel/") ||
            path.contains("/reels/") || host.endsWith("tiktok.com")

        // Reject tiny decorative/UI/icon videos when dimensions are known
        if ((width > 0 && width < 200) || (height > 0 && height < 140)) return false

        // Reject ultra-short decorative loops / UI animations / GIF-as-MP4 clips
        if (durSec > 0) {
            val minSec = when {
                isShortForm -> 5
                dedicated || recentTouch -> 6
                else -> 10
            }
            if (durSec < minSec) return false
        }

        // Silent/muted videos on non-video websites: allow ONLY if user tapped it OR it is a genuine long-form video (>= 30s)
        if (!audible && !dedicated && !recentTouch) {
            val longForm = durSec >= 30 && (width == 0 || (width >= 260 && height >= 160))
            if (!longForm) return false
        }

        return true
    }

    /**
     * Picks the exact orientation-aware transition bundle for all 4 player open paths:
     *  - Same orientation (tap->portrait, pip->portrait, or tablet already landscape): 210ms 0.96->1.0 bloom
     *  - Cross orientation (tap->landscape, pip->landscape on portrait phone): 180ms pure OLED alpha (zero stretch!)
     */
    fun playerOpenAnimBundle(ctx: Context, targetLandscape: Boolean): android.os.Bundle {
        if (PerfTier.low) return android.app.ActivityOptions.makeCustomAnimation(ctx, 0, 0).toBundle()
        val hostLandscape = ctx.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val orientChanges = targetLandscape != hostLandscape
        val enterAnim = if (orientChanges) R.anim.spider_player_land_enter else R.anim.spider_player_port_enter
        val exitAnim = if (orientChanges) R.anim.spider_player_land_exit else R.anim.spider_player_port_exit
        return android.app.ActivityOptions.makeCustomAnimation(ctx, enterAnim, exitAnim).toBundle()
    }

    private fun isDirectPlayableMediaUrl(u: String): Boolean {
        val p = u.substringBefore('#').substringBefore('?').lowercase()
        return p.endsWith(".mp4") || p.endsWith(".m4v") || p.endsWith(".webm") ||
            p.endsWith(".mkv") || p.endsWith(".m3u8") || p.endsWith(".mpd")
    }

    fun favoriteUris(ctx: Context): Set<String> =
        sp(ctx).getStringSet(KEY_FAV_AUDIO, emptySet()).orEmpty().toSet()

    fun toggleFavorite(ctx: Context, uri: String): Set<String> {
        val next = favoriteUris(ctx).toMutableSet()
        if (!next.add(uri)) next.remove(uri)
        sp(ctx).edit().putStringSet(KEY_FAV_AUDIO, next).apply()
        favoritesVersion++
        return next
    }

    /** Version 1.0 kept a history of watched videos for its player library. Nothing shows it any more, so it goes. */
    fun dropOldHistory(ctx: Context) {
        val old = listOf("mh_online_watch_v1", "mh_recent_v1", "mh_recent_ts_v1", "saveOnlineVideoHistory")
        if (old.any { sp(ctx).contains(it) }) sp(ctx).edit().apply { old.forEach { remove(it) } }.apply()
    }
}
