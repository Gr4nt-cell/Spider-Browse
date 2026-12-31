package com.spider.browser

import android.content.ClipboardManager
import android.content.Context
import android.text.format.DateFormat
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.spider.browser.engine.SpiderUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/** Room the floating bar takes above the navigation area. */
internal val DockRoom = 52.dp
/** The same for the two rows of the desktop look; everybody who keeps clear of it adds the 10 that are missing. */
internal val DeskRoom = 64.dp
private const val BAR_STAYS_MS = 3000L

/** Sends the bar away some seconds after the last touch. [busy]: something is open that it belongs to. */
@Composable
internal fun HideBar(s: BrowserState, busy: Boolean) {
    val ctx = LocalContext.current
    LaunchedEffect(busy) { s.barBusy = busy; if (busy) s.barVisible = true }
    LaunchedEffect(s.barMayHide, s.barVisible, s.touches, s.touching) {
        if (!s.barMayHide || !s.barVisible || s.touching) return@LaunchedEffect
        delay(BAR_STAYS_MS)
        // With a screen reader the bar would be out of reach.
        val reader = ctx.getSystemService(Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager
        if (reader?.isTouchExplorationEnabled != true) s.barVisible = false
    }
}

/**
 * The link between the browser and its interface, which is written in Blood: passes on what the browser is doing,
 * keeps the pictures to paint fresh, and hands the interface's orders to [onOrder].
 */
internal class BloodUi : Touches {
    val mind = SpiderUi()
    private val pictures = mutableStateListOf(Picture.Empty, Picture.Empty, Picture.Empty, Picture.Empty)
    private var stale by mutableIntStateOf(0)

    /** What is open, one of the OPEN numbers of [SpiderUi]. */
    var open by mutableIntStateOf(SpiderUi.OPEN_NOTHING)
        private set
    /** What the address field holds, "" until something was typed. */
    var typed by mutableStateOf("")
        private set
    var onOrder: (String, String) -> Unit = { _, _ -> }
    var slider: (Float) -> Modifier = { Modifier }

    fun picture(screen: Int) = pictures[screen]

    fun tell(what: Int, a: Int = 0, b: Int = 0, message: String = "") {
        mind.tell(what, a, b, message)
        settle()
    }

    override fun tap(id: Int) { mind.tap(id); settle() }
    override fun hold(id: Int) { mind.hold(id); settle() }
    override fun flick(id: Int) { mind.flick(id); settle() }
    override fun typed(text: String) { typed = text; tell(SpiderUi.TYPED, message = text) }
    override fun entered() = tell(SpiderUi.ENTER)
    override fun slide(width: Float): Modifier = slider(width)

    private fun settle() {
        while (true) {
            val (name, about) = mind.order() ?: break
            if (name == "open") {
                open = about.toIntOrNull() ?: 0
                typed = ""
            } else onOrder(name, about)
        }
        stale++
    }

    /** Paints anew whenever something was told or touched, and with every frame while something moves. */
    suspend fun keepFresh() {
        var done = -1
        while (true) {
            snapshotFlow { stale }.first { it != done }
            done = stale
            withFrameNanos { }
            for (screen in 0..3) pictures[screen] = Picture.read(mind.picture(screen)).first
            var moving = Picture.read(mind.picture(SpiderUi.SCREEN_FRONT)).second
            while (moving) {
                withFrameNanos { }
                val (front, more) = Picture.read(mind.picture(SpiderUi.SCREEN_FRONT))
                pictures[SpiderUi.SCREEN_FRONT] = front
                pictures[SpiderUi.SCREEN_NOTICE] = Picture.read(mind.picture(SpiderUi.SCREEN_NOTICE)).first
                moving = more
            }
        }
    }

    /** True while one of [layers] is open; setting it opens the first of them or closes it. */
    fun layer(vararg layers: Int): ReadWriteProperty<Any?, Boolean> = object : ReadWriteProperty<Any?, Boolean> {
        override fun getValue(thisRef: Any?, property: KProperty<*>) = open in layers
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) {
            if (value != (open in layers)) tell(SpiderUi.OPEN, if (value) layers[0] else SpiderUi.OPEN_NOTHING)
        }
    }
}

/** How see-through the glass is, in percent: the design's 24 at the default setting. */
internal fun clearShare(glass: Float): Int {
    val t = ((glass - 0.35f) / 0.65f).coerceIn(0f, 1f)
    return ((if (t < 0.785f) 0.08f + t * 0.204f else 0.24f + (t - 0.785f) * 1.44f) * 100).toInt()
}

/** Keeps the interface told about [s]. [hidden]: the bar gives way to the keyboard or the find bar. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun TellBlood(ui: BloodUi, s: BrowserState, tab: Tab, hidden: Boolean, dark: Boolean) {
    val ctx = LocalContext.current
    val gone by rememberUpdatedState(hidden)
    val photo = remember(StartWallpaper.version) { StartWallpaper.hasWallpaper(ctx) }
    DisposableEffect(ui) { onDispose { ui.mind.close() } }

    LaunchedEffect(ui) { ui.keepFresh() }
    val density = LocalDensity.current
    val status = WindowInsets.statusBars
    val nav = WindowInsets.navigationBars
    val ime = WindowInsets.imeAnimationTarget
    fun sixteenths(px: Int) = (px / density.density * 16f).toInt()
    LaunchedEffect(ui, density, status, nav, ime) {
        launch { snapshotFlow { status.getTop(density) to nav.getBottom(density) }.collect { (t, b) -> ui.tell(SpiderUi.EDGES, sixteenths(t), sixteenths(b)) } }
        launch { snapshotFlow { ime.getBottom(density) }.collect { ui.tell(SpiderUi.KEYBOARD, sixteenths(it)) } }
    }
    LaunchedEffect(ui, dark, tab.incognito, PerfTier.low, s.onTop, s.deskLook, photo, s.wall, s.glass) {
        val flags = (if (dark) 1 else 0) or (if (tab.incognito) 2 else 0) or (if (PerfTier.low) 4 else 0) or
            (if (s.onTop) 8 else 0) or (if (photo) 16 else 0) or (if (s.deskLook) 32 else 0)
        ui.tell(SpiderUi.LOOK, flags, s.wall or (clearShare(s.glass) shl 8))
    }
    LaunchedEffect(ui, tab) {
        launch {
            snapshotFlow {
                val running = s.downloads.items.filter { it.status == DlStatus.RUNNING }
                val arrived = if (running.isEmpty()) 0f else (running.sumOf { it.progress.coerceIn(0f, 1f).toDouble() } / running.size).toFloat().coerceIn(0.02f, 1f)
                val how = if ((gone || s.barAway) && !s.deskLook) 1 else 0
                how to (arrived * 1000).toInt()
            }.collect { (how, arrived) ->
                ui.tell(SpiderUi.DOCK, how, arrived)
            }
        }
        launch {
            snapshotFlow {
                val home = tab.isHome
                val flags = (if (home) 1 else 0) or (if (tab.canBack || s.canGoBack(tab) || !home) 2 else 0) or
                    (if (tab.canForward) 4 else 0) or (if (tab.url.startsWith("https://")) 8 else 0) or
                    (if (!home && tab.progress < 0.99f) 16 else 0) or
                    (if (!home && s.isBookmarked(tab.url, tab.incognito)) 32 else 0)
                Triple(flags, (tab.progress * 1000).toInt(), SpiderUi.row(tab.title, if (home) "" else tab.url, tab.id, tab.blockedOnTab))
            }.collect { (flags, progress, about) -> ui.tell(SpiderUi.PAGE, flags, progress, about) }
        }
        launch {
            snapshotFlow {
                (if (tab.incognito) s.privateBookmarks else s.bookmarks).joinToString("") { SpiderUi.row(it.title, it.url, it.time) }
            }.collect { ui.tell(SpiderUi.BOOKMARKS, message = it) }
        }
        launch {
            snapshotFlow {
                val rows = s.menuPinned.mapNotNull { MenuAction.byId(it) }.joinToString("") {
                    SpiderUi.row(it.id, tileLabel(s, tab, it), actionValue(s, tab, it)?.removeSuffix(" hidden").orEmpty(), if (actionActive(s, tab, it)) 1 else 0)
                }
                s.textZoom to rows
            }.collect { (zoom, rows) -> ui.tell(SpiderUi.MENU, zoom, message = rows) }
        }
    }
    LaunchedEffect(ui) {
        launch {
            snapshotFlow {
                s.tabs.joinToString("") { SpiderUi.row(it.id, it.title.ifBlank { if (it.isHome) "Start Page" else hostOf(it.url) }, if (it.isHome) "" else it.url, if (it.incognito) 1 else 0) }
            }.collect { ui.tell(SpiderUi.TABS, message = it) }
        }
        launch {
            snapshotFlow { s.history.take(400).joinToString("") { SpiderUi.row(it.title, it.url, it.time) } }
                .collect { ui.tell(SpiderUi.HISTORY, message = it) }
        }
        launch {
            snapshotFlow { SearchSuggestions.version }.collect {
                val past = withContext(Dispatchers.IO) { SearchSuggestions.pastSearches(ctx) }
                ui.tell(SpiderUi.PAST, message = past.joinToString("") { SpiderUi.row(it) })
            }
        }
        launch { snapshotFlow { s.toolbarItems }.collect { ui.tell(SpiderUi.CONTROLS, message = it.joinToString("") { n -> SpiderUi.row(n) }) } }
        launch { snapshotFlow { s.blocked }.collect { ui.tell(SpiderUi.COUNTS, it) } }
        launch {
            snapshotFlow {
                (if (s.showHomeDate) 1 else 0) or (if (s.showHomeClock) 2 else 0) or (if (s.showHomeSites) 4 else 0) or
                    (if (s.showHomeFrequent) 8 else 0) or (if (s.showRecent) 16 else 0)
            }.collect { ui.tell(SpiderUi.START, it) }
        }
        launch {
            snapshotFlow { s.snack }.collect { n ->
                if (n == null) ui.tell(SpiderUi.NOTICE, 0)
                else ui.tell(SpiderUi.NOTICE, 1, message = SpiderUi.row(n.text, if (n.onAction != null) n.actionLabel.orEmpty() else ""))
            }
        }
        launch {
            while (true) {
                val now = Date()
                val locale = Locale.getDefault()
                val date = DateFormat.format(DateFormat.getBestDateTimePattern(locale, "EEEMMMd"), now)
                val time = DateFormat.format(if (DateFormat.is24HourFormat(ctx)) "HH:mm" else "h:mm", now)
                ui.tell(SpiderUi.CLOCK, message = SpiderUi.row(date, time))
                delay(60_000L - System.currentTimeMillis() % 60_000L + 20L)
            }
        }
    }
    // The address bar: a copied link to offer, and the search engine's own suggestions.
    LaunchedEffect(ui, ui.open == SpiderUi.OPEN_SEARCH) {
        if (ui.open != SpiderUi.OPEN_SEARCH) return@LaunchedEffect
        val clip = runCatching {
            (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString()?.trim()
        }.getOrNull().orEmpty()
        val link = clip.length in 10..1024 && clip.none { it.isWhitespace() } && clip != tab.url &&
            (clip.startsWith("http://", true) || clip.startsWith("https://", true))
        ui.tell(SpiderUi.COPIED, message = if (link) clip else "")
    }
    val asked = ui.typed.trim()
    LaunchedEffect(ui, asked, tab.incognito) {
        if (asked.isEmpty() || tab.incognito) return@LaunchedEffect
        val engines = CustomSearchEngines.all(ctx)
        val engine = engines.getOrNull(s.engine.coerceIn(0, engines.lastIndex))?.name ?: "Google"
        val known = SearchSuggestions.peekWebSuggestions(asked, engine) ?: run {
            if (!NetworkAdvisor.isOnline(ctx)) return@LaunchedEffect
            delay(if (s.networkAware && NetworkAdvisor.isSlowOrDataSaver(ctx)) 220L else 55L)
            withContext(Dispatchers.IO) { SearchSuggestions.fetchWebSuggestions(asked, engine) }
        }
        ui.tell(SpiderUi.WEB, message = SpiderUi.row(asked) + known.joinToString("") { SpiderUi.row(it) })
    }
}

/** Labels short enough for a tile. */
private fun tileLabel(s: BrowserState, tab: Tab, action: MenuAction): String = when (action) {
    MenuAction.BOOKMARK -> if (s.isBookmarked(tab.url, tab.incognito)) "Saved" else "Bookmark"
    MenuAction.TTS -> if (s.tts.active) "Stop reading" else "Read aloud"
    MenuAction.FIND -> "Find"
    MenuAction.DESKTOP -> "Desktop"
    MenuAction.READER -> "Reader"
    MenuAction.PRIVATE -> "Private"
    MenuAction.ADD_HOME -> "Add to home"
    MenuAction.HIDE_ITEMS -> "Hide items"
    MenuAction.SCREENSHOT -> "Screenshot"
    MenuAction.PRINT -> "PDF"
    else -> action.label
}

/** One of the interface's screens over everything beneath it. */
@Composable
internal fun BloodScreen(ui: BloodUi, screen: Int, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    Box(
        modifier.fillMaxSize().then(
            if (screen != SpiderUi.SCREEN_FRONT) Modifier else Modifier.onSizeChanged {
                ui.tell(SpiderUi.SIZE, (it.width / density * 16).toInt(), (it.height / density * 16).toInt())
            }
        )
    ) { PaintPicture(ui.picture(screen), ui) }
}

/** The start page: the wallpaper is painted beneath it, the cards on it are thin glass. */
@Composable
internal fun BloodStartPage(ui: BloodUi, private: Boolean) {
    Box(Modifier.fillMaxSize()) {
        StartWallpaperBackground()
        CompositionLocalProvider(LocalOnWall provides true) {
            BloodScreen(ui, if (private) SpiderUi.SCREEN_START_PRIVATE else SpiderUi.SCREEN_START)
        }
    }
}

/** The bar as it will look, for the settings page; it can't be touched. */
@Composable
internal fun DockPreview(s: BrowserState, modifier: Modifier = Modifier) {
    val ui = remember { BloodUi() }
    val dark = LocalPalette.current.dark
    val density = LocalDensity.current.density
    DisposableEffect(ui) { onDispose { ui.mind.close() } }
    LaunchedEffect(ui) { ui.keepFresh() }
    LaunchedEffect(ui, dark, s.glass, s.toolbarItems.toList()) {
        ui.tell(SpiderUi.LOOK, (if (dark) 1 else 0) or 4, clearShare(s.glass) shl 8)
        ui.tell(SpiderUi.PAGE, 2 or 4 or 8, 1000, SpiderUi.row("", "https://example.com/", 1, 0))
        ui.tell(SpiderUi.TABS, message = SpiderUi.row(1, "", "", 0))
        ui.tell(SpiderUi.CONTROLS, message = s.toolbarItems.joinToString("") { SpiderUi.row(it) })
    }
    Box(
        modifier.fillMaxWidth().height(74.dp).clipToBounds().onSizeChanged {
            ui.tell(SpiderUi.SIZE, (it.width / density * 16).toInt(), (it.height / density * 16).toInt())
        }
    ) {
        PaintPicture(ui.picture(SpiderUi.SCREEN_FRONT), ui)
        // Keeps fingers off the picture.
        Box(Modifier.fillMaxSize().pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } })
    }
}

/**
 * The address bar's gesture. Sideways it carries the page and the address over to the next tab, both by the same share
 * of their way; upwards (downwards when the bar is on top) it opens the tab overview.
 */
internal fun addressSlide(ui: BloodUi, s: BrowserState, tab: Tab, width: Float): Modifier = Modifier.composed {
    val view = LocalView.current
    val density = LocalDensity.current.density
    val page = (LocalConfiguration.current.screenWidthDp + PageCardGap.value) * density
    val scope = rememberCoroutineScope()
    val now by rememberUpdatedState(tab)
    val way by rememberUpdatedState((width + 10f) * density)
    val g = remember {
        object {
            var at = 0f
            var crossed = false
            var settling: Job? = null
            val speed = VelocityTracker()

            fun move(v: Float) {
                at = v
                s.pageDrag = v / way * page
                val beside = if (v == 0f) null else s.adjacentModeTab(if (v > 0f) -1 else 1)
                ui.tell(SpiderUi.SWIPE, (v / density * 16).toInt(), beside?.id ?: 0)
            }

            fun enough() = minOf(way * 0.10f, 20f * density)

            fun by(amount: Float) {
                // A short thumb movement carries the card most of the way; past the last tab comes the first again.
                var v = at + amount * 1.8f
                val count = s.modeTabCount(now.incognito)
                var hops = 0
                while (abs(v) >= way && count > 1 && hops < count) {
                    val sign = if (v > 0f) 1f else -1f
                    if (sign > 0f) s.switchToPrevTab() else s.switchToNextTab()
                    v -= sign * way
                    hops++
                    performTap(view)
                }
                move(v.coerceIn(-way, way))
                val far = abs(at) > enough()
                if (far != crossed) { crossed = far; if (hops == 0) performThreshold(view) }
            }

            fun end(vx: Float, may: Boolean) {
                val v = at
                val sign = if (v > 0f) 1f else -1f
                val flick = abs(vx) > 150f * density && vx * sign > 0f && abs(v) > 4f * density
                settling = scope.launch {
                    if (may && (abs(v) > enough() || flick)) {
                        animate(v, sign * way, initialVelocity = if (vx * sign > 0f) vx else 0f, animationSpec = spring(1f, 700f)) { x, _ -> move(x) }
                        if (sign > 0f) s.switchToPrevTab() else s.switchToNextTab()
                        move(0f)
                    } else animate(v, 0f, animationSpec = spring(0.9f, 460f)) { x, _ -> move(if (v > 0f) x.coerceAtLeast(0f) else x.coerceAtMost(0f)) }
                }
            }
        }
    }
    val sideways = s.swipeLinkTabSwitch && s.modeTabCount(tab.incognito) > 1
    val open = if (s.onTop) 1f else -1f
    pointerInput(sideways, s.swipeLinkTabSwitch, open) {
        if (!s.swipeLinkTabSwitch) return@pointerInput
        val slop = viewConfiguration.touchSlop * 1.1f
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            g.speed.resetTracking()
            g.speed.addPosition(down.uptimeMillis, down.position)
            var sliding = false
            var x = 0f
            var y = 0f
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                if (change == null || change.changedToUpIgnoreConsumed()) {
                    if (sliding) {
                        change?.consume()
                        g.end(if (change == null) 0f else g.speed.calculateVelocity().x, change != null)
                    }
                    return@awaitEachGesture
                }
                g.speed.addPosition(change.uptimeMillis, change.position)
                val dx = change.position.x - change.previousPosition.x
                x += dx
                y += change.position.y - change.previousPosition.y
                if (sliding) {
                    change.consume()
                    g.by(dx)
                } else if (change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis) {
                    return@awaitEachGesture
                } else if (sideways && abs(x) > slop && abs(x) > abs(y) * 1.2f) {
                    sliding = true
                    g.settling?.cancel()
                    g.crossed = false
                    change.consume()
                    g.by(x)
                } else if (y * open > 24f * density && abs(y) > abs(x) * 1.15f) {
                    change.consume()
                    Haptics.fire(view, Hx.WINDOW_OPEN)
                    ui.tell(SpiderUi.OPEN, SpiderUi.OPEN_TABS)
                    return@awaitEachGesture
                } else if (y * open < -slop * 1.8f) return@awaitEachGesture
            }
        }
    }
}
