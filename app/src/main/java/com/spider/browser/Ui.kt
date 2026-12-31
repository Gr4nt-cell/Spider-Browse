package com.spider.browser

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spider.browser.engine.SpiderUi
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import kotlin.math.abs
import kotlin.math.roundToInt
import android.os.Build

enum class Panel { Tabs, Bookmarks, History, Downloads, Media, Settings }

/** Toolbar actions users can show, hide and reorder. */
val TOOLBAR_ACTIONS = listOf(
    "newtab" to "New tab",
    "tabs" to "Tabs",
    "back" to "Back",
    "forward" to "Forward",
    "home" to "Home",
    "download" to "Downloads",
    "bookmark" to "Bookmark",
    "history" to "History",
    "private" to "Private tab",
    "close_tab" to "Close tab",
    "share" to "Share",
    "find" to "Find",
    "darksite" to "Dark mode",
    "theme" to "Light or dark",
    "desktop" to "Desktop",
    "reader" to "Reader",
    "split" to "Split screen",
    "hide_items" to "Hide items",
    "screenshot" to "Screenshot",
    "menu" to "Menu"
)

// ── Root screen ──────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(s: BrowserState) {
    val act = LocalContext.current as? ComponentActivity
    val tab = s.tabs.getOrNull(s.current) ?: return
    val activeTab = s.focusedTab ?: tab
    val keyboard = LocalSoftwareKeyboardController.current

    var panel by remember { mutableStateOf<Panel?>(null) }
    // What is open over the page is decided in Blood; these are its answers in the browser's own words.
    val blood = remember { BloodUi() }
    var quickTabs by blood.layer(SpiderUi.OPEN_TABS)
    var menu by blood.layer(SpiderUi.OPEN_MENU, SpiderUi.OPEN_MENU + 1, SpiderUi.OPEN_MENU + 2, SpiderUi.OPEN_MENU + 3)
    var editing by blood.layer(SpiderUi.OPEN_SEARCH)
    var bookmarkForm by remember { mutableStateOf<BookmarkForm?>(null) }
    var findOpen by remember { mutableStateOf(false) }
    LaunchedEffect(s.findTriggerTick) { if (s.findTriggerTick > 0 && !activeTab.isHome) { panel = null; quickTabs = false; menu = false; editing = false; findOpen = true } }
    var findQuery by remember { mutableStateOf("") }
    var shownPanel by remember { mutableStateOf(Panel.Tabs) }
    val openPanel: (Panel) -> Unit = { targetPanel ->
        if (targetPanel != Panel.Media && !s.bare && !s.pipEntering && !s.pipMode &&
            s.fullscreen == null && s.shotSession == null && s.miniPipTabId < 0
        ) {
            val cur = s.tabs.getOrNull(s.current)
            if (cur != null && s.isVideoPlayingTab(cur) && s.canAutoMiniPip(cur)) {
                s.enterMiniPip(cur)
            }
        }
        shownPanel = targetPanel
        panel = targetPanel
    }
    LaunchedEffect(panel) {
        val p = panel
        val cur = s.tabs.getOrNull(s.current)
        if (p != null && p != Panel.Media && !s.bare && !s.pipEntering && !s.pipMode &&
            s.fullscreen == null && s.shotSession == null
        ) {
            if (s.miniPipTabId < 0 && cur != null && s.isVideoPlayingTab(cur) && s.canAutoMiniPip(cur)) {
                s.enterMiniPip(cur)
            }
        } else if (p == null || p == Panel.Media) {
            if (cur != null && s.miniPipTabId == cur.id) {
                s.exitMiniPip(returnToTab = false, pauseVideo = false)
            }
        }
    }
    val dragSign by remember { derivedStateOf { if (s.pageDrag > 0f) 1 else if (s.pageDrag < 0f) -1 else 0 } }

    LaunchedEffect(tab.id) {
        // A tab opened with editTabId starts with the address bar focused and the keyboard up (once unlocked).
        val wantEdit = s.editTabId == tab.id && !(tab.incognito && s.privateLocked)
        editing = wantEdit
        if (wantEdit) s.editTabId = -1
        quickTabs = false
        menu = false
        findOpen = false
        findQuery = ""
        s.barVisible = true
        s.cancelShot()
    }
    LaunchedEffect(activeTab.id, s.editTabId, panel, s.privateLocked) {
        if (panel == null && s.editTabId >= 0 && s.editTabId == activeTab.id && !(activeTab.incognito && s.privateLocked)) {
            menu = false
            findOpen = false
            s.barVisible = true
            editing = true
            s.editTabId = -1
        }
    }
    // Back on a normal tab: the next switch to a private tab asks for the phone lock again.
    LaunchedEffect(tab.incognito) { if (!tab.incognito) s.privateUnlocked = false }
    LaunchedEffect(s.openPanelRequest) {
        s.openPanelRequest?.let { p ->
            openPanel(p)
            s.openPanelRequest = null
        }
    }
    LaunchedEffect(s.closePanelsTick) {
        if (s.closePanelsTick > 0) {
            panel = null
            quickTabs = false
            menu = false
            findOpen = false
        }
    }
    LaunchedEffect(editing, quickTabs, menu, panel, findOpen, s.linkMenu, s.siteSecurityTab, s.homeShortcutPrompt, s.sitePermissionPrompt, s.securityWarning, s.distractionSession, s.hiddenItemsManagerHost) {
        s.toolbarLocked = editing || quickTabs || menu || panel != null || findOpen || s.linkMenu != null || s.siteSecurityTab != null || s.homeShortcutPrompt != null || s.sitePermissionPrompt != null || s.securityWarning != null || s.distractionSession != null || s.hiddenItemsManagerHost != null
    }
    // PiP starting (Home / gesture / back / PiP button) while something covers the page (Downloads, Settings,
    // Tabs, the menu, the address bar, the find bar, a sheet): close it all, so the PiP window shows the VIDEO
    // and returning from PiP lands on the page where the video plays instead of on that screen again.
    val isScrollCapturing = LocalViewerScrollBridge.current?.capturingScrollShot == true
    val overlaysOn = !s.bare && !s.pipEntering
    LaunchedEffect(s.pipEntering, s.pipMode) {
        if (s.pipEntering || s.pipMode) {
            panel = null
            quickTabs = false
            menu = false
            editing = false
            if (findOpen) { findOpen = false; findQuery = ""; s.clearFind(tab) }
            s.qualityPrompt = null
            s.linkMenu = null
            s.siteSecurityTab = null
            s.homeShortcutPrompt = null
            s.finishDistractionMode(silent = true)
            s.hiddenItemsManagerHost = null
            s.dismissScreenshot()
            keyboard?.hide()
        }
    }
    LaunchedEffect(s.snack?.id) {
        val curSnack = s.snack
        if (curSnack != null) {
            delay(if (curSnack.onAction != null) 4200L else 2300L)
            if (s.snack?.id == curSnack.id) s.snack = null
        }
    }

    BackHandler {
        when {
            s.inlinePlayer && !s.pipMode -> s.exitInlinePlayer()
            s.distractionSession != null -> s.finishDistractionMode()
            s.hiddenItemsManagerHost != null -> s.hiddenItemsManagerHost = null
            s.shotSession != null -> s.cancelShot()
            s.screenshot != null -> s.dismissScreenshot()
            s.securityWarning != null -> s.securityWarning?.onBack?.invoke()
            s.sitePermissionPrompt != null -> s.sitePermissionPrompt?.onDecision?.invoke(false, false)
            s.homeShortcutPrompt != null -> s.homeShortcutPrompt = null
            s.siteSecurityTab != null -> s.siteSecurityTab = null
            s.linkMenu != null -> s.linkMenu = null
            s.jsDialog != null -> {
                s.jsDialog?.result?.invoke(false, null)
                s.jsDialog = null
            }
            panel != null -> panel = null
            quickTabs -> quickTabs = false
            menu -> menu = false
            bookmarkForm != null -> bookmarkForm = null
            s.fullscreen != null -> s.exitFullscreen()
            findOpen -> {
                findOpen = false; findQuery = ""; s.clearFind(tab); keyboard?.hide()
            }
            editing -> {
                editing = false; keyboard?.hide()
            }
            !activeTab.isHome && activeTab.progress < 0.99f -> s.stopLoading(activeTab)
            s.canGoBack(activeTab) -> s.navigateBack(activeTab)
            !activeTab.isHome -> s.navigateBack(activeTab)
            s.splitActive -> s.closeSplitScreen()
            activeTab.incognito || s.modeTabCount(false) > 1 -> s.closeTab(s.current)
            // closing the app while a video plays: the page video goes into PiP instead of being killed
            else -> if ((act as? MainActivity)?.exitWithPip() != true) act?.finish()
        }
    }

    val wallBackdrop = remember { GlassBackdrop() }
    val pageBackdrop = remember { GlassBackdrop(parent = wallBackdrop) }
    val uiCopyHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    // Never allow 3-dot Menu and Download Quality Sheet to overlap or fight over touches!
    LaunchedEffect(s.qualityPrompt) {
        if (s.qualityPrompt != null && menu) menu = false
    }
    LaunchedEffect(menu) {
        if (menu && s.qualityPrompt != null) s.qualityPrompt = null
    }

    LaunchedEffect(s.linkMenu) {
        if (s.linkMenu != null) {
            if (menu) menu = false
            if (editing) { editing = false; keyboard?.hide() }
        }
    }
    val anyWebWindowOpen = quickTabs || menu || s.linkMenu != null || s.qualityPrompt != null || findOpen || s.jsDialog != null || s.screenshot != null || (s.update.visible && s.update.info != null)
    val webCopyPool = remember { arrayOfNulls<android.graphics.Bitmap>(2) }
    var webCopySlot by remember { mutableIntStateOf(0) }

    // While a floating window is open over a webpage playing video (YouTube, Shorts, Reels):
    // continuously copy ONLY the unobstructed video region (strictly OUTSIDE the floating window -> 0 feedback!)
    // so the blurred Liquid Glass live-pulses & moves in real time with the playing video!
    LaunchedEffect(anyWebWindowOpen, tab.videoPlaying, tab.isHome) {
        if (!anyWebWindowOpen || tab.isHome || !tab.videoPlaying || PerfTier.low || PerfTier.thermalWarm || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (pageBackdrop.ambientBitmap != null) pageBackdrop.setAmbientVideoFrame(null)
            return@LaunchedEffect
        }
        val win = act?.window ?: return@LaunchedEffect
        val decor = win.decorView
        val intervalMs = if (PerfTier.balanced) 800L else 550L
        var inFlight = false
        while (!PerfTier.thermalWarm) {
            val vw = decor.width
            val vh = decor.height
            if (!inFlight && vw > 64 && vh > 64) {
                runCatching {
                    // Unobstructed top video zone (portrait YouTube) or left half (landscape): never overlaps right-bottom popover!
                    val srcRect = if (vh >= vw) {
                        android.graphics.Rect(0, (vh * 0.08f).toInt(), vw, (vh * 0.42f).toInt())
                    } else {
                        android.graphics.Rect(0, 0, (vw * 0.52f).toInt(), vh)
                    }
                    val bw = 120
                    val bh = 80
                    val slot = webCopySlot and 1
                    webCopySlot = slot xor 1
                    val existing = webCopyPool[slot]
                    val bmp = if (existing != null && !existing.isRecycled && existing.width == bw && existing.height == bh) {
                        existing
                    } else {
                        android.graphics.Bitmap.createBitmap(bw, bh, android.graphics.Bitmap.Config.RGB_565).also { webCopyPool[slot] = it }
                    }
                    inFlight = true
                    android.view.PixelCopy.request(win, srcRect, bmp, { res ->
                        inFlight = false
                        if (res == android.view.PixelCopy.SUCCESS) {
                            pageBackdrop.setAmbientVideoFrame(bmp)
                        }
                    }, uiCopyHandler)
                }.onFailure { inFlight = false }
            }
            delay(intervalMs)
        }
    }

    val imeInsets = WindowInsets.ime
    val imeTargetInsets = WindowInsets.imeAnimationTarget
    val navInsets = WindowInsets.navigationBars
    val uiDensity = LocalDensity.current
    val excludeBarPx = with(uiDensity) { (s.dockRoom + 22.dp).roundToPx() }
    val shouldExcludeBar = !s.bare && s.floats && !tab.isHome && (!s.barAway || editing)
    val pageCovered = editing || quickTabs || menu || panel != null
    LaunchedEffect(pageCovered) {
        if (!pageCovered) { delay(260); pageBackdrop.scheduleWebSnapshot(force = true) }
    }
    androidx.compose.runtime.SideEffect {
        pageBackdrop.allowScrollSnapshots = s.barVisible || editing || quickTabs || menu || s.toolbarLocked
        pageBackdrop.frozen = pageCovered
        pageBackdrop.excludeTopPx = if (shouldExcludeBar && s.onTop) excludeBarPx else 0
        pageBackdrop.excludeBottomPx = if (shouldExcludeBar && !s.onTop) excludeBarPx else 0
    }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalGlassBackdrop provides pageBackdrop,
        LocalWallBackdrop provides wallBackdrop,
        LocalBlood provides blood
    ) {
    Box(Modifier.fillMaxSize()) {
        if (!s.bare && tab.isHome && (panel == null || panel == Panel.Media)) {
            GlassBackdropHost(wallBackdrop, Modifier.fillMaxSize()) { AppBackground() }
        } else {
            Box(Modifier.fillMaxSize().background(if (s.bare) Color.Black else if (LocalPalette.current.dark) Color(0xFF0F1320) else LocalPalette.current.bg))
        }
        val imeTargetOpen by remember(imeTargetInsets, navInsets, uiDensity) {
            derivedStateOf { imeTargetInsets.getBottom(uiDensity) > navInsets.getBottom(uiDensity) + 4 }
        }
        val imeLiveOpen by remember(imeInsets, navInsets, uiDensity) {
            derivedStateOf { imeInsets.getBottom(uiDensity) > navInsets.getBottom(uiDensity) + 4 }
        }
        val mainImeOpen = imeTargetOpen || imeLiveOpen
        val mediaFabActive = !tab.isHome && !s.bare &&
            s.fullscreen == null && s.qualityPrompt == null && s.linkMenu == null && !menu &&
            tabShowsMediaFab(s, tab)

        Box(Modifier.fillMaxSize()) {
            // Live backdrop source: captures WebView webpages AND HomePage into a GPU RenderNode
            // so floating Liquid Glass chrome (toolbar, menu, FAB, quality sheet) blurs & refracts live.
            GlassBackdropHost(
                backdrop = pageBackdrop,
                modifier = Modifier.fillMaxSize(),
                enabled = (tab.isHome || tab.error != null || dragSign != 0) && !s.bare && panel == null && s.fullscreen == null && s.shotSession == null
            ) {
                androidx.compose.runtime.CompositionLocalProvider(LocalGlassBackdrop provides null) {
                    // Current page + (while swiping) its neighbour, each a card. They are keyed by
                    // tab id so a page keeps the very same WebView host when it changes role —
                    // no re-parenting at the end of the swipe, which is what used to blink.
                    val splitSec = if (!s.bare && s.fullscreen == null) s.splitSecondaryTab else null
                    if (splitSec != null) {
                        SplitScreenView(
                            s = s,
                            primary = tab,
                            secondary = splitSec,
                            ignoreWebIme = editing,
                            onSearch = { editing = true },
                            onPanel = openPanel,
                            onMenu = { menu = true }
                        )
                    } else {
                        var lastShownTabId by remember { mutableIntStateOf(tab.id) }
                        val tabReveal = remember { Animatable(1f) }
                        LaunchedEffect(tab.id) {
                            val changed = tab.id != lastShownTabId
                            lastShownTabId = tab.id
                            if (changed && dragSign == 0 && !PerfTier.low && !s.inlinePlayer) {
                                tabReveal.snapTo(0f)
                                tabReveal.animateTo(1f, tween(155, easing = SpiderMotion.EaseApple))
                            } else if (tabReveal.value < 1f) {
                                tabReveal.snapTo(1f)
                            }
                        }
                        val neighbour = if (dragSign != 0)
                            s.adjacentModeTab(if (dragSign > 0) -1 else 1)
                        else null
                        for (page in listOfNotNull(tab, neighbour).distinct()) {
                            key(page.id) {
                                val pageLockedPrivate = page.incognito && s.privateLocked
                                LaunchedEffect(page.id, pageLockedPrivate) {
                                    if (!pageLockedPrivate) s.ensureLoaded(page)
                                }
                                PageCard(
                                    s = s,
                                    page = page,
                                    isCurrent = page.id == tab.id,
                                    swiping = dragSign != 0,
                                    revealProgress = if (page.id == tab.id && dragSign == 0) tabReveal.value else 1f,
                                    panelCoversPage = panel != null && panel != Panel.Media,
                                    ignoreWebIme = editing,
                                    liveBackdrop = if (page.id == tab.id && !page.isHome && page.error == null && panel == null && !s.bare && s.fullscreen == null && s.shotSession == null) pageBackdrop else null,
                                    onSearch = { editing = true },
                                    onPanel = openPanel,
                                    onMenu = { menu = true }
                                )
                            }
                        }
                    }
                }
            }

            var editImeRide by remember { mutableStateOf(false) }
            LaunchedEffect(editing, mainImeOpen) {
                if (editing) {
                    editImeRide = true
                } else if (!mainImeOpen) {
                    editImeRide = false
                }
            }
            val hideBottomForWebIme = (mainImeOpen || findOpen) && !editing && !editImeRide && !s.onTop
            val dark = LocalPalette.current.dark
            HideBar(s, busy = pageCovered || findOpen || mainImeOpen || blood.open != SpiderUi.OPEN_NOTHING)
            TellBlood(blood, s, activeTab, hidden = hideBottomForWebIme, dark = dark)

            // Unified Liquid Cinema enter/exit for in-browser fullscreen video (matches Spider Player 1:1!)
            val instantInlineCut = PerfTier.low || s.pipMode || s.pipEntering
            AnimatedVisibility(
                visible = s.inlinePlayer,
                enter = if (instantInlineCut) androidx.compose.animation.EnterTransition.None
                        else fadeIn(tween(175, easing = SpiderMotion.EaseApple)) +
                            scaleIn(spring(dampingRatio = 0.86f, stiffness = 460f), initialScale = 0.955f),
                exit = if (instantInlineCut) androidx.compose.animation.ExitTransition.None
                       else fadeOut(tween(150, easing = SpiderMotion.EaseExit)) +
                           scaleOut(tween(150, easing = SpiderMotion.EaseExit), targetScale = 0.955f)
            ) {
                key(tab.id) {
                    InlinePlayerHost(s, pipMode = s.pipMode || s.pipEntering)
                }
            }

            // Floating in-page media control, above the toolbar on the right.
            // It travels WITH the toolbar: same hide condition and the same spring as BrowserChrome, so when a
            // swipe hides the bar the media / download buttons slide down off the screen together with it
            // (fading and shrinking a little, exactly like the bar) and come back up with it.
            val fabBottom = if (s.onTop) 18.dp else s.dockRoom + 20.dp
            val chromeHidden = mainImeOpen || s.barAway
            val fabShowState = animateFloatAsState(
                if (chromeHidden) 0f else 1f,
                spring(dampingRatio = 0.82f, stiffness = 420f),
                label = "mediaFabWithBar"
            )
            val fabShown by remember { derivedStateOf { fabShowState.value > 0.04f } }
            AnimatedVisibility(
                visible = !isScrollCapturing && mediaFabActive && (!chromeHidden || fabShown),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .comfortableNavBarsPadding()
                    .padding(end = 14.dp, bottom = fabBottom)
                    .graphicsLayer {
                        val f = fabShowState.value
                        translationY = (1f - f) * (fabBottom + 110.dp).toPx()
                        alpha = f.coerceIn(0f, 1f)
                        scaleX = 0.92f + 0.08f * f
                        scaleY = 0.92f + 0.08f * f
                        transformOrigin = TransformOrigin(1f, 1f)
                    },
                enter = fadeIn(tween(160, easing = SpiderMotion.EaseApple)) + slideInVertically(SpiderMotion.SlideInSpring) { it / 2 } + scaleIn(SpiderMotion.SpringBloom, initialScale = 0.82f),
                exit = fadeOut(tween(120, easing = SpiderMotion.EaseExit)) + slideOutVertically(tween(130, easing = SpiderMotion.EaseExit)) { it / 2 } + scaleOut(tween(120), targetScale = 0.86f)
            ) {
                MediaFab(s, tab)
            }

            // Find bar
            if (findOpen && overlaysOn && !isScrollCapturing) {
                FindBar(
                    s = s,
                    tab = activeTab,
                    query = findQuery,
                    onQuery = { findQuery = it; s.find(activeTab, it) },
                    onClose = {
                        findOpen = false; findQuery = ""; s.clearFind(activeTab); keyboard?.hide()
                    }
                )
            }

        }

        // The interface itself: bar, address search, tab overview and sheets
        val darkNow = LocalPalette.current.dark
        blood.slider = { width -> addressSlide(blood, s, activeTab, width) }
        blood.onOrder = { name, about ->
            carryOut(s, activeTab, blood, name, about, onPanel = openPanel, onFind = { findOpen = true }, onBookmark = { bookmarkForm = it }, dark = darkNow)
        }
        if (!s.bare && !isScrollCapturing && s.distractionSession == null) BloodScreen(blood, SpiderUi.SCREEN_FRONT)

        // Window bloom + collapse haptics for every full-screen panel (Tabs, Bookmarks, History, Downloads, Media, Settings)
        val panelView = LocalView.current
        var prevPanelOpen by remember { mutableStateOf(false) }
        val isPanelOpen = panel != null
        LaunchedEffect(isPanelOpen) {
            if (isPanelOpen && !prevPanelOpen) Haptics.fire(panelView, Hx.WINDOW_OPEN)
            else if (!isPanelOpen && prevPanelOpen) Haptics.fire(panelView, Hx.WINDOW_CLOSE)
            prevPanelOpen = isPanelOpen
        }

        // Full screen panels — smooth Apple-grade spring enter + fluid exit with Frame-0 touch pass-through!
        if (overlaysOn) AnimatedVisibility(
            visible = isPanelOpen,
            enter = if (PerfTier.low) fadeIn(tween(90))
                    else slideInVertically(spring(dampingRatio = 0.80f, stiffness = 420f)) { it / 10 } +
                        fadeIn(tween(175, easing = SpiderMotion.EaseApple)) +
                        scaleIn(initialScale = 0.945f, animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f)),
            exit  = if (PerfTier.low) fadeOut(tween(80))
                    else slideOutVertically(tween(140, easing = SpiderMotion.EaseExit)) { it / 12 } +
                        scaleOut(targetScale = 0.965f, animationSpec = tween(135, easing = SpiderMotion.EaseExit)) +
                        fadeOut(tween(135, easing = SpiderMotion.EaseExit))
        ) {
            androidx.compose.runtime.CompositionLocalProvider(LocalWindowInteractive provides isPanelOpen) {
                PanelHost(s = s, panel = shownPanel, onClose = { panel = null }, onPanel = openPanel)
            }
        }

        // Universal In-App Floating PiP & Left-Aligned Audio-Only Pill:
        // Audio Pill hides smoothly whenever ANY UI window, panel, menu, sheet, dialog, or keyboard is open
        // (while the hidden 1dp WebView host stays alive so audio NEVER pauses!).
        val miniTab = s.miniPipTab
        val anyOverlayForAudioPill = isPanelOpen || quickTabs || menu || editing || findOpen || mainImeOpen ||
            s.inlinePlayer || s.wallpaperEditorOpen || s.qualityPrompt != null || s.linkMenu != null ||
            s.siteSecurityTab != null || s.homeShortcutPrompt != null || s.sitePermissionPrompt != null ||
            s.securityWarning != null || s.jsDialog != null || s.screenshot != null || s.distractionSession != null || s.hiddenItemsManagerHost != null ||
            (s.update.visible && s.update.info != null)
        val toolbarCurrentlyHidden = s.barAway
        val panelCoversForPip = isPanelOpen && panel != Panel.Media
        val miniPipVisible = overlaysOn && s.fullscreen == null && s.shotSession == null &&
            miniTab != null && (miniTab.id != tab.id || panelCoversForPip) && miniTab.id != s.splitTabId
        val localVideoPipActive = overlaysOn && s.fullscreen == null && s.shotSession == null &&
            !miniPipVisible && LocalVideoPip.active
        val localVideoAsPip = localVideoPipActive && !LocalVideoPip.audioOnly
        val localVideoAsPill = localVideoPipActive && LocalVideoPip.audioOnly && !anyOverlayForAudioPill && !toolbarCurrentlyHidden
        val spiderAudioAsPill = overlaysOn && s.fullscreen == null && s.shotSession == null &&
            !miniPipVisible && !localVideoPipActive && AudioEngine.hasTrack && !anyOverlayForAudioPill && !toolbarCurrentlyHidden
        val audioPillShowing = (miniPipVisible && s.miniPipAudioOnly && !anyOverlayForAudioPill && !toolbarCurrentlyHidden) ||
            localVideoAsPill || spiderAudioAsPill
        if (s.playerHandoffBlackout || ((s.pipMode || s.pipEntering || LocalVideoPip.expandingFromSystemPip) && LocalVideoPip.active && !LocalVideoPip.audioOnly)) {
            val pipExo = if (LocalVideoPip.active && !LocalVideoPip.audioOnly) LocalVideoPip.player else null
            val isExpandingCover = (s.playerHandoffBlackout || LocalVideoPip.expandingFromSystemPip) && !s.pipMode
            val pipAr = LocalVideoPip.aspectRatio.coerceIn(0.45f, 2.35f)
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                if (pipExo != null) {
                    AndroidView(
                        factory = { c ->
                            android.view.TextureView(c).apply {
                                tag = pipExo
                                pipExo.setVideoTextureView(this)
                            }
                        },
                        update = { tv ->
                            if (tv.tag !== pipExo) {
                                tv.tag = pipExo
                                runCatching { pipExo.setVideoTextureView(tv) }
                            }
                        },
                        modifier = if (isExpandingCover) Modifier.fillMaxWidth().aspectRatio(pipAr) else Modifier.fillMaxSize()
                    )
                }
            }
        } else if (miniPipVisible) {
            MiniPipOverlay(
                s = s,
                pipTab = miniTab,
                hideAudioPill = anyOverlayForAudioPill,
                toolbarHidden = toolbarCurrentlyHidden,
                mediaFabVisible = mediaFabActive && !toolbarCurrentlyHidden,
                onClosePanel = { panel = null }
            )
        } else if (localVideoAsPip) {
            key(LocalVideoPip.attachToken) {
                LocalVideoPipOverlay(
                    bottomClearDp = if (s.onTop) 18.dp else s.dockRoom + 16.dp
                )
            }
        } else if (localVideoAsPill || spiderAudioAsPill) {
            val ctx = LocalContext.current
            val isVidPill = localVideoAsPill
            SpiderUnifiedAudioPill(
                s = s,
                title = if (isVidPill) LocalVideoPip.title else (AudioEngine.activeMeta?.title?.ifBlank { AudioEngine.currentTrack?.title ?: "Spider Browser" } ?: (AudioEngine.currentTrack?.title ?: "Spider Browser")),
                subtitle = if (isVidPill) "Spider Browser" else AudioEngine.activeMeta?.artist.orEmpty().ifBlank { "Spider Browser" },
                thumbBmp = if (isVidPill) LocalVideoPip.thumbBmp else AudioEngine.activeArtwork(LocalContext.current),
                isPlaying = if (isVidPill) LocalVideoPip.isPlaying else AudioEngine.isPlaying,
                isBuffering = if (isVidPill) LocalVideoPip.isBuffering else AudioEngine.isBuffering,
                hasVideo = isVidPill,
                hasNext = if (isVidPill) LocalVideoPip.hasNext else AudioEngine.queue.size > 1,
                mediaFabVisible = mediaFabActive && !toolbarCurrentlyHidden,
                onOpen = {
                    if (isVidPill) {
                        LocalVideoPip.openFullPlayer(ctx)
                    } else {
                        val i = android.content.Intent(ctx, AudioPlayerActivity::class.java)
                            .putExtra(AudioPlayerActivity.EXTRA_OPEN_CURRENT, true)
                            .addFlags(
                                android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                                    android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                                    android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                            )
                        val opts = android.app.ActivityOptions.makeCustomAnimation(ctx, R.anim.spider_fast_enter, R.anim.spider_fast_exit).toBundle()
                        runCatching { ctx.startActivity(i, opts) }.onFailure { runCatching { ctx.startActivity(i) } }
                    }
                },
                onRestorePip = { LocalVideoPip.restoreVideoPip() },
                onTogglePlay = { if (isVidPill) LocalVideoPip.togglePlay() else AudioEngine.togglePlayPause() },
                onNext = { if (isVidPill) LocalVideoPip.playNext() else AudioEngine.skipNext() },
                onDismiss = { if (isVidPill) LocalVideoPip.close() else AudioEngine.stopAndClear(ctx) }
            )
        }

        // Floating Password Autofill / Strong Password Generator Bar (sits cleanly above keyboard)
        val activeAf = s.autofillBanner?.takeIf {
            it.tabId == activeTab.id && !isPanelOpen && !menu && !editing && !s.bare && s.fullscreen == null && !s.inlinePlayer
        }
        PasswordAutofillBar(
            s = s,
            banner = activeAf,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .comfortableNavOrImePadding()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    bottom = if (mainImeOpen || s.onTop || toolbarCurrentlyHidden) 8.dp else s.dockRoom + 12.dp
                )
        )

        // Floating Save / Update Password Prompt Card (top-center, non-blocking)
        val activePwSave = s.pendingPasswordSave?.takeIf {
            !isPanelOpen && !menu && !s.bare && s.fullscreen == null && !s.inlinePlayer
        }
        SavePasswordPromptCard(
            s = s,
            prompt = activePwSave,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(
                    top = if (s.onTop) s.dockRoom + 14.dp else 10.dp,
                    start = 16.dp,
                    end = 16.dp
                )
        )

        s.quickVaultTabId?.let { qvTabId ->
            QuickVaultPickerDialog(
                s = s,
                tabId = qvTabId,
                onDismiss = { s.quickVaultTabId = null }
            )
        }

        // Floating Read-Aloud (TTS) Mini-Bar — appears cleanly when Text-to-Speech is active
        val ttsVisible = !isScrollCapturing && s.tts.active && !isPanelOpen && !menu && !editing && !mainImeOpen && !s.bare && s.fullscreen == null && !s.inlinePlayer
        AnimatedVisibility(
            visible = ttsVisible,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .comfortableNavBarsPadding()
                .padding(
                    bottom = if (s.onTop || toolbarCurrentlyHidden) 14.dp else s.dockRoom + 14.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
            enter = fadeIn(tween(150, easing = SpiderMotion.EaseApple)) + slideInVertically(SpiderMotion.SlideInSpring) { it / 2 } + scaleIn(SpiderMotion.SpringFluid, initialScale = 0.92f),
            exit = fadeOut(tween(115, easing = SpiderMotion.EaseExit)) + slideOutVertically(tween(125, easing = SpiderMotion.EaseExit)) { it / 2 } + scaleOut(tween(115), targetScale = 0.94f)
        ) {
            val ttsStyle = LocalGlassStyle.current
            Row(
                Modifier
                    .widthIn(max = 360.dp)
                    .liquidGlass(Capsule, 1.16f, 0.04f, reactive = true)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GlassIconButton(
                    AppleIcons.ArrowBack, "Previous paragraph",
                    onClick = { s.tts.prev() },
                    size = 32.dp, iconSize = 15.dp, filled = false
                )
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ttsStyle.accent, CircleShape)
                        .clickableHaptic(kind = if (s.tts.playing) Hx.TOGGLE_OFF else Hx.TOGGLE_ON) { s.tts.togglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (s.tts.playing) AppleIcons.Pause else AppleIcons.PlayArrow,
                        if (s.tts.playing) "Pause" else "Play",
                        tint = onAccent(ttsStyle.accent),
                        modifier = Modifier.size(18.dp)
                    )
                }
                GlassIconButton(
                    AppleIcons.ArrowForward, "Next paragraph",
                    onClick = { s.tts.next() },
                    size = 32.dp, iconSize = 15.dp, filled = false
                )
                Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Text(
                        s.tts.title,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${(s.tts.chunkIndex + 1).coerceAtMost(s.tts.totalChunks.coerceAtLeast(1))} / ${s.tts.totalChunks.coerceAtLeast(1)}",
                        color = TextSecondary,
                        fontSize = 10.5.sp,
                        maxLines = 1
                    )
                }
                val spdTxt = if (s.tts.speed == 1f) "1x" else "${s.tts.speed}x"
                Box(
                    Modifier
                        .clip(Capsule)
                        .background(TextPrimary.copy(alpha = 0.10f), Capsule)
                        .clickableHaptic(kind = Hx.TICK) { s.tts.cycleSpeed() }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(spdTxt, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                GlassIconButton(
                    AppleIcons.Close, "Stop reading",
                    onClick = { s.tts.stop() },
                    size = 30.dp, iconSize = 14.dp, filled = false
                )
            }
        }

        // Short notices, on top of the panels
        if (!s.bare && !isScrollCapturing) BloodScreen(blood, SpiderUi.SCREEN_NOTICE)

        bookmarkForm?.let { form ->
            BookmarkEditDialog(
                existing = form.existing,
                privateMode = activeTab.incognito,
                availableFolders = s.bookmarkFoldersFor(activeTab.incognito).toList(),
                onCreateFolder = { name -> s.createBookmarkFolder(name, activeTab.incognito) },
                onDismiss = { bookmarkForm = null },
                onDelete = form.existing?.let { old -> { s.removeBookmark(old, activeTab.incognito); bookmarkForm = null; s.notify("Bookmark removed") } },
                onMove = form.existing?.let { old -> { step ->
                    val marks = if (activeTab.incognito) s.privateBookmarks else s.bookmarks
                    val from = marks.indexOfFirst { it.url == old.url }
                    s.reorderBookmark(from, from + step, activeTab.incognito)
                } },
                onSave = { title, url, folder ->
                    val old = form.existing
                    val done = if (old != null) s.updateBookmark(old, title, url, activeTab.incognito, folder)
                    else s.addCustomBookmark(url, title, activeTab.incognito, folder)
                    if (done) bookmarkForm = null
                }
            )
        }

        // Safari-style Hide Distracting Items HUD & Manager
        s.distractionSession?.let { dc -> DistractionHud(s, dc) }
        s.hiddenItemsManagerHost?.let { hostFilter ->
            HiddenItemsManagerSheet(
                s = s,
                focusHost = hostFilter,
                incognito = s.hiddenItemsManagerIncognito,
                onDismiss = { s.hiddenItemsManagerHost = null }
            )
        }

        // Screenshot preview dialog
        s.shotSession?.let { session -> ShotHud(s, session) }
        s.screenshot?.let { shot -> ShotPreview(s, tab, shot) }

        // Long-press link / image context menu
        if (overlaysOn) s.linkMenu?.let { lm -> LinkContextMenuHost(s, tab, lm) }

        // Site Security & Certificate sheet (lock icon tap)
        if (overlaysOn) s.siteSecurityTab?.let { secTab ->
            SiteSecuritySheet(s = s, tab = secTab, onDismiss = { s.siteSecurityTab = null })
        }

        // Custom Home Screen Shortcut editor (edit name & icon image before pinning)
        if (overlaysOn) s.homeShortcutPrompt?.let { hsp ->
            HomeShortcutEditorDialog(
                prompt = hsp,
                onDismiss = { s.homeShortcutPrompt = null },
                onPin = { label, iconBmp, isCustom ->
                    s.homeShortcutPrompt = null
                    s.pinHomeShortcut(hsp.url, label, iconBmp, isCustom)
                }
            )
        }

        // Per-site permission prompt (Camera / Mic / Location / Notifications)
        s.sitePermissionPrompt?.let { pr -> SitePermissionPromptDialog(pr) }

        // Full-screen security warning (SSL / Safe Browsing / Badware / HTTPS-Only)
        s.securityWarning?.let { w -> SecurityWarningOverlay(w) }

        // JS dialogs
        s.jsDialog?.let { d -> JsDialogHost(s, d) }

        // Download quality sheet
        QualitySheetHost(s)

        // Fullscreen video from WebView (never over the in-app player: it would swallow the controls' touches)
        if (!s.inlinePlayer) s.fullscreen?.let { v ->
            val landscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation ==
                android.content.res.Configuration.ORIENTATION_LANDSCAPE
            val fsAct = LocalContext.current as? android.app.Activity
            val fsWindow = fsAct?.window
            androidx.compose.runtime.DisposableEffect(landscape, fsWindow) {
                val c = fsWindow?.let { androidx.core.view.WindowCompat.getInsetsController(it, it.decorView) }
                c?.systemBarsBehavior =
                    androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (landscape) {
                    // landscape video: no status / navigation bar, the whole screen is the video
                    c?.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                } else {
                    c?.show(androidx.core.view.WindowInsetsCompat.Type.statusBars())
                    if (fsAct != null && SystemNavBarHelper.isGestureNavigation(fsAct)) {
                        c?.hide(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
                    } else {
                        c?.show(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
                    }
                }
                onDispose {
                    c?.show(androidx.core.view.WindowInsetsCompat.Type.statusBars())
                    if (fsAct != null && SystemNavBarHelper.isGestureNavigation(fsAct)) {
                        c?.hide(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
                    } else {
                        c?.show(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
                    }
                }
            }
            AndroidView(
                factory = { FrameLayout(it).apply { setBackgroundColor(android.graphics.Color.BLACK) } },
                // Never draw under the status bar / navigation bar / camera cutout.
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .then(if (landscape) Modifier else Modifier.windowInsetsPadding(WindowInsets.safeDrawing)),
                update = { fl ->
                    if (fl.getChildAt(0) !== v) {
                        fl.removeAllViews()
                        (v.parent as? ViewGroup)?.removeView(v)
                        fl.addView(v, ViewGroup.LayoutParams(-1, -1))
                    }
                }
            )
        }

        if (s.wallpaperEditorOpen) {
            WallpaperEditorModal(
                onDismiss = { s.wallpaperEditorOpen = false },
                onSaved = { msg -> s.wallpaperEditorOpen = false; s.notify(msg) }
            )
        }

        // Update prompt rendered in-tree so it live-renders & refracts the exact screen behind it!
        UpdatePrompt(s.update)

        // Private tab lock: drawn last, so nothing of a private tab shows (or can be tapped) before the phone lock.
        PrivateLockCover(s)
    }
    }
}

/** Covers the screen while a private tab is open but the phone lock has not been passed; asks for it right away. */
@Composable
private fun PrivateLockCover(s: BrowserState) {
    val locked = s.privateLocked
    LaunchedEffect(locked) {
        if (locked) s.requirePrivate(onCancel = { s.leavePrivate() }) { }
    }
    if (!locked) return
    val lockBackdrop = remember { GlassBackdrop() }
    Box(
        Modifier
            .fillMaxSize()
            // Swallows every touch so the page underneath can't be used while locked.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        GlassBackdropHost(lockBackdrop, Modifier.fillMaxSize()) { AppBackground() }
        androidx.compose.runtime.CompositionLocalProvider(
            LocalGlassBackdrop provides lockBackdrop
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .widthIn(max = 360.dp)
                    .liquidWindowDrag(maxPullDp = 44.dp)
                    .liquidGlass(CardShape, 1.2f, 0.04f, reactive = false)
                    .padding(horizontal = 28.dp, vertical = 30.dp)
            ) {
                Box(
                    Modifier.size(76.dp).liquidGlass(CircleShape, 0.95f, reactive = true),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(AppleIcons.Incognito, null, tint = Color(0xFFBF5AF2), modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("Private tabs are locked", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Use your phone lock to continue", color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
                GlassPillButton(
                    "Unlock",
                    onClick = { s.requirePrivate(onCancel = { s.leavePrivate() }) { } },
                    icon = AppleIcons.LockOpen,
                    accent = true
                )
                Spacer(Modifier.height(10.dp))
                GlassPillButton("Back to normal tabs", onClick = { s.cancelPrivateUnlock() })
            }
        }
    }
}

internal val PageCardGap = 14.dp
private val PageCardRadius = 26.dp

/** Non-Compose per-frame state holder for zero-blink 120 FPS pure-GPU keyboard slide. */
internal class ImeSlideTracker {
    var lastOpenImePx: Int = 0
    var sessionActive: Boolean = false
    var tapY: Float = -1f
    var tapViewH: Float = 0f
}

/**
 * One page of the browser. While the link pill is swiped the current page and its
 * neighbour behave like cards: separated by a gap, rounded, the leaving one
 * shrinking slightly and the arriving one growing into place.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PageCard(
    s: BrowserState,
    page: Tab,
    isCurrent: Boolean,
    swiping: Boolean = false,
    revealProgress: Float = 1f,
    liveBackdrop: GlassBackdrop? = null,
    inSplitPane: Boolean = false,
    panelCoversPage: Boolean = false,
    ignoreWebIme: Boolean = false,
    onSearch: () -> Unit,
    onPanel: (Panel) -> Unit,
    onMenu: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val d = s.pageDrag
                val span = size.width + PageCardGap.toPx()
                val f = (abs(d) / span).coerceIn(0f, 1f)
                val dir = if (d > 0f) 1f else -1f
                val rev = revealProgress.coerceIn(0f, 1f)
                val revSc = if (d == 0f && rev < 0.999f) 0.982f + 0.018f * rev else 1f
                val sc = (if (isCurrent) 1f - 0.05f * f else 0.95f + 0.05f * f) * revSc
                translationX = if (isCurrent) d else d - dir * span
                transformOrigin = if (d != 0f) TransformOrigin(if (dir > 0f) 0f else 1f, 0.5f) else TransformOrigin.Center
                scaleX = sc
                scaleY = sc
                alpha = if (d == 0f && rev < 0.999f) 0.86f + 0.14f * rev else 1f
                // Corners only exist while a swipe is in progress.
                clip = d != 0f
                shape = RoundedCornerShape(PageCardRadius.toPx() * minOf(1f, f * 6f))
            }
    ) {
        val cardBgBackdrop = if (page.isHome) LocalWallBackdrop.current ?: remember { GlassBackdrop() } else null
        // Only paint opaque card backdrop while swiping between tabs so normal resting HomePage stays 0 Hz idle!
        if (page.isHome && (!isCurrent || swiping)) {
            AppBackground()
        }
        // Zero-Blink 120 FPS Pure-GPU Keyboard Shift + Floating/Docked Toolbar Inset:
        //  - WebView height stays 100% CONSTANT during keyboard open, typing, and close (0 Chromium Blink
        //    reflows, 0 async surface mismatch, 0 black void, 0 blink!).
        //  - Pure-GPU graphicsLayer translationY glides the website smoothly UP 1:1 with the rising keyboard
        //    and smoothly DOWN 1:1 with the closing keyboard, keeping top-of-page inputs stationary and
        //    lifting bottom/mid inputs (like Gemini / ChatGPT / comment boxes) cleanly above the keyboard.
        //  - Floating toolbar ON  -> toolbar overlaps full-height webpage (zero scroll resize).
        //  - Floating toolbar OFF -> webpage starts cleanly below top bar / ends cleanly above bottom bar.
        val fullBleed = inSplitPane || page.isHome || s.bare || s.fullscreen != null
        // Fixed docked insets when Floating toolbar is OFF: NEVER shifts WebView top/bottom mid-scroll!
        val topBarInset = if (
            !fullBleed && !s.floats && s.onTop
        ) s.dockRoom + 10.dp else 0.dp
        val dockedBottomDp = if (
            !fullBleed && !s.floats && !s.onTop
        ) s.dockRoom + 10.dp else 0.dp
        val imeInsets = WindowInsets.ime
        val imeTargetInsets = WindowInsets.imeAnimationTarget
        val navInsets = WindowInsets.navigationBars
        val imeTracker = remember(page.id) { ImeSlideTracker() }
        val webInsetModifier = if (fullBleed) {
            Modifier
        } else {
            Modifier
                .windowInsetsPadding(
                    WindowInsets.statusBars
                        .union(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                )
                .padding(top = topBarInset)
                .clipToBounds()
                .graphicsLayer {
                    if (ignoreWebIme) {
                        translationY = 0f
                    } else {
                        val rawNavPx = navInsets.getBottom(this)
                        val dockedPx = dockedBottomDp.roundToPx()
                        val navPx = if (dockedPx > 0) maxOf(rawNavPx, ComfortNavBottomMin.roundToPx()) else rawNavPx
                        val restBottomPx = navPx + dockedPx
                        val liveImePx = imeInsets.getBottom(this)
                        val targetImePx = imeTargetInsets.getBottom(this)
                        if (targetImePx > restBottomPx) imeTracker.lastOpenImePx = targetImePx

                        val keyboardActive = liveImePx > navPx + 2 || targetImePx > navPx + 2
                        if (!keyboardActive) {
                            imeTracker.sessionActive = false
                            imeTracker.tapY = -1f
                            translationY = 0f
                        } else {
                            if (!imeTracker.sessionActive) {
                                imeTracker.sessionActive = true
                                val recentTap = (android.os.SystemClock.uptimeMillis() - page.lastUserTouchAt) <= 2_500L
                                imeTracker.tapY = if (recentTap && page.lastTouchY >= 0f) page.lastTouchY else -1f
                                imeTracker.tapViewH = page.lastTouchViewH.takeIf { it > 0f } ?: size.height
                            }
                            val liveOverlapPx = (liveImePx - restBottomPx).coerceAtLeast(0)
                            val fullImePx = maxOf(targetImePx, imeTracker.lastOpenImePx, liveImePx)
                            val maxShiftPx = (fullImePx - restBottomPx).coerceAtLeast(0).toFloat()
                            val targetShift = if (imeTracker.tapY >= 0f && imeTracker.tapViewH > 0f && maxShiftPx > 0f) {
                                val clearance = 96.dp.toPx()
                                val kbTopInWeb = imeTracker.tapViewH - maxShiftPx
                                ((imeTracker.tapY + clearance) - kbTopInWeb).coerceIn(0f, maxShiftPx)
                            } else {
                                0f
                            }
                            val frac = if (maxShiftPx > 0f) (liveOverlapPx.toFloat() / maxShiftPx).coerceIn(0f, 1f) else 0f
                            translationY = -targetShift * frac
                        }
                    }
                }
                .layout { measurable, constraints ->
                    val rawNavPx = navInsets.getBottom(this)
                    val dockedPx = dockedBottomDp.roundToPx()
                    val navPx = if (dockedPx > 0) maxOf(rawNavPx, ComfortNavBottomMin.roundToPx()) else rawNavPx
                    val bottomPx = (navPx + dockedPx)
                        .coerceIn(0, (constraints.maxHeight - 1).coerceAtLeast(0))
                    val childConstraints = constraints.copy(
                        minHeight = (constraints.minHeight - bottomPx).coerceAtLeast(0),
                        maxHeight = (constraints.maxHeight - bottomPx).coerceAtLeast(1)
                    )
                    val placeable = measurable.measure(childConstraints)
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.placeRelative(0, 0)
                    }
                }
        }
        val ownedByMiniPip = (page.id == s.miniPipTabId && (!isCurrent || panelCoversPage)) || (OnlineVideoPip.ownsTab(page.id) && !s.inlinePlayer)
        if (!ownedByMiniPip) {
            WebHost(
                tab = page,
                alpha = if (page.isHome) 0f else 1f,
                liveBackdrop = liveBackdrop,
                modifier = webInsetModifier
            )
        }
        if (s.pullToRefresh && !page.isHome && page.error == null && !s.bare && s.fullscreen == null) {
            val ptrTopOffset = if (!fullBleed && s.onTop && !s.floats) topBarInset + 10.dp
                               else if (!fullBleed && s.onTop) s.dockRoom + 16.dp
                               else 14.dp
            PullToRefreshBadge(
                page = page,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = ptrTopOffset)
            )
        }
        if (page.isHome && cardBgBackdrop != null) {
            androidx.compose.runtime.CompositionLocalProvider(LocalGlassBackdrop provides cardBgBackdrop) {
                LocalBlood.current?.let { BloodStartPage(it, page.incognito) }
            }
        }
        if (page.error != null && !page.isHome) {
            ErrorPage(
                page.error.orEmpty(),
                onAllow = if (page.error.orEmpty().startsWith("Blocked by the adult") && AdultFilter.canAllow(page.url)) {
                    { s.allowAdultSite(page) }
                } else null
            ) {
                if (page.error.orEmpty().startsWith("Blocked")) {
                    // "Page blocked" screen: Go back to the page before it (or the start page).
                    page.error = null
                    s.navigateBack(page)
                } else {
                    s.reloadTab(page)
                }
            }
        }
    }
}


/** Zero-Material3 Liquid Glass pull-to-refresh indicator (composed ONLY when Pull to refresh is enabled). */
@Composable
private fun PullToRefreshBadge(page: Tab, modifier: Modifier = Modifier) {
    val style = LocalGlassStyle.current
    val rawP = page.ptrProgress
    val refreshing = page.ptrRefreshing
    // Clear refreshing state once page load settles (with a brief 420ms minimum visibility & 2.2s safety cap).
    LaunchedEffect(refreshing) {
        if (!refreshing) return@LaunchedEffect
        val started = android.os.SystemClock.uptimeMillis()
        delay(420)
        while (page.progress < 0.99f && android.os.SystemClock.uptimeMillis() - started < 2_200L) {
            delay(120)
        }
        page.ptrRefreshing = false
    }
    val targetP = when {
        refreshing -> 1f
        else -> rawP.coerceIn(0f, 1.30f)
    }
    val animPState = animateFloatAsState(
        targetValue = targetP,
        animationSpec = if (rawP > 0f && !refreshing) {
            spring(dampingRatio = 1f, stiffness = 4800f)
        } else {
            SpiderMotion.SpringBloom
        },
        label = "ptrProgress"
    )
    val visible by remember { derivedStateOf { animPState.value > 0.02f || refreshing } }
    if (!visible) return

    val armed = !refreshing && rawP >= 1f
    val armedPopState = animateFloatAsState(
        if (armed) 1f else 0f,
        SpiderMotion.SpringSnappy,
        label = "ptrArmedPop"
    )
    val accent = style.accent
    Box(
        modifier
            .size(44.dp)
            .graphicsLayer {
                val p = animPState.value.coerceIn(0f, 1.30f)
                val c = p.coerceIn(0f, 1f)
                val pullTravel = 56.dp.toPx() * p
                translationY = -36.dp.toPx() * (1f - c) + pullTravel * 0.56f
                val sc = (0.64f + 0.36f * c) * (1f + 0.08f * armedPopState.value)
                scaleX = sc
                scaleY = sc
                alpha = (c * 1.45f).coerceIn(0f, 1f)
            }
            .groupedSurface(CircleShape, reactive = false)
            .drawWithContent {
                val armedA = armedPopState.value.coerceIn(0f, 1f)
                if (armedA > 0.01f) {
                    drawCircle(accent.copy(alpha = 0.94f * armedA))
                }
                drawContent()
                if (!refreshing) {
                    val prog = animPState.value.coerceIn(0f, 1f)
                    if (prog > 0.02f) {
                        val sw = 2.4.dp.toPx()
                        val inset = sw * 0.5f + 0.8.dp.toPx()
                        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                        drawArc(
                            color = if (armedA > 0.5f) onAccent(accent).copy(alpha = 0.88f) else accent.copy(alpha = 0.92f),
                            startAngle = -90f,
                            sweepAngle = 360f * prog,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = sw,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (refreshing) {
            CircularProgressIndicator(Modifier.size(20.dp), color = accent, strokeWidth = 2.3.dp)
        } else {
            Icon(
                AppleIcons.Refresh,
                contentDescription = "Refresh",
                tint = if (armed) onAccent(accent) else TextPrimary,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        rotationZ = animPState.value * 300f
                    }
            )
        }
    }
}

@Composable
private fun WebHost(
    tab: Tab,
    alpha: Float,
    liveBackdrop: GlassBackdrop? = null,
    modifier: Modifier = Modifier
) {
    val clearBg = LocalPalette.current.bg.toArgb()
    androidx.compose.runtime.DisposableEffect(liveBackdrop, tab.web, alpha, clearBg) {
        val aw = tab.web as? SpiderWebView
        if (liveBackdrop != null && alpha > 0f && aw != null) {
            liveBackdrop.attachWebView(aw, clearBg)
            aw.onBackdropDirty = { settleOnly -> liveBackdrop.scheduleWebSnapshot(settleOnly = settleOnly) }
        } else {
            aw?.onBackdropDirty = null
            liveBackdrop?.attachWebView(null)
        }
        onDispose {
            (tab.web as? SpiderWebView)?.onBackdropDirty = null
            liveBackdrop?.attachWebView(null)
        }
    }
    RegisterWebViewForScrollCapture(tab.web, enabled = alpha > 0.5f && liveBackdrop != null)
    key(tab.id) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply { setBackgroundColor(android.graphics.Color.TRANSPARENT) }
            },
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = alpha },
            update = { fl ->
                fl.visibility = if (alpha == 0f) View.GONE else View.VISIBLE
                val w = tab.web
                if (w == null) { fl.removeAllViews(); return@AndroidView }
                if (fl.getChildAt(0) !== w) {
                    val prevParent = w.parent as? ViewGroup
                    val awRep = w as? SpiderWebView
                    val keepPlaying = !tab.videoPaused && (
                        tab.videoPlaying || tab.audioPlaying ||
                        awRep?.isMediaPlaying == true ||
                        awRep?.backgroundMediaActive == true ||
                        OnlineVideoPip.lastReclaimedWantPlay
                    )
                    if (keepPlaying) awRep?.armSeamlessReparent(3_500L)
                    fl.removeAllViews()
                    prevParent?.removeView(w)
                    fl.addView(w, ViewGroup.LayoutParams(-1, -1))
                    if (keepPlaying) {
                        if (awRep != null) {
                            awRep.ensureSeamlessPlayAfterAttach(wasPlaying = true)
                        } else {
                            runCatching {
                                w.settings.mediaPlaybackRequiresUserGesture = false
                                w.onResume()
                                w.resumeTimers()
                                val resumeJs = "(function(){try{var p=window.__lqPip;if(p&&p.resume)p.resume();}catch(e){}})()"
                                w.evaluateJavascript(resumeJs, null)
                                w.postDelayed({ runCatching { w.evaluateJavascript(resumeJs, null) } }, 160L)
                            }
                        }
                    }
                }
                if (liveBackdrop != null && alpha > 0f) {
                    liveBackdrop.attachWebView(w, clearBg)
                    (w as? SpiderWebView)?.onBackdropDirty = { settleOnly -> liveBackdrop.scheduleWebSnapshot(settleOnly = settleOnly) }
                }
            }
        )
    }
}

/**
 * The exact glyph a toolbar control draws. The Settings toolbox renders the
 * very same artwork so a control looks identical in both places.
 */
@Composable
internal fun ToolbarControlGlyph(
    id: String,
    size: Dp,
    tint: Color = TextPrimary,
    strokeWidth: Dp = 1.9.dp
) {
    when (id) {
        "back" -> SafariGlyph(SafariGlyph.Back, size = size, tint = tint, strokeWidth = strokeWidth)
        "forward" -> SafariGlyph(SafariGlyph.Forward, size = size, tint = tint, strokeWidth = strokeWidth)
        "home" -> SafariGlyph(SafariGlyph.Home, size = size, tint = tint, strokeWidth = strokeWidth)
        "download" -> SafariGlyph(SafariGlyph.Download, size = size, tint = tint, strokeWidth = strokeWidth)
        "bookmark" -> SafariGlyph(SafariGlyph.Bookmark, size = size, tint = tint, strokeWidth = strokeWidth)
        "share" -> SafariGlyph(SafariGlyph.Share, size = size, tint = tint, strokeWidth = strokeWidth)
        "menu" -> SafariGlyph(SafariGlyph.More, size = size, tint = tint, strokeWidth = strokeWidth)
        "newtab" -> Icon(AppleIcons.Add, null, tint = tint, modifier = Modifier.size(size))
        "theme" -> Icon(AppleIcons.Palette, null, tint = tint, modifier = Modifier.size(size))
        "tabs" -> Icon(AppleIcons.Tabs, null, tint = tint, modifier = Modifier.size(size))
        "private" -> Icon(AppleIcons.Incognito, null, tint = tint, modifier = Modifier.size(size))
        "close_tab" -> Icon(AppleIcons.Close, null, tint = tint, modifier = Modifier.size(size))
        "find" -> Icon(AppleIcons.Search, null, tint = tint, modifier = Modifier.size(size))
        "darksite" -> Icon(AppleIcons.DarkMode, null, tint = tint, modifier = Modifier.size(size))
        "reader" -> Icon(AppleIcons.Article, null, tint = tint, modifier = Modifier.size(size))
        "split" -> Icon(AppleIcons.FitScreen, null, tint = tint, modifier = Modifier.size(size))
        "desktop" -> Icon(AppleIcons.DesktopWindows, null, tint = tint, modifier = Modifier.size(size))
        "hide_items" -> Icon(AppleIcons.VisibilityOff, null, tint = tint, modifier = Modifier.size(size))
        "screenshot" -> Icon(AppleIcons.Screenshot, null, tint = tint, modifier = Modifier.size(size))
        "history" -> Icon(AppleIcons.History, null, tint = tint, modifier = Modifier.size(size))
        else -> Icon(AppleIcons.MoreVert, null, tint = tint, modifier = Modifier.size(size))
    }
}

/**
 * Is there a video on this tab worth offering a button for? Normal sites: the page script reports it
 * (videoActive). Instagram runs none of our scripts, so there the address of a reel / post / story
 * itself says it (pure string test, nothing is read from the page).
 */
private fun isUsefulPlayingVideo(tab: Tab): Boolean {
    if (isPureAudioSite(tab.url)) return false
    // The engine shows pages without playing their media, so a video on the page is enough.
    if (tab.pageVideo || YtDlpEngine.isItemUrl(tab.url)) return true
    val playing = tab.videoPlaying || (tab.videoActive && !tab.videoPaused && !tab.audioPlaying)
    if (!playing) return false
    val recentTouch = (android.os.SystemClock.uptimeMillis() - tab.lastUserTouchAt) <= 12_000L
    return PlayerStore.isRealPlayerVideo(
        pageUrl = tab.url,
        title = tab.title,
        width = tab.videoWidth,
        height = tab.videoHeight,
        durSec = tab.videoDurationSec,
        audible = tab.videoAudible,
        recentTouch = recentTouch || tab.videoPlaying
    )
}

private fun isUsefulPlayingAudio(s: BrowserState, tab: Tab): Boolean {
    if (tab.pageAudio && !isUsefulPlayingVideo(tab) && !isDrmAudioHost(tab.url) && s.playableMedia(tab) != null) return true
    if (!tab.audioPlaying || tab.audioPaused || isUsefulPlayingVideo(tab)) return false
    if (isDrmAudioHost(tab.url)) return false
    val dedicated = YtDlpEngine.isQualitySite(tab.url)
    if (!dedicated && tab.audioDurationSec in 1..3) return false
    return s.playableMedia(tab) != null || dedicated || tab.audioDurationSec >= 10
}

/**
 * Show the floating Download / Media button ONLY when useful media is actively playing on [tab]
 * (never for muted loops, UI animations, GIFs, short SFX chimes, DRM audio-only apps, or paused/idle pages).
 */
private fun tabShowsMediaFab(s: BrowserState, tab: Tab): Boolean {
    val allowDl = s.videoDownload && s.downloadFab
    val handsOff = isHandsOffHost(tab.url)
    if (handsOff) {
        return allowDl && (VideoPage.instagramPermalink(tab.url) != null || YtDlpEngine.isItemUrl(tab.url))
    }
    val hasUsefulVideo = isUsefulPlayingVideo(tab)
    val hasUsefulAudio = !hasUsefulVideo && isUsefulPlayingAudio(s, tab)
    if (!hasUsefulVideo && !hasUsefulAudio) return false
    val allowPlay = s.mediaFab && hasUsefulVideo
    val canDl = allowDl && (
        s.playableMedia(tab) != null || YtDlpEngine.isQualitySite(tab.url) || hasUsefulVideo || (hasUsefulAudio && YtDlpEngine.canTry(tab.url))
    )
    return allowPlay || canDl
}

@Composable
private fun MediaFab(s: BrowserState, tab: Tab) {
    val ctx = LocalContext.current
    val handsOff = isHandsOffHost(tab.url)
    val hasUsefulVideo = !handsOff && isUsefulPlayingVideo(tab)
    val hasUsefulAudio = !handsOff && !hasUsefulVideo && isUsefulPlayingAudio(s, tab)
    val url = if (handsOff) null else s.playableMedia(tab)
    val audio = s.playableAudio(tab, url)
    val mime = if (url != null && (url in tab.hlsUrls || isHlsUrl(url))) "application/x-mpegURL" else null
    val allowDl = s.videoDownload && s.downloadFab
    val allowPlay = s.mediaFab && hasUsefulVideo
    val handsOffItem = handsOff && (VideoPage.instagramPermalink(tab.url) != null || YtDlpEngine.isItemUrl(tab.url))
    val blobDl = url == null && allowDl && (handsOffItem || hasUsefulVideo || (hasUsefulAudio && YtDlpEngine.canTry(tab.url)))
    val showDl = allowDl && (handsOffItem || hasUsefulVideo || hasUsefulAudio) && (url != null || blobDl)
    if (!showDl && !allowPlay) return
    Row(
        Modifier
            .liquidWindowDrag(maxPullDp = 36.dp)
            .liquidGlass(Capsule, 1.18f, 0f, reactive = false)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showDl) {
            GlassIconButton(
                AppleIcons.Download, "Download video",
                onClick = { if (url != null) s.download(url, mime) else s.downloadPlayingPage() },
                size = 38.dp, iconSize = 18.dp, filled = false
            )
            if (allowPlay) Spacer(Modifier.width(3.dp))
        }
        if (allowPlay) {
            if (url != null) {
                GlassIconButton(
                    AppleIcons.PlayArrow, "Open in player",
                    onClick = { s.openPlayer(ctx, tab, url, s.effectiveAccent, audio) },
                    size = 40.dp, iconSize = 23.dp, accent = true
                )
            } else {
                // Blob / MSE sites such as YouTube have no direct stream URL. The
                // page video can still be watched in system PiP.
                GlassIconButton(
                    AppleIcons.PlayArrow, "Open in player",
                    onClick = { s.openPlayer(ctx, tab, "blob:spider-page", s.effectiveAccent, null) },
                    size = 40.dp, iconSize = 23.dp, accent = true
                )
            }
        }
    }
}

// ── Three-dot fluid drawer ───────────────────────────────────────────────────

fun menuActionIcon(action: MenuAction): ImageVector = when (action) {
    MenuAction.DOWNLOADS -> AppleIcons.Download
    MenuAction.TABS -> AppleIcons.Tabs
    MenuAction.NEW_TAB -> AppleIcons.Add
    MenuAction.PRIVATE -> AppleIcons.Incognito
    MenuAction.BOOKMARK -> AppleIcons.Bookmark
    MenuAction.HISTORY -> AppleIcons.History
    MenuAction.SHARE -> AppleIcons.Share
    MenuAction.FIND -> AppleIcons.Search
    MenuAction.HOME -> AppleIcons.Home
    MenuAction.DESKTOP -> AppleIcons.DesktopWindows
    MenuAction.DARKSITE -> AppleIcons.DarkMode
    MenuAction.READER -> AppleIcons.Article
    MenuAction.TTS -> AppleIcons.Audiotrack
    MenuAction.PASSWORDS -> AppleIcons.Lock
    MenuAction.PRINT -> AppleIcons.Doc
    MenuAction.SPLIT -> AppleIcons.FitScreen
    MenuAction.ADD_HOME -> AppleIcons.AddHome
    MenuAction.HIDE_ITEMS -> AppleIcons.VisibilityOff
    MenuAction.SCREENSHOT -> AppleIcons.Screenshot
    MenuAction.SETTINGS -> AppleIcons.Settings
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    label: String,
    subtitle: String? = null,
    value: String? = null,
    active: Boolean = false,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    val style = LocalGlassStyle.current
    val dark = LocalPalette.current.dark
    val solidAccent = active || accent
    val iconTint = if (solidAccent) onAccent(style.accent) else TextPrimary
    val rowShape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .then(if (active) Modifier.background(style.accent.copy(alpha = if (dark) 0.20f else 0.12f), rowShape) else Modifier)
            .clickableHaptic(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .then(
                    if (solidAccent) Modifier.background(style.accent, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                label, color = TextPrimary, fontSize = 14.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(subtitle, color = TextSecondary, fontSize = 10.5.sp, maxLines = 1)
            }
        }
        if (value != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .clip(Capsule)
                    .background(
                        if (active) style.accent else (if (dark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.09f)),
                        Capsule
                    )
                    .padding(horizontal = 7.5.dp, vertical = 2.5.dp)
            ) {
                Text(
                    value,
                    color = if (active) onAccent(style.accent) else TextPrimary,
                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
                )
            }
        }
    }
}

internal fun actionValue(s: BrowserState, tab: Tab, action: MenuAction): String? = when (action) {
    MenuAction.DOWNLOADS -> s.downloads.items.count { it.status == DlStatus.RUNNING }
        .takeIf { it > 0 }?.toString()
    MenuAction.TABS -> s.modeTabCount(tab.incognito).coerceAtLeast(1).toString()
    MenuAction.DESKTOP -> if (s.desktopOnFor(tab.url, tab)) "On" else "Off"
    MenuAction.DARKSITE -> if (s.darkOnFor(tab.url, tab)) "On" else "Off"
    MenuAction.SPLIT -> if (s.splitActive) "On" else null
    MenuAction.HIDE_ITEMS -> {
        val v = s.distractions.version
        val c = if (tab.isHome) 0 else s.distractions.countFor(hostOf(tab.url), tab.incognito)
        if (v >= 0 && c > 0) "$c hidden" else null
    }
    else -> null
}

internal fun actionActive(s: BrowserState, tab: Tab, action: MenuAction): Boolean = when (action) {
    MenuAction.DESKTOP -> s.desktopOnFor(tab.url, tab)
    MenuAction.DARKSITE -> s.darkOnFor(tab.url, tab)
    MenuAction.BOOKMARK -> s.isBookmarked(tab.url, tab.incognito)
    MenuAction.TTS -> s.tts.active
    MenuAction.SPLIT -> s.splitActive
    MenuAction.HIDE_ITEMS -> {
        val v = s.distractions.version
        v >= 0 && !tab.isHome && s.distractions.countFor(hostOf(tab.url), tab.incognito) > 0
    }
    else -> false
}

/** The interface running over the pages, for the start page inside a page card. */
internal val LocalBlood = androidx.compose.runtime.staticCompositionLocalOf<BloodUi?> { null }

internal class BookmarkForm(val existing: Bookmark?)

/** Carries out what the interface asks for, see `Ui.order` in ui_state.blood. */
private fun carryOut(
    s: BrowserState, tab: Tab, blood: BloodUi, name: String, about: String,
    onPanel: (Panel) -> Unit, onFind: () -> Unit, onBookmark: (BookmarkForm) -> Unit, dark: Boolean
) {
    val marks = if (tab.incognito) s.privateBookmarks else s.bookmarks
    when (name) {
        "do" -> when (about) {
            "download" -> onPanel(Panel.Downloads)
            "close_tab" -> s.closeCurrentTab()
            "find" -> if (!tab.isHome) onFind()
            else -> MenuAction.byId(about)?.let { performMenuAction(s, tab, it, {}, onPanel, onFind) }
        }
        "back" -> s.navigateBack(tab)
        "forward" -> tab.web?.goForward()
        "reload" -> s.reloadTab(tab)
        "stop" -> s.stopLoading(tab)
        "go", "search" -> s.load(tab, about)
        "tab" -> s.tabs.firstOrNull { it.id == about.toIntOrNull() }?.let { s.selectTab(it) }
        "close" -> s.closeTab(s.tabs.indexOfFirst { it.id == about.toIntOrNull() })
        "flick" -> if (s.swipeTabClose) { Haptics.fire(null, Hx.WARN); s.closeCurrentTab() }
        "unlock" -> s.requirePrivate { blood.tell(SpiderUi.UNLOCKED) }
        "tabs" -> onPanel(Panel.Tabs)
        "fresh" -> {
            val fresh = s.openUserNewTab(tab.incognito)
            if (fresh !== tab) s.editTabId = fresh.id
        }
        "zoom" -> { s.textZoom = about.toIntOrNull() ?: 100; s.applySettings(); s.save() }
        "theme" -> if (tab.incognito) s.notify("Private tabs are always dark") else { s.themeMode = if (dark) ThemeModes.LIGHT else ThemeModes.DARK; s.save() }
        "looks" -> { s.settingsTab = 0; onPanel(Panel.Settings) }
        "report" -> if (tab.isHome) { s.settingsTab = 5; onPanel(Panel.Settings) } else s.siteSecurityTab = tab
        "copy" -> if (tab.url.isNotBlank()) s.copy(tab.url)
        "notice" -> s.snack?.let { n -> s.snack = null; n.onAction?.invoke() }
        "forget" -> { SearchSuggestions.removeSearch(s.act, about); s.notify("Removed from search history") }
        "wallpaper" -> s.wallpaperEditorOpen = true
        "bookmarks" -> onPanel(Panel.Bookmarks)
        "add" -> onBookmark(BookmarkForm(null))
        "edit" -> marks.firstOrNull { it.url == about }?.let { onBookmark(BookmarkForm(it)) }
    }
}

internal fun performMenuAction(
    s: BrowserState,
    tab: Tab,
    action: MenuAction,
    dismiss: () -> Unit,
    onPanel: (Panel) -> Unit,
    onFind: () -> Unit
) {
    when (action) {
        MenuAction.DOWNLOADS -> onPanel(Panel.Downloads)
        MenuAction.TABS -> onPanel(Panel.Tabs)
        MenuAction.NEW_TAB -> { dismiss(); s.openUserNewTab(false) }
        MenuAction.PRIVATE -> { dismiss(); s.requirePrivate { s.openUserNewTab(true) } }
        MenuAction.BOOKMARK -> { if (!tab.isHome) s.toggleBookmark(tab) }
        MenuAction.HISTORY -> onPanel(Panel.History)
        MenuAction.SHARE -> { if (!tab.isHome) s.share(tab.url); dismiss() }
        MenuAction.FIND -> onFind()
        MenuAction.HOME -> {
            s.goHome(tab)
            dismiss()
        }
        MenuAction.DESKTOP -> { dismiss(); s.toggleDesktopForSite(tab) }
        MenuAction.DARKSITE -> { dismiss(); if (!tab.isHome) s.toggleDarkForSite(tab) }
        MenuAction.READER -> { dismiss(); s.readerMode(tab) }
        MenuAction.TTS -> { dismiss(); s.readAloud(tab) }
        MenuAction.PASSWORDS -> { s.settingsTab = 19; onPanel(Panel.Settings) }
        MenuAction.PRINT -> { dismiss(); s.printOrExportPdf(tab) }
        MenuAction.SPLIT -> { dismiss(); if (s.splitActive) s.closeSplitScreen() else s.openSplitScreen() }
        MenuAction.ADD_HOME -> { dismiss(); s.addToHomeScreen(tab) }
        MenuAction.HIDE_ITEMS -> {
            dismiss()
            s.startDistractionMode(tab)
        }
        MenuAction.SCREENSHOT -> {
            dismiss()
            s.captureScreenshot(tab)
        }
        MenuAction.SETTINGS -> onPanel(Panel.Settings)
    }
}

// ── Find bar ─────────────────────────────────────────────────────────────────

@Composable
private fun FindBar(
    s: BrowserState,
    tab: Tab,
    query: String,
    onQuery: (String) -> Unit,
    onClose: () -> Unit
) {
    @Suppress("UNUSED_EXPRESSION")
    s
    GlassLiveWindowLease(active = true)
    Box(
        Modifier
            .fillMaxSize()
            .comfortableNavOrImePadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        UnifiedFindBar(
            query = query,
            onQueryChange = onQuery,
            current = tab.findCurrent,
            total = tab.findTotal,
            onPrev = { s.findNext(tab, false) },
            onNext = { s.findNext(tab, true) },
            onClose = onClose,
            placeholder = "Find in page…",
            swipeDownToDismiss = true
        )
    }
}

// ── Home page (Unified Bookmarks, Frequently Visited & Recent History) ───────

private data class FrequentSite(val host: String, val title: String, val url: String, val visits: Int)

private val SEARCH_ENGINE_HOSTS: Set<String> by lazy {
    buildSet {
        ENGINES.forEach { e ->
            val eh = hostOf(e.url).lowercase().removePrefix("www.").removePrefix("m.")
            if (eh.isNotBlank()) add(eh)
        }
        addAll(
            listOf(
                "google.com", "google.co.in", "google.co.uk", "google.de", "google.fr", "google.ca", "google.com.au",
                "duckduckgo.com", "ddg.gg", "bing.com", "search.brave.com", "startpage.com",
                "ecosia.org", "search.yahoo.com", "yahoo.com", "qwant.com",
                "yandex.com", "yandex.ru", "ya.ru", "baidu.com", "ask.com", "kagi.com", "search.aol.com"
            )
        )
    }
}

/** Excludes search engines from Frequently Visited while still allowing web apps like docs.google.com or play.google.com. */
private val STRIP_SUBDOMAINS = setOf("www", "m", "mobile", "touch", "amp", "old", "new", "web", "wap", "lite", "beta", "app")
private val MULTI_PART_TLDS = setOf("co.in", "co.uk", "com.au", "com.br", "co.jp", "co.kr", "com.mx", "com.tr", "com.sg", "org.in", "org.uk", "ac.in", "ac.uk", "edu.in", "gov.in", "net.in")
private val KEEP_PRODUCT_SUBDOMAINS = setOf(
    "music.youtube.com", "studio.youtube.com",
    "play.google.com", "mail.google.com", "docs.google.com", "drive.google.com",
    "maps.google.com", "translate.google.com", "scholar.google.com", "photos.google.com",
    "gemini.google.com", "classroom.google.com", "calendar.google.com",
    "gist.github.com", "news.ycombinator.com"
)
private val BRAND_SITE_NAMES = mapOf(
    "youtube.com" to "YouTube",
    "youtu.be" to "YouTube",
    "music.youtube.com" to "YT Music",
    "studio.youtube.com" to "YT Studio",
    "github.com" to "GitHub",
    "gist.github.com" to "GitHub Gist",
    "gitlab.com" to "GitLab",
    "chatgpt.com" to "ChatGPT",
    "openai.com" to "OpenAI",
    "claude.ai" to "Claude",
    "gemini.google.com" to "Gemini",
    "play.google.com" to "Play Store",
    "mail.google.com" to "Gmail",
    "docs.google.com" to "Google Docs",
    "drive.google.com" to "Google Drive",
    "maps.google.com" to "Google Maps",
    "translate.google.com" to "Translate",
    "scholar.google.com" to "Scholar",
    "photos.google.com" to "Photos",
    "wikipedia.org" to "Wikipedia",
    "reddit.com" to "Reddit",
    "instagram.com" to "Instagram",
    "facebook.com" to "Facebook",
    "threads.net" to "Threads",
    "threads.com" to "Threads",
    "messenger.com" to "Messenger",
    "whatsapp.com" to "WhatsApp",
    "x.com" to "X",
    "twitter.com" to "X",
    "tiktok.com" to "TikTok",
    "snapchat.com" to "Snapchat",
    "linkedin.com" to "LinkedIn",
    "discord.com" to "Discord",
    "telegram.org" to "Telegram",
    "spotify.com" to "Spotify",
    "netflix.com" to "Netflix",
    "primevideo.com" to "Prime Video",
    "hotstar.com" to "Hotstar",
    "jiocinema.com" to "JioCinema",
    "twitch.tv" to "Twitch",
    "vimeo.com" to "Vimeo",
    "dailymotion.com" to "Dailymotion",
    "stackoverflow.com" to "Stack Overflow",
    "leetcode.com" to "LeetCode",
    "codeforces.com" to "Codeforces",
    "codechef.com" to "CodeChef",
    "geeksforgeeks.org" to "GeeksforGeeks",
    "hackerrank.com" to "HackerRank",
    "flipkart.com" to "Flipkart",
    "myntra.com" to "Myntra",
    "zomato.com" to "Zomato",
    "swiggy.com" to "Swiggy",
    "quora.com" to "Quora",
    "pinterest.com" to "Pinterest",
    "imdb.com" to "IMDb",
    "notion.so" to "Notion",
    "figma.com" to "Figma",
    "canva.com" to "Canva",
    "pornhub.com" to "Pornhub",
    "xvideos.com" to "XVideos",
    "xhamster.com" to "xHamster",
    "xnxx.com" to "XNXX",
    "spankbang.com" to "SpankBang",
    "eporner.com" to "Eporner",
    "redtube.com" to "RedTube",
    "youporn.com" to "YouPorn",
    "news.ycombinator.com" to "Hacker News"
)

/** Normalizes hosts so `m.youtube.com`, `www.youtube.com`, `en.m.wikipedia.org`, `in.pornhub.com` merge cleanly! */
internal fun canonicalFrequentHost(rawHost: String): String {
    var h = rawHost.trim().lowercase(java.util.Locale.US).substringBefore(':').trim('.')
    if (h.isEmpty()) return ""
    if (h.startsWith("www.")) h = h.removePrefix("www.")
    if (h in KEEP_PRODUCT_SUBDOMAINS) return h
    val parts = h.split('.').toMutableList()
    // Strip leading mobile/www/2-letter-region prefixes while keeping at least the registrable domain
    while (parts.size > 2) {
        val lastTwo = "${parts[parts.size - 2]}.${parts[parts.size - 1]}"
        val minParts = if (lastTwo in MULTI_PART_TLDS) 3 else 2
        if (parts.size <= minParts) break
        val first = parts[0]
        val isRegionOrLang = first.length == 2 && first.all { it in 'a'..'z' }
        val isIndexedMirror = (first.startsWith("www") && first.drop(3).all { it.isDigit() })
        if (first in STRIP_SUBDOMAINS || isRegionOrLang || isIndexedMirror) {
            parts.removeAt(0)
        } else {
            break
        }
    }
    return parts.joinToString(".")
}

/** Returns a crisp human-readable brand or registrable domain name (never "M", "En", or "Mobile"!). */
internal fun friendlySiteName(rawHost: String): String {
    val h = canonicalFrequentHost(rawHost)
    if (h.isEmpty()) return rawHost
    BRAND_SITE_NAMES[h]?.let { return it }
    if (h.startsWith("amazon.")) return "Amazon"
    if (h.startsWith("xhamster") && h.contains('.')) return "xHamster"
    if (h.startsWith("xvideos") && h.contains('.')) return "XVideos"
    if (h.startsWith("xnxx") && h.contains('.')) return "XNXX"
    val parts = h.split('.')
    val core = when {
        parts.size >= 3 && "${parts[parts.size - 2]}.${parts[parts.size - 1]}" in MULTI_PART_TLDS ->
            parts[parts.size - 3]
        parts.size >= 2 -> parts[parts.size - 2]
        else -> parts.firstOrNull().orEmpty()
    }
    if (core.isBlank()) return h
    return core.replaceFirstChar { it.uppercaseChar() }
}

private fun isSearchEngineFrequentHost(host: String): Boolean {
    val h = host.lowercase().removePrefix("www.").removePrefix("m.").trim('.')
    if (h.isEmpty()) return true
    if (h in SEARCH_ENGINE_HOSTS) return true
    if (h.startsWith("google.") && h.length <= 15) return true
    if (h.endsWith(".duckduckgo.com") || h.endsWith(".bing.com") || h.endsWith(".startpage.com") ||
        h.endsWith(".ecosia.org") || h.endsWith(".search.yahoo.com") || h.endsWith(".qwant.com")
    ) return true
    return false
}

/** Shared frosted Liquid Glass dialog for adding or editing any Bookmark (Name & Website Link). */
@Composable
internal fun BookmarkEditDialog(
    existing: Bookmark?,
    privateMode: Boolean,
    availableFolders: List<String> = emptyList(),
    initialFolder: String = existing?.folder.orEmpty(),
    onCreateFolder: ((String) -> String?)? = null,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    /** Moves it one place earlier (-1) or later (1) on the start page. */
    onMove: ((Int) -> Unit)? = null,
    onSave: (title: String, url: String, folder: String) -> Unit
) {
    var typedTitle by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var typedUrl by remember(existing) { mutableStateOf(existing?.url.orEmpty()) }
    var chosenFolder by remember(existing, initialFolder) { mutableStateOf(initialFolder) }
    var creatingFolder by remember { mutableStateOf(false) }
    var newFolderDraft by remember { mutableStateOf("") }
    var localFolders by remember(availableFolders) { mutableStateOf(availableFolders) }
    val accent = if (privateMode) Color(0xFFBF5AF2) else LocalGlassStyle.current.accent

    Box(
        Modifier
            .fillMaxSize()
            .background(scrim(0.48f))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .statusBarsPadding()
                .comfortableNavOrImePadding()
                .padding(horizontal = 20.dp)
                .widthIn(max = 368.dp)
                .liquidGlass(CardShape, 1.24f, 0.06f, reactive = false, blurProgress = { 1f })
                .clickable(remember { MutableInteractionSource() }, null) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                when {
                    existing != null -> "Edit bookmark"
                    privateMode -> "Add private bookmark"
                    else -> "Add bookmark"
                },
                color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold
            )

            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Name", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Box(Modifier.fillMaxWidth().glassTile(RoundedCornerShape(12.dp), 0.13f).padding(horizontal = 12.dp, vertical = 9.dp)) {
                    if (typedTitle.isEmpty()) Text("Site name (optional)", color = TextTertiary, fontSize = 13.5.sp)
                    BasicTextField(
                        value = typedTitle,
                        onValueChange = { if (it.length <= 64) typedTitle = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Website link", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Box(Modifier.fillMaxWidth().glassTile(RoundedCornerShape(12.dp), 0.13f).padding(horizontal = 12.dp, vertical = 9.dp)) {
                    if (typedUrl.isEmpty()) Text("https://example.com", color = TextTertiary, fontSize = 13.5.sp)
                    BasicTextField(
                        value = typedUrl,
                        onValueChange = { typedUrl = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimary, fontSize = 13.5.sp),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Folder", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val rootSel = chosenFolder.isEmpty()
                    Row(
                        Modifier
                            .clip(Capsule)
                            .background(if (rootSel) accent else TextPrimary.copy(alpha = 0.09f), Capsule)
                            .clickableHaptic(kind = Hx.TICK) { chosenFolder = "" }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Main", color = if (rootSel) onAccent(accent) else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    localFolders.forEach { fname ->
                        val sel = chosenFolder.equals(fname, ignoreCase = true)
                        Row(
                            Modifier
                                .clip(Capsule)
                                .background(if (sel) accent else TextPrimary.copy(alpha = 0.09f), Capsule)
                                .clickableHaptic(kind = Hx.TICK) { chosenFolder = fname }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(AppleIcons.FolderZip, null, tint = if (sel) onAccent(accent) else accent, modifier = Modifier.size(13.dp))
                            Text(fname, color = if (sel) onAccent(accent) else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                    if (onCreateFolder != null && !creatingFolder) {
                        Row(
                            Modifier
                                .clip(Capsule)
                                .background(accent.copy(alpha = 0.14f), Capsule)
                                .clickableHaptic(kind = Hx.TAP) { creatingFolder = true; newFolderDraft = "" }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(AppleIcons.Add, null, tint = accent, modifier = Modifier.size(13.dp))
                            Text("New", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (creatingFolder && onCreateFolder != null) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.weight(1f).glassTile(RoundedCornerShape(11.dp), 0.13f).padding(horizontal = 10.dp, vertical = 8.dp)) {
                            if (newFolderDraft.isEmpty()) Text("Folder name", color = TextTertiary, fontSize = 13.sp)
                            BasicTextField(
                                value = newFolderDraft,
                                onValueChange = { if (it.length <= 40) newFolderDraft = it },
                                singleLine = true,
                                textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                                cursorBrush = SolidColor(accent),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        GlassPillButton("Add", onClick = {
                            val created = onCreateFolder(newFolderDraft)
                            if (created != null) {
                                if (localFolders.none { it.equals(created, true) }) localFolders = localFolders + created
                                chosenFolder = created
                                creatingFolder = false
                                newFolderDraft = ""
                            }
                        }, accent = true)
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (existing != null && onDelete != null) {
                    GlassIconButton(AppleIcons.Delete, "Delete bookmark", onClick = onDelete, size = 40.dp, iconSize = 18.dp, tint = BadText, filled = true)
                }
                if (existing != null && onMove != null) {
                    GlassIconButton(AppleIcons.ArrowBack, "Move earlier", onClick = { onMove(-1) }, size = 40.dp, iconSize = 17.dp, filled = true)
                    GlassIconButton(AppleIcons.ArrowForward, "Move later", onClick = { onMove(1) }, size = 40.dp, iconSize = 17.dp, filled = true)
                }
                Spacer(Modifier.weight(1f))
                GlassPillButton("Cancel", onClick = onDismiss)
                GlassPillButton("Save", onClick = { onSave(typedTitle, typedUrl, chosenFolder) }, accent = true)
            }
        }
    }
}


// ── Error + dialog overlays ──────────────────────────────────────────────────

@Composable
private fun ErrorPage(message: String, onAllow: (() -> Unit)? = null, onRetry: () -> Unit) {
    val blocked = message.startsWith("Blocked")
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AppBackground()
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 370.dp)
                .liquidWindowDrag(maxPullDp = 42.dp)
                .liquidGlass(CardShape, 1.18f, 0.04f, reactive = false)
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(76.dp).liquidGlass(CircleShape, 0.9f, reactive = true), contentAlignment = Alignment.Center) {
                Icon(if (blocked) AppleIcons.Shield else AppleIcons.ErrorOutline, null, tint = Bad, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text(if (blocked) "Page blocked" else "Can't open this page", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                message.ifBlank { "Check your connection and try again." },
                color = TextTertiary, fontSize = 12.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            GlassPillButton(
                if (blocked) "Go back" else "Try again", onRetry,
                icon = if (blocked) null else AppleIcons.Refresh, accent = true
            )
            if (onAllow != null) {
                Spacer(Modifier.height(10.dp))
                GlassPillButton("Allow this site", onAllow)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Blocked by mistake? You can allow this site.",
                    color = TextTertiary, fontSize = 11.sp, textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LinkContextMenuHost(s: BrowserState, tab: Tab, lm: LinkContextMenuState) {
    val menuView = LocalView.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        Haptics.fire(menuView, Hx.WINDOW_OPEN)
        onDispose { Haptics.fire(menuView, Hx.WINDOW_CLOSE) }
    }
    GlassLiveWindowLease(active = true)
    val enter = remember(lm) { Animatable(0f) }
    LaunchedEffect(lm) { enter.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 520f)) }
    val scrimColor = scrim(0.52f)
    val dragState = rememberGlassWindowDragState()
    val dismiss = { s.linkMenu = null }

    val hasLink = lm.url.isNotBlank()
    val isWebLink = lm.url.startsWith("http://", true) || lm.url.startsWith("https://", true)
    val imageUrl = lm.imageUrl?.takeIf { it.isNotBlank() }
    val isWebImage = imageUrl != null && (imageUrl.startsWith("http://", true) || imageUrl.startsWith("https://", true))
    val previewUrl = if (hasLink) lm.url else imageUrl.orEmpty()
    val isDataPreview = previewUrl.startsWith("data:", true)
    val headerTitle = lm.title.ifBlank {
        if (isDataPreview) "Image" else hostOf(previewUrl).ifBlank { previewUrl }
    }
    val headerSub = if (isDataPreview) "Embedded image" else previewUrl
    val targetTab = s.tabs.firstOrNull { it.id == lm.tabId } ?: tab

    Box(
        Modifier
            .fillMaxSize()
            .drawBehind { drawRect(scrimColor.copy(alpha = scrimColor.alpha * enter.value.coerceIn(0f, 1f))) }
            .clickable(remember { MutableInteractionSource() }, null) { dismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 368.dp)
                .graphicsLayer {
                    val p = enter.value
                    alpha = p.coerceIn(0f, 1f)
                    val sc = 0.91f + 0.09f * p
                    scaleX = sc
                    scaleY = sc
                    translationY = 24.dp.toPx() * (1f - p)
                }
                .liquidWindowTransform(dragState, maxPullDp = 42.dp)
                .liquidGlass(CardShape, 1.22f, 0.05f, reactive = false, blurProgress = { 1f })
                .clickable(remember { MutableInteractionSource() }, null) {}
                .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 12.dp)
        ) {
            GlassGrabber(
                Modifier.liquidWindowHandle(
                    dragState,
                    maxPullDp = 42.dp,
                    dismissDir = LiquidDismissDir.DOWN,
                    dismissThresholdDp = 60.dp,
                    onDismiss = dismiss
                )
            )
            // Header: site badge + title/host + full URL preview + close button
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SiteBadge(hostOf(previewUrl).ifBlank { "Link" }, 34.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        headerTitle,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        headerSub,
                        color = TextTertiary,
                        fontSize = 11.5.sp,
                        lineHeight = 14.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                GlassIconButton(
                    AppleIcons.Close, "Close",
                    onClick = dismiss,
                    size = 32.dp, iconSize = 15.dp, filled = false
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .height(0.5.dp)
                    .background(Separator)
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (hasLink) {
                    if (isWebLink) {
                        MenuRow(
                            icon = AppleIcons.Add,
                            label = "Open link in new tab",
                            accent = true,
                            onClick = { dismiss(); s.openLinkInNewTab(targetTab, lm.url) }
                        )
                        MenuRow(
                            icon = AppleIcons.Tabs,
                            label = "Open link in background tab",
                            accent = true,
                            onClick = { dismiss(); s.openLinkInBackgroundTab(targetTab, lm.url) }
                        )
                    }
                    MenuRow(
                        icon = AppleIcons.Copy,
                        label = "Copy link address",
                        accent = true,
                        onClick = { dismiss(); s.copy(lm.url) }
                    )
                    MenuRow(
                        icon = AppleIcons.Share,
                        label = "Share link",
                        accent = true,
                        onClick = { dismiss(); s.share(lm.url) }
                    )
                    if (isWebLink) {
                        MenuRow(
                            icon = AppleIcons.Download,
                            label = "Download link",
                            accent = true,
                            onClick = { dismiss(); s.downloadLink(targetTab, lm.url, lm.title) }
                        )
                    }
                    if (imageUrl != null) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .height(0.5.dp)
                                .background(Separator)
                        )
                        MenuRow(
                            icon = AppleIcons.Image,
                            label = "Copy image",
                            accent = true,
                            onClick = { dismiss(); s.copyImage(targetTab, imageUrl) }
                        )
                        if (isWebImage) {
                            MenuRow(
                                icon = AppleIcons.Download,
                                label = "Download image",
                                accent = true,
                                onClick = { dismiss(); s.downloadLink(targetTab, imageUrl) }
                            )
                        }
                    }
                } else if (imageUrl != null) {
                    if (isWebImage) {
                        MenuRow(
                            icon = AppleIcons.Add,
                            label = "Open image in new tab",
                            accent = true,
                            onClick = { dismiss(); s.openLinkInNewTab(targetTab, imageUrl) }
                        )
                    }
                    MenuRow(
                        icon = AppleIcons.Image,
                        label = "Copy image",
                        accent = true,
                        onClick = { dismiss(); s.copyImage(targetTab, imageUrl) }
                    )
                    if (isWebImage) {
                        MenuRow(
                            icon = AppleIcons.Copy,
                            label = "Copy image link",
                            accent = true,
                            onClick = { dismiss(); s.copy(imageUrl) }
                        )
                        MenuRow(
                            icon = AppleIcons.Share,
                            label = "Share image link",
                            accent = true,
                            onClick = { dismiss(); s.share(imageUrl) }
                        )
                        MenuRow(
                            icon = AppleIcons.Download,
                            label = "Download image",
                            accent = true,
                            onClick = { dismiss(); s.downloadLink(targetTab, imageUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JsDialogHost(s: BrowserState, d: JsDialogState) {
    val jsView = LocalView.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        Haptics.fire(jsView, Hx.WINDOW_OPEN)
        onDispose { Haptics.fire(jsView, Hx.WINDOW_CLOSE) }
    }
    GlassLiveWindowLease(active = true)
    val style = LocalGlassStyle.current
    var input by remember(d) { mutableStateOf(d.defaultValue) }
    val enter = remember(d) { Animatable(0f) }
    LaunchedEffect(d) { enter.animateTo(1f, spring(dampingRatio = 0.76f, stiffness = 440f)) }
    val scrimColor = scrim(0.58f)
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind { drawRect(scrimColor.copy(alpha = scrimColor.alpha * enter.value.coerceIn(0f, 1f))) }
            .clickable(remember { MutableInteractionSource() }, null) { s.jsDialog = null; d.result(false, null) },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .padding(24.dp)
                .widthIn(max = 390.dp)
                .graphicsLayer {
                    val p = enter.value
                    alpha = p.coerceIn(0f, 1f)
                    val sc = 0.90f + 0.10f * p
                    scaleX = sc
                    scaleY = sc
                }
                .liquidWindowDrag(maxPullDp = 52.dp)
                .liquidGlass(CardShape, 1.22f, reactive = false, blurProgress = { 1f })
                .clickable(remember { MutableInteractionSource() }, null) {}
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(34.dp).glassTile(CircleShape, 0.14f, style.accent), contentAlignment = Alignment.Center) {
                    Icon(AppleIcons.Search, null, tint = style.accent, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(d.title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(d.source, color = TextTertiary, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(d.message, color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
            if (d.isPrompt) {
                Spacer(Modifier.height(12.dp))
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                    cursorBrush = SolidColor(style.accent),
                    visualTransformation = if (d.secret) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = if (d.secret) KeyboardOptions(keyboardType = KeyboardType.NumberPassword) else KeyboardOptions.Default,
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassTile(SmallShape, 0.09f)
                        .padding(12.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                GlassPillButton("Cancel", {
                    s.jsDialog = null; d.result(false, null)
                })
                GlassPillButton("OK", {
                    s.jsDialog = null; d.result(true, input)
                }, accent = true)
            }
        }
    }
}


// ── Universal In-App Floating Mini-PiP (Pro 120 FPS Matrix Resize Engine + 1:1 System PiP Parity) ──

/** Mutable non-Compose matrix holder so pointer hit-testing can invert live GPU transforms with 0 frame lag. */
private class PipTransformBox {
    var drawnX: Float = 0f
    var drawnY: Float = 0f
    var drawnScale: Float = 1f
}

/** Damped elastic rubber-band curve past [minV, maxV] (matches iOS / Android 14 PiP over-stretch feel). */
private fun pipElasticWidth(raw: Float, minV: Float, maxV: Float): Float = when {
    raw < minV -> {
        val over = minV - raw
        minV - minV * 0.10f * (1f - kotlin.math.exp((-over / (minV * 0.36f)).toDouble()).toFloat())
    }
    raw > maxV -> {
        val over = raw - maxV
        maxV + maxV * 0.075f * (1f - kotlin.math.exp((-over / (maxV * 0.36f)).toDouble()).toFloat())
    }
    else -> raw
}

/** Soft magnetic snap within ±10dp of Compact / Medium / Large presets while preserving free continuous sizing. */
private fun pipMagneticSnap(w: Float, minW: Float, compactW: Float, mediumW: Float, largeW: Float, maxW: Float): Float {
    val clamped = w.coerceIn(minW, maxW)
    val presets = floatArrayOf(compactW.coerceIn(minW, maxW), mediumW.coerceIn(minW, maxW), largeW.coerceIn(minW, maxW))
    for (p in presets) {
        if (abs(clamped - p) <= 10f) return p
    }
    return clamped
}

/** Discrete size tier index (0 = Small, 1 = Medium, 2 = Large) for subtle milestone haptic ticks & resize badge. */
private fun pipSizeTier(w: Float, compactW: Float, mediumW: Float, largeW: Float): Int {
    val d0 = abs(w - compactW)
    val d1 = abs(w - mediumW)
    val d2 = abs(w - largeW)
    return when {
        d0 <= d1 && d0 <= d2 -> 0
        d1 <= d2 -> 1
        else -> 2
    }
}

@Composable
private fun PipActionButton(
    contentDescription: String,
    size: Dp,
    hitWidth: Dp = size,
    hitHeight: Dp = size,
    enabled: Boolean = true,
    hapticKind: Hx = Hx.TAP,
    background: Color = Color.Transparent,
    backgroundBrush: Brush? = null,
    borderColor: Color = Color.Transparent,
    borderBrush: Brush? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val view = LocalView.current
    val onClickNow by rememberUpdatedState(onClick)
    val enabledNow by rememberUpdatedState(enabled)
    var pressed by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        if (pressed) 0.87f else 1f,
        if (pressed) SpiderMotion.SpringPress else SpiderMotion.SpringRelease,
        label = "pipBtnScale"
    )
    Box(
        modifier
            .width(maxOf(size, hitWidth))
            .height(maxOf(size, hitHeight))
            .pointerInput(hapticKind) {
                val maxDrift = viewConfiguration.touchSlop * 1.85f
                val maxDriftSq = maxDrift * maxDrift
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (!enabledNow) {
                        while (true) {
                            val ev = awaitPointerEvent(PointerEventPass.Main)
                            val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                            ch.consume()
                            if (!ch.pressed) break
                        }
                        return@awaitEachGesture
                    }
                    pressed = true
                    Haptics.fire(view, Hx.PRESS)
                    val startPos = down.position
                    var validTap = false
                    try {
                        while (true) {
                            val ev = awaitPointerEvent(PointerEventPass.Main)
                            val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                            ch.consume()
                            val dx = ch.position.x - startPos.x
                            val dy = ch.position.y - startPos.y
                            if (!ch.pressed) {
                                validTap = (dx * dx + dy * dy) <= maxDriftSq * 1.6f
                                break
                            }
                            if (dx * dx + dy * dy > maxDriftSq * 2.2f) {
                                pressed = false
                                break
                            }
                        }
                    } finally {
                        pressed = false
                    }
                    if (validTap && enabledNow) {
                        Haptics.fire(view, hapticKind)
                        onClickNow()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(size)
                .graphicsLayer {
                    val sc = scaleState.value
                    scaleX = sc
                    scaleY = sc
                    alpha = if (enabled) 1f else 0.36f
                }
                .clip(CircleShape)
                .then(
                    when {
                        backgroundBrush != null -> Modifier.background(backgroundBrush, CircleShape)
                        background.alpha > 0.005f -> Modifier.background(background, CircleShape)
                        else -> Modifier
                    }
                )
                .then(if (pressed) Modifier.background(Color.White.copy(alpha = 0.24f), CircleShape) else Modifier)
                .then(
                    when {
                        borderBrush != null -> Modifier.border(0.95.dp, borderBrush, CircleShape)
                        borderColor.alpha > 0.01f -> Modifier.border(0.9.dp, borderColor, CircleShape)
                        else -> Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
    }
}

/** Fast (<0.2ms) ambient color extractor for the Audio Pill gradient: picks a rich moody shade from video artwork. */
private fun extractPillAmbientColor(bmp: android.graphics.Bitmap?): Color {
    if (bmp == null || bmp.isRecycled || bmp.width <= 0 || bmp.height <= 0) return Color(0xFF1A2239)
    return runCatching {
        val w = bmp.width
        val h = bmp.height
        val hsv = FloatArray(3)
        var bestR = 0f
        var bestG = 0f
        var bestB = 0f
        var bestW = 0f
        for (gy in 1..6) {
            val py = (h * gy / 7).coerceIn(0, h - 1)
            for (gx in 1..6) {
                val px = (w * gx / 7).coerceIn(0, w - 1)
                val pxColor = bmp.getPixel(px, py)
                val r = android.graphics.Color.red(pxColor)
                val g = android.graphics.Color.green(pxColor)
                val b = android.graphics.Color.blue(pxColor)
                android.graphics.Color.RGBToHSV(r, g, b, hsv)
                val sat = hsv[1]
                val lum = hsv[2]
                if (lum < 0.12f || lum > 0.94f) continue
                val weight = 0.25f + sat * sat * 2.2f + (1f - abs(lum - 0.52f)) * 0.6f
                bestR += r * weight
                bestG += g * weight
                bestB += b * weight
                bestW += weight
            }
        }
        if (bestW <= 0.01f) return@runCatching Color(0xFF1A2239)
        val avgR = (bestR / bestW).roundToInt().coerceIn(0, 255)
        val avgG = (bestG / bestW).roundToInt().coerceIn(0, 255)
        val avgB = (bestB / bestW).roundToInt().coerceIn(0, 255)
        android.graphics.Color.RGBToHSV(avgR, avgG, avgB, hsv)
        // Clamp into a deep, saturated Apple Music ambient tone so white text & icons stay 100% razor-sharp!
        hsv[1] = if (hsv[1] < 0.12f) 0.18f else hsv[1].coerceIn(0.48f, 0.86f)
        hsv[2] = hsv[2].coerceIn(0.32f, 0.46f)
        Color(android.graphics.Color.HSVToColor(hsv))
    }.getOrDefault(Color(0xFF1A2239))
}

/** Splits a video title into crisp primary title + short subtitle (e.g. "Song (Lyrical)" -> "Song" / "Lyrical"). */
private fun splitAudioPillTitle(rawTitle: String, fallbackHost: String): Pair<String, String> {
    val clean = rawTitle.trim()
    if (clean.isEmpty()) return fallbackHost to "Audio"
    val openParen = clean.indexOf('(')
    val closeParen = if (openParen > 2) clean.indexOf(')', openParen + 1) else -1
    if (openParen > 2 && closeParen > openParen + 1) {
        val main = clean.substring(0, openParen).trim().trimEnd('-', '|', '·')
        val inside = clean.substring(openParen + 1, closeParen).trim()
        if (main.length >= 2 && inside.isNotEmpty()) {
            val shortSub = inside.split(' ').take(2).joinToString(" ")
            return main to shortSub
        }
    }
    for (sep in listOf(" - ", " | ", " — ", " – ")) {
        val idx = clean.indexOf(sep)
        if (idx in 2..(clean.length - sep.length - 2)) {
            val main = clean.substring(0, idx).trim()
            val sub = clean.substring(idx + sep.length).trim()
            if (main.length >= 2 && sub.isNotEmpty()) return main to sub
        }
    }
    val prettyHost = fallbackHost.removePrefix("www.").removePrefix("m.").substringBefore('.').replaceFirstChar { it.uppercase() }
    return clean to prettyHost.ifBlank { "Audio" }
}

/** Zero-layout 120 FPS Apple Music / Dynamic Island live waveform (0% GPU/CPU when paused!). */
@Composable
private fun AudioEqualizerBars(
    playing: Boolean,
    color: Color,
    secondaryColor: Color = Color(0xFF5AC8FA),
    modifier: Modifier = Modifier
) {
    if (!playing) {
        Box(
            modifier
                .width(13.5.dp)
                .height(11.dp)
                .drawWithCache {
                    val bw = 2.1.dp.toPx()
                    val gap = 1.7.dp.toPx()
                    val dotH = 2.6.dp.toPx()
                    val cr = CornerRadius(bw * 0.5f, bw * 0.5f)
                    val totalW = bw * 4f + gap * 3f
                    val startX = (size.width - totalW) * 0.5f
                    val topY = (size.height - dotH) * 0.5f
                    val muted = color.copy(alpha = 0.62f)
                    onDrawBehind {
                        for (i in 0..3) {
                            drawRoundRect(
                                color = muted,
                                topLeft = Offset(startX + i * (bw + gap), topY),
                                size = Size(bw, dotH),
                                cornerRadius = cr
                            )
                        }
                    }
                }
        )
        return
    }
    val inf = rememberInfiniteTransition(label = "audioEq")
    val b0 = inf.animateFloat(
        initialValue = 0.26f, targetValue = 0.96f,
        animationSpec = infiniteRepeatable(tween(400, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq0"
    )
    val b1 = inf.animateFloat(
        initialValue = 0.94f, targetValue = 0.24f,
        animationSpec = infiniteRepeatable(tween(510, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val b2 = inf.animateFloat(
        initialValue = 0.36f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(350, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val b3 = inf.animateFloat(
        initialValue = 0.82f, targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(460, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq3"
    )
    Box(
        modifier
            .width(13.5.dp)
            .height(11.dp)
            .drawWithCache {
                val bw = 2.1.dp.toPx()
                val gap = 1.7.dp.toPx()
                val minH = 2.6.dp.toPx()
                val cr = CornerRadius(bw * 0.5f, bw * 0.5f)
                val totalW = bw * 4f + gap * 3f
                val startX = (size.width - totalW) * 0.5f
                val barBrush = Brush.verticalGradient(listOf(secondaryColor, color))
                onDrawBehind {
                    val h0 = (size.height * b0.value).coerceAtLeast(minH)
                    val h1 = (size.height * b1.value).coerceAtLeast(minH)
                    val h2 = (size.height * b2.value).coerceAtLeast(minH)
                    val h3 = (size.height * b3.value).coerceAtLeast(minH)
                    drawRoundRect(barBrush, Offset(startX, (size.height - h0) * 0.5f), Size(bw, h0), cr)
                    drawRoundRect(barBrush, Offset(startX + (bw + gap), (size.height - h1) * 0.5f), Size(bw, h1), cr)
                    drawRoundRect(barBrush, Offset(startX + 2f * (bw + gap), (size.height - h2) * 0.5f), Size(bw, h2), cr)
                    drawRoundRect(barBrush, Offset(startX + 3f * (bw + gap), (size.height - h3) * 0.5f), Size(bw, h3), cr)
                }
            }
    )
}

@Composable
private fun MiniPipOverlay(
    s: BrowserState,
    pipTab: Tab,
    hideAudioPill: Boolean = false,
    toolbarHidden: Boolean = false,
    mediaFabVisible: Boolean = false,
    onClosePanel: () -> Unit
) {
    val style = LocalGlassStyle.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val shape = RoundedCornerShape(20.dp)

    // Smooth System-PiP entrance spring + haptic
    val enterAnim = remember(pipTab.id) { Animatable(0f) }
    LaunchedEffect(pipTab.id) {
        Haptics.fire(view, Hx.WINDOW_OPEN)
        enterAnim.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 520f))
    }

    // Strictly locked video aspect ratio:
    //  - Locked per tab so transient stream/rendition noise NEVER distorts the PiP box during resize.
    //  - Updates smoothly ONLY while idle when the real video aspect shifts > 8% (e.g. Next video 16:9 -> 9:16).
    var isDragging by remember { mutableStateOf(false) }
    var isResizing by remember { mutableStateOf(false) }
    var settlingAnim by remember { mutableStateOf(false) }
    var lockedAspect by remember(pipTab.id) {
        mutableFloatStateOf(
            if (pipTab.videoWidth > 16 && pipTab.videoHeight > 16) {
                (pipTab.videoWidth.toFloat() / pipTab.videoHeight.toFloat()).coerceIn(0.45f, 2.38f)
            } else {
                16f / 9f
            }
        )
    }
    LaunchedEffect(pipTab.videoWidth, pipTab.videoHeight, isResizing, isDragging, settlingAnim) {
        if (isResizing || isDragging || settlingAnim) return@LaunchedEffect
        if (pipTab.videoWidth > 16 && pipTab.videoHeight > 16) {
            val cand = (pipTab.videoWidth.toFloat() / pipTab.videoHeight.toFloat()).coerceIn(0.45f, 2.38f)
            if (abs(cand - lockedAspect) / lockedAspect.coerceAtLeast(0.45f) > 0.08f) {
                lockedAspect = cand
            }
        }
    }
    val aspect by animateFloatAsState(lockedAspect, spring(dampingRatio = 0.88f, stiffness = 420f), label = "miniPipAspect")
    val isPortraitVideo = lockedAspect < 0.85f

    var showControls by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var closingOut by remember { mutableStateOf(false) }
    var resizeBadgeText by remember { mutableStateOf("") }
    // Active corner/edge being held for visual glow feedback: -1/0/+1 on each axis
    var activeResizeX by remember { mutableIntStateOf(0) }
    var activeResizeY by remember { mutableIntStateOf(0) }
    // 0 = normal, -1 = stashed on left edge, 1 = stashed on right edge
    var stashedSide by remember(pipTab.id) { mutableIntStateOf(0) }
    // Remembers which horizontal edge the PiP is docked to (false = left, true = right)
    var dockedRight by remember(pipTab.id) { mutableStateOf(true) }

    // Authoritative 0ms reactive play/next state
    val aw = pipTab.web as? SpiderWebView
    val isPlaying = s.miniPipPlaying
    val isBuffering = s.miniPipBuffering
    val hasNext = s.miniPipHasNext || pipTab.mediaHasNext || aw?.hasNextMedia == true || YtDlpEngine.isYoutubeUrl(pipTab.url) || isPureAudioSite(pipTab.url)

    // Smart auto-hide PiP controls: hides after 2.8s while playing (4.8s when paused) with zero clutter
    LaunchedEffect(showControls, interactionTick, isDragging, isResizing, isPlaying) {
        if (showControls && !isDragging && !isResizing) {
            delay(if (isPlaying) 2_800L else 4_800L)
            showControls = false
        }
    }

    // Animated closing helper (instant audio pause on X, smooth spring collapse on Expand)
    fun animateClose(returnToTab: Boolean, pauseVideo: Boolean) {
        if (closingOut) return
        closingOut = true
        showControls = false
        Haptics.fire(view, if (returnToTab) Hx.WINDOW_OPEN else Hx.WINDOW_CLOSE)
        if (pauseVideo) {
            s.exitMiniPip(returnToTab = false, pauseVideo = true)
            return
        }
        scope.launch {
            enterAnim.animateTo(0f, tween(115))
            if (returnToTab) onClosePanel()
            s.exitMiniPip(returnToTab = returnToTab, pauseVideo = false)
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .comfortableNavBarsPadding()
    ) {
        val padH = 12.dp
        val padV = 12.dp
        val availW = (maxWidth - padH * 2).coerceAtLeast(160.dp)
        val availH = (maxHeight - padV * 2).coerceAtLeast(160.dp)
        val bottomClear = if (s.onTop) 14.dp else s.dockRoom + 18.dp

        // Mathematically Aspect-Locked Bounds:
        //  - Every width in [minW, effectiveMaxW] produces height = width / aspect inside [minHFloor, maxAllowedH].
        //  - Height is NEVER independently clamped -> 0% aspect-ratio distortion at every single size!
        val minHFloor = if (isPortraitVideo) 136.dp else 96.dp
        val minWFloor = if (isPortraitVideo) 124.dp else 168.dp
        val maxAllowedH = (availH - bottomClear - 20.dp).coerceAtLeast(minHFloor)
        val rawMaxW = if (isPortraitVideo) minOf(232.dp, availW * 0.68f) else minOf(364.dp, availW)
        val effectiveMaxW = minOf(rawMaxW, maxAllowedH * aspect).coerceAtLeast(minWFloor)
        val minW = maxOf(minWFloor, minHFloor * aspect).coerceAtMost(effectiveMaxW)
        val compactW = (if (isPortraitVideo) 142.dp else 210.dp).coerceIn(minW, effectiveMaxW)
        val largeW = (if (isPortraitVideo) minOf(216.dp, effectiveMaxW) else minOf(336.dp, effectiveMaxW)).coerceIn(compactW, effectiveMaxW)
        val mediumW = ((compactW + largeW) / 2f).coerceIn(minW, effectiveMaxW)

        // Fixed high-res WebView layout size: WebView NEVER relayouts on resize -> ZERO Chromium surface blink!
        val webBaseW = effectiveMaxW
        val webBaseH = (webBaseW / aspect).coerceAtLeast(1.dp)

        // Restore user's remembered preferred PiP width if saved (else Compact default)
        val initialWDp = remember(pipTab.id, isPortraitVideo) {
            val savedFrac = s.miniPipWidthFrac
            if (savedFrac > 0.1f && !isPortraitVideo) {
                (availW.value * savedFrac).coerceIn(minW.value, effectiveMaxW.value)
            } else {
                compactW.value
            }
        }

        val padHPx = with(density) { padH.toPx() }
        val padVPx = with(density) { padV.toPx() }
        val fullWPx = with(density) { maxWidth.toPx() }
        val fullHPx = with(density) { maxHeight.toPx() }
        val initWPx = with(density) { initialWDp.dp.toPx() }
        val initHPx = initWPx / aspect
        val minXPx = padHPx
        val initMaxXPx = (fullWPx - padHPx - initWPx).coerceAtLeast(minXPx)
        val minYPx = padVPx
        val initMaxYPx = (fullHPx - with(density) { bottomClear.toPx() } - initHPx).coerceAtLeast(minYPx)

        // Zero-blink synchronous visual width + position states (no committedWDp swap -> 0 resize flash!)
        var liveW by remember(pipTab.id) { mutableFloatStateOf(initialWDp) }
        var liveX by remember(pipTab.id) { mutableFloatStateOf(initMaxXPx) }
        var liveY by remember(pipTab.id) { mutableFloatStateOf(initMaxYPx) }
        val wAnim = remember(pipTab.id) { Animatable(initialWDp) }
        val xAnim = remember(pipTab.id) { Animatable(initMaxXPx) }
        val yAnim = remember(pipTab.id) { Animatable(initMaxYPx) }
        val xform = remember(pipTab.id) { PipTransformBox() }

        val drawnWDp = (if (settlingAnim) wAnim.value else liveW)
            .coerceIn(minW.value * 0.85f, effectiveMaxW.value * 1.12f)
        val drawnHDp = (drawnWDp / aspect).coerceAtLeast(40f)

        // Reconcile bounds on screen rotation / toolbar change / portrait switch / stash change
        LaunchedEffect(fullWPx, fullHPx, bottomClear, isPortraitVideo, stashedSide) {
            if (!isDragging && !isResizing && !settlingAnim) {
                val safeW = liveW.coerceIn(minW.value, effectiveMaxW.value)
                val wPx = with(density) { safeW.dp.toPx() }
                val hPx = wPx / aspect
                val mx = (fullWPx - padHPx - wPx).coerceAtLeast(minXPx)
                val my = (fullHPx - with(density) { bottomClear.toPx() } - hPx).coerceAtLeast(minYPx)
                val tx = when (stashedSide) {
                    -1 -> -wPx + with(density) { 28.dp.toPx() }
                    1 -> fullWPx - with(density) { 28.dp.toPx() }
                    else -> if (dockedRight) mx else minXPx
                }
                val ty = liveY.coerceIn(minYPx, my)
                liveW = safeW
                liveX = tx
                liveY = ty
                wAnim.snapTo(safeW)
                xAnim.snapTo(tx)
                yAnim.snapTo(ty)
            }
        }

        // Latest reactive values for zero-restart pointerInput (gestures NEVER cancel mid-resize or rotation!)
        val fullWPxNow by rememberUpdatedState(fullWPx)
        val fullHPxNow by rememberUpdatedState(fullHPx)
        val padHPxNow by rememberUpdatedState(padHPx)
        val availWDpNow by rememberUpdatedState(availW.value)
        val minXPxNow by rememberUpdatedState(minXPx)
        val minYPxNow by rememberUpdatedState(minYPx)
        val bottomClearPxNow by rememberUpdatedState(with(density) { bottomClear.toPx() })
        val minWDpNow by rememberUpdatedState(minW.value)
        val maxWDpNow by rememberUpdatedState(effectiveMaxW.value)
        val compactWDpNow by rememberUpdatedState(compactW.value)
        val mediumWDpNow by rememberUpdatedState(mediumW.value)
        val largeWDpNow by rememberUpdatedState(largeW.value)
        val aspectNow by rememberUpdatedState(aspect)
        val isPortraitNow by rememberUpdatedState(isPortraitVideo)
        val stashedNow by rememberUpdatedState(stashedSide)
        val showControlsNow by rememberUpdatedState(showControls)
        val dockedRightNow by rememberUpdatedState(dockedRight)

        // Zero-blink spring settle: smoothly animates visual size & position while WebView stays untouched at webBaseW!
        fun springSettleResize(targetW: Float, targetX: Float, targetY: Float, persistSize: Boolean) {
            val clampedTargetW = targetW.coerceIn(minWDpNow, maxWDpNow)
            val startW = liveW
            val startX = liveX
            val startY = liveY
            scope.launch {
                settlingAnim = true
                wAnim.snapTo(startW)
                xAnim.snapTo(startX)
                yAnim.snapTo(startY)
                val spec = spring<Float>(dampingRatio = 0.78f, stiffness = 520f)
                val j1 = launch { wAnim.animateTo(clampedTargetW, spec) }
                val j2 = launch { xAnim.animateTo(targetX, spec) }
                val j3 = launch { yAnim.animateTo(targetY, spec) }
                j1.join(); j2.join(); j3.join()
                liveW = clampedTargetW
                liveX = targetX
                liveY = targetY
                settlingAnim = false
                if (persistSize && !isPortraitNow && availWDpNow > 0f) {
                    s.saveMiniPipWidthFrac(clampedTargetW / availWDpNow)
                }
            }
        }

        // Pure position spring (drag release / stash / unstash)
        fun springMoveTo(targetX: Float, targetY: Float) {
            val startW = liveW
            val startX = liveX
            val startY = liveY
            scope.launch {
                settlingAnim = true
                wAnim.snapTo(startW)
                xAnim.snapTo(startX)
                yAnim.snapTo(startY)
                val spec = spring<Float>(dampingRatio = 0.76f, stiffness = 480f)
                val j1 = launch { xAnim.animateTo(targetX, spec) }
                val j2 = launch { yAnim.animateTo(targetY, spec) }
                j1.join(); j2.join()
                liveX = targetX
                liveY = targetY
                settlingAnim = false
            }
        }

        // Keep WebView alive inside 1dp hidden host during Audio-Only mode so audio NEVER stops!
        if (s.miniPipAudioOnly) {
            // Kotlin-driven live metadata & state heartbeat (immune to Chromium hidden-tab setInterval throttling!)
            LaunchedEffect(pipTab.id, s.miniPipAudioOnly) {
                val syncJs = "(function(){try{var p=window.__lqPip;if(p&&p.reportAudio)p.reportAudio(false);}catch(e){}})()"
                while (s.miniPipAudioOnly && s.miniPipTabId == pipTab.id) {
                    delay(800L)
                    runCatching { pipTab.web?.evaluateJavascript(syncJs, null) }
                }
            }
            key(pipTab.id) {
                // Keep WebView at the exact screen size inside a 1dp clipped near-zero-alpha box so
                // Spotify / YouTube Music Desktop layouts & React frames NEVER throttle or unmount!
                val hostW = maxWidth.coerceAtLeast(360.dp)
                val hostH = maxHeight.coerceAtLeast(640.dp)
                val offW = with(density) { hostW.roundToPx() }
                val offH = with(density) { hostH.roundToPx() }
                Box(Modifier.size(1.dp).clipToBounds().graphicsLayer { alpha = 0.01f }) {
                    AndroidView(
                        factory = { ctx ->
                            FrameLayout(ctx).apply {
                                isFocusable = false
                                isFocusableInTouchMode = false
                                descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                            }
                        },
                        modifier = Modifier.requiredSize(hostW, hostH),
                        update = { fl ->
                            val w = pipTab.web ?: return@AndroidView
                            if (fl.getChildAt(0) !== w) {
                                fl.removeAllViews()
                                (w.parent as? ViewGroup)?.removeView(w)
                                fl.addView(w, ViewGroup.LayoutParams(offW, offH))
                                runCatching {
                                    w.settings.mediaPlaybackRequiresUserGesture = false
                                    (w as? SpiderWebView)?.backgroundMediaActive = true
                                    w.onResume()
                                    w.resumeTimers()
                                }
                            }
                        }
                    )
                }
            }
            val ctx = LocalContext.current
            val audioBottom = if (s.onTop) 12.dp else s.dockRoom + 10.dp
            val audioEndPad = if (mediaFabVisible) 76.dp else 12.dp
            val displayTitle = VideoPage.clean(pipTab.title).ifBlank { pipTab.title.ifBlank { hostOf(pipTab.url) } }
            val (fallbackMain, fallbackSub) = remember(displayTitle, pipTab.url) {
                splitAudioPillTitle(displayTitle, hostOf(pipTab.url))
            }
            val pillMainTitle = pipTab.mediaTitle.ifBlank { fallbackMain }
            val pillSubBase = pipTab.mediaArtist.ifBlank { fallbackSub }
            val pillSub = when {
                isBuffering -> "Loading…"
                isPlaying -> pillSubBase
                else -> "Paused"
            }

            // Non-blocking artwork: prefers live MediaSession album cover (Spotify/YTM/SoundCloud/JioSaavn), falls back to video/page thumbnail!
            val artUrl = pipTab.mediaArtUrl
            var thumbTick by remember(pipTab.id) { mutableIntStateOf(0) }
            val lastArtRef = remember(pipTab.id) { arrayOfNulls<android.graphics.Bitmap>(1) }
            val thumbBmp = remember(pipTab.url, artUrl, thumbTick) {
                val live = if (artUrl.startsWith("http", true)) {
                    NotifArt.directThumbOrNull(ctx, artUrl) { view.post { thumbTick++ } }
                } else {
                    NotifArt.thumbOrNull(ctx, pipTab.url) { view.post { thumbTick++ } }
                }
                if (live != null) {
                    lastArtRef[0] = live
                    live
                } else {
                    lastArtRef[0] ?: NotifArt.thumbOrNull(ctx, pipTab.url) { view.post { thumbTick++ } }
                }
            }
            val thumbImage = remember(thumbBmp) { thumbBmp?.asImageBitmap() }
            val ambientColor = remember(thumbBmp) { extractPillAmbientColor(thumbBmp) }
            val pillBrush = remember(ambientColor) {
                val leftTint = androidx.compose.ui.graphics.lerp(ambientColor, Color(0xFF080B12), 0.10f)
                val midTint = androidx.compose.ui.graphics.lerp(ambientColor, Color(0xFF080A11), 0.34f)
                val rightTint = androidx.compose.ui.graphics.lerp(ambientColor, Color(0xFF0A090B), 0.68f)
                Brush.horizontalGradient(
                    0.00f to leftTint,
                    0.50f to midTint,
                    1.00f to rightTint
                )
            }
            val pillRimBrush = remember {
                Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.42f),
                    0.48f to Color.White.copy(alpha = 0.14f),
                    1.0f to Color.White.copy(alpha = 0.28f)
                )
            }

            // Travels WITH the toolbar: hides smoothly on scroll down & pops back with the toolbar on scroll up!
            val audioCardHidden = hideAudioPill || toolbarHidden
            val audioShowAnim = animateFloatAsState(
                if (audioCardHidden) 0f else 1f,
                SpiderMotion.SpringFluid,
                label = "audioCardWithBar"
            )
            val audioCardRendered by remember { derivedStateOf { audioShowAnim.value > 0.03f } }

            if (!audioCardHidden || audioCardRendered) {
                val swipeOffset = remember(pipTab.id) { Animatable(0f) }
                var swipeLiveX by remember(pipTab.id) { mutableFloatStateOf(0f) }
                var swipeDragging by remember(pipTab.id) { mutableStateOf(false) }
                var dismissArmed by remember(pipTab.id) { mutableStateOf(false) }

                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 12.dp, end = audioEndPad, bottom = audioBottom)
                        .widthIn(min = 240.dp, max = 388.dp)
                        .fillMaxWidth()
                        .height(58.dp)
                        .graphicsLayer {
                            val show = audioShowAnim.value.coerceIn(0f, 1f)
                            val x = if (swipeDragging) swipeLiveX else swipeOffset.value
                            val w = size.width.coerceAtLeast(1f)
                            val swipeFrac = (abs(x) / w).coerceIn(0f, 1f)
                            translationX = x
                            translationY = (1f - show) * (audioBottom + 96.dp).toPx()
                            rotationZ = (x / w).coerceIn(-1f, 1f) * 3.0f
                            val sc = 0.92f + 0.08f * show
                            scaleX = sc
                            scaleY = sc
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            alpha = show * (1f - 0.65f * swipeFrac).coerceIn(0.15f, 1f)
                        }
                        .pointerInput(pipTab.id) {
                            val slop = viewConfiguration.touchSlop * 1.2f
                            val tracker = VelocityTracker()
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                tracker.resetTracking()
                                tracker.addPosition(down.uptimeMillis, down.position)
                                var accX = 0f
                                var accY = 0f
                                var dragging = false
                                dismissArmed = false
                                val threshold = (size.width * 0.34f).coerceAtLeast(1f)

                                while (true) {
                                    val ev = awaitPointerEvent(PointerEventPass.Main)
                                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!ch.pressed) break
                                    val dx = ch.position.x - ch.previousPosition.x
                                    val dy = ch.position.y - ch.previousPosition.y
                                    tracker.addPosition(ch.uptimeMillis, ch.position)

                                    if (!dragging) {
                                        if (ch.isConsumed) break
                                        accX += dx
                                        accY += dy
                                        if (abs(accY) > slop && abs(accY) >= abs(accX)) break
                                        if (abs(accX) > slop && abs(accX) > abs(accY) * 1.35f) {
                                            dragging = true
                                            swipeDragging = true
                                            ch.consume()
                                            Haptics.fire(view, Hx.DRAG_START)
                                            scope.launch { swipeOffset.stop() }
                                            swipeLiveX = accX
                                        }
                                    } else {
                                        ch.consume()
                                        val next = (swipeLiveX + dx).coerceIn(-size.width * 1.4f, size.width * 1.4f)
                                        val armedNow = abs(next) >= threshold
                                        if (armedNow && !dismissArmed) Haptics.fire(view, Hx.THRESHOLD)
                                        dismissArmed = armedNow
                                        swipeLiveX = next
                                    }
                                }

                                if (dragging) {
                                    val x = swipeLiveX
                                    val vx = tracker.calculateVelocity().x
                                    val dir = if (x >= 0f) 1f else -1f
                                    val flick = abs(x) > threshold * 0.40f && vx * dir > 580f
                                    dismissArmed = false
                                    scope.launch {
                                        swipeOffset.snapTo(x)
                                        swipeDragging = false
                                        swipeLiveX = 0f
                                        if (abs(x) >= threshold || flick) {
                                            Haptics.fire(view, Hx.WINDOW_CLOSE)
                                            swipeOffset.animateTo(dir * size.width * 1.35f, tween(150, easing = SpiderMotion.EaseExit))
                                            s.exitMiniPip(returnToTab = false, pauseVideo = true)
                                        } else {
                                            Haptics.fire(view, Hx.DRAG_END)
                                            swipeOffset.animateTo(0f, SpiderMotion.SpringFluid)
                                        }
                                    }
                                }
                            }
                        }
                        .shadow(12.dp, Capsule, clip = false)
                        .clip(Capsule)
                        .background(pillBrush, Capsule)
                        .border(0.95.dp, pillRimBrush, Capsule)
                ) {
                    Row(
                        Modifier
                            .fillMaxSize()
                            .padding(start = 7.dp, end = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left + Middle (Circular Artwork + Title + Waveform/Subtitle — tap opens video tab!)
                        Row(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(Capsule)
                                .clickableHaptic(kind = Hx.WINDOW_OPEN) {
                                    onClosePanel()
                                    s.exitMiniPip(returnToTab = true, pauseVideo = false)
                                }
                                .padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Circular artwork thumbnail with crisp subtle glass rim
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
                                    .border(0.85.dp, Color.White.copy(alpha = 0.30f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (thumbImage != null) {
                                    Image(
                                        bitmap = thumbImage,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        AppleIcons.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    pillMainTitle,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.2).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (isBuffering) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(11.dp),
                                            color = Color.White.copy(alpha = 0.88f),
                                            strokeWidth = 1.6.dp
                                        )
                                    } else {
                                        AudioEqualizerBars(
                                            playing = isPlaying && !audioCardHidden,
                                            color = Color.White,
                                            secondaryColor = Color.White.copy(alpha = 0.86f)
                                        )
                                    }
                                    Text(
                                        pillSub,
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Right controls: PiP Restore | Prominent Solid White Play/Pause | Next
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Show PiP restore button ONLY when a real video exists (hidden for pure audio like Spotify!)
                            if (s.miniPipHasVideo) {
                                PipActionButton(
                                    contentDescription = "Switch to video PiP",
                                    size = 32.dp,
                                    hapticKind = Hx.WINDOW_OPEN,
                                    background = Color.Transparent,
                                    onClick = { s.miniPipRestoreFromAudioOnly() }
                                ) {
                                    Icon(
                                        AppleIcons.PictureInPictureAlt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            PipActionButton(
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                size = 40.dp,
                                hapticKind = if (isPlaying) Hx.TOGGLE_OFF else Hx.TOGGLE_ON,
                                background = Color.White,
                                onClick = { s.miniPipTogglePlay() }
                            ) {
                                AnimatedContent(
                                    targetState = if (isBuffering) 2 else if (isPlaying) 1 else 0,
                                    transitionSpec = {
                                        (fadeIn(tween(85)) + scaleIn(SpiderMotion.SpringBloom, initialScale = 0.76f)) togetherWith
                                            (fadeOut(tween(60)) + scaleOut(tween(60), targetScale = 0.76f))
                                    },
                                    label = "audioPillPlayIcon"
                                ) { btnState ->
                                    if (btnState == 2) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color(0xFF0C101A),
                                            strokeWidth = 2.2.dp
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(if (btnState == 1) R.drawable.ic_pip_pause else R.drawable.ic_pip_play),
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(Color(0xFF0C101A)),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }

                            PipActionButton(
                                contentDescription = "Next audio",
                                size = 32.dp,
                                enabled = hasNext,
                                hapticKind = Hx.TAP,
                                background = Color.Transparent,
                                onClick = { s.miniPipPlayNext() }
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_pip_next),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(Color.White),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
            return@BoxWithConstraints
        }

        // Animated lift physics on drag & corner resize (no bottom cross button!)
        val windowScaleState = animateFloatAsState(
            when {
                isDragging -> 1.03f
                isResizing -> 1.015f
                else -> 1f
            },
            spring(dampingRatio = 0.78f, stiffness = 560f),
            label = "pipWinScale"
        )
        val borderAlphaState = animateFloatAsState(
            if (isResizing) 0.92f else 0.24f,
            tween(120),
            label = "pipBorderAlpha"
        )
        val isTinyPip = drawnWDp < 176f
        val isSmallPip = drawnWDp < 228f

        // Floating System-PiP-Grade Window:
        // Outer box sits at exact 1:1 native visual size (crisp 16dp corners, 1dp/2dp border, crisp controls),
        // while inner WebView stays permanently fixed at high-res `webBaseW x webBaseH` and GPU-downscales -> ZERO BLINK!
        Box(
            Modifier
                .size(drawnWDp.dp, drawnHDp.dp)
                .graphicsLayer {
                    val e = enterAnim.value.coerceIn(0f, 1f)
                    val curX = if (settlingAnim) xAnim.value else liveX
                    val curY = if (settlingAnim) yAnim.value else liveY
                    val centerExtra = (0.84f + 0.16f * e) * windowScaleState.value
                    val tx = curX + size.width * (1f - centerExtra) * 0.5f
                    val ty = curY + size.height * (1f - centerExtra) * 0.5f
                    xform.drawnX = tx
                    xform.drawnY = ty
                    xform.drawnScale = centerExtra
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = tx
                    translationY = ty
                    scaleX = centerExtra
                    scaleY = centerExtra
                    shadowElevation = (if (isDragging || isResizing) 22.dp else 14.dp).toPx()
                    this.shape = shape
                    clip = true
                    alpha = e
                }
                .background(Color.Black, shape)
                .drawWithContent {
                    drawContent()
                    val ba = borderAlphaState.value.coerceIn(0f, 1f)
                    val sw = (if (isResizing) 2.dp else 1.dp).toPx()
                    val cr = CornerRadius(20.dp.toPx())
                    drawRoundRect(
                        color = if (isResizing) style.accent.copy(alpha = ba) else Color.White.copy(alpha = ba),
                        cornerRadius = cr,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(sw)
                    )
                }
        ) {
            // 1. Fixed-Layout High-Res WebView + Pure-GPU Supersampled Scaling (0 WebView relayouts -> 0 resize blink!)
            Box(
                Modifier
                    .fillMaxSize()
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .requiredSize(webBaseW, webBaseH)
                        .graphicsLayer {
                            val sc = (drawnWDp / webBaseW.value.coerceAtLeast(1f)).coerceAtLeast(0.2f)
                            scaleX = sc
                            scaleY = sc
                        }
                ) {
                    key(pipTab.id) {
                        AndroidView(
                            factory = { ctx ->
                                FrameLayout(ctx).apply { setBackgroundColor(android.graphics.Color.BLACK) }
                            },
                            modifier = Modifier.fillMaxSize(),
                            update = { fl ->
                                val w = pipTab.web ?: return@AndroidView
                                if (fl.getChildAt(0) !== w) {
                                    fl.removeAllViews()
                                    (w.parent as? ViewGroup)?.removeView(w)
                                    fl.addView(w, ViewGroup.LayoutParams(-1, -1))
                                    runCatching {
                                        w.settings.mediaPlaybackRequiresUserGesture = false
                                        (w as? SpiderWebView)?.backgroundMediaActive = true
                                        (w as? SpiderWebView)?.armBackgroundTransition(4_200L, forcePlaying = true)
                                        w.onResume()
                                        w.resumeTimers()
                                        val js = "(function(){try{var p=window.__lqPip;if(p){p.enter&&p.enter();p.resume&&p.resume();}window.__spiderReport&&window.__spiderReport();}catch(e){}})()"
                                        w.evaluateJavascript(js, null)
                                        w.postDelayed({ runCatching { w.evaluateJavascript("(function(){try{var p=window.__lqPip;if(p&&p.resume)p.resume();}catch(e){}})()", null) } }, 220L)
                                        w.postDelayed({ runCatching { w.evaluateJavascript("(function(){try{var p=window.__lqPip;if(p&&p.resume)p.resume();}catch(e){}})()", null) } }, 620L)
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // 2. Unified Zero-Lag Invariant-Space Gesture Surface (sits UNDER controls -> never blocks Audio/Play/Next!):
            //    - 1-Finger 4-Corner Resize (exact App-Close System PiP feel):
            //        * Hold (120ms) OR pull directly from ANY of the 4 corners -> pins opposite corner & resizes 1:1
            //          smoothly in horizontal, vertical, or diagonal drags (glowing corner arc + haptics!).
            //    - 1-Finger Body Drag -> smooth move + velocity edge-snap + left/right edge stash (NO bottom cross!).
            //    - 2-Finger Pinch-to-Resize (centroid anchor + elastic rubber-band + tier haptics)
            //    - 0ms Instant Tap (controls) + Double-Tap (zero-blink GPU spring Compact <-> Large)
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(pipTab.id) {
                        val tracker = VelocityTracker()
                        val stashPeekPx = with(density) { 28.dp.toPx() }
                        val minSpanPx = with(density) { 36.dp.toPx() }
                        val cornerZoneMaxPx = with(density) { 40.dp.toPx() }
                        val slop = viewConfiguration.touchSlop
                        val cornerHoldMs = 110L
                        var lastTapAtMs = 0L

                        fun toContainer(local: Offset): Offset = Offset(
                            xform.drawnX + local.x * xform.drawnScale,
                            xform.drawnY + local.y * xform.drawnScale
                        )

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (settlingAnim) {
                                liveW = wAnim.value
                                liveX = xAnim.value
                                liveY = yAnim.value
                                settlingAnim = false
                                scope.launch { wAnim.stop(); xAnim.stop(); yAnim.stop() }
                            }
                            val startDownC = toContainer(down.position)
                            var lastFingerC = startDownC
                            val dragStartLiveX = liveX
                            val dragStartLiveY = liveY
                            tracker.resetTracking()
                            tracker.addPosition(down.uptimeMillis, startDownC)

                            // Clean 4-corner hit zones (36dp, capped at 28% W x 34% H so center body always moves PiP!)
                            val curW0Px = with(density) { liveW.dp.toPx() }.coerceAtLeast(1f)
                            val curH0Px = (curW0Px / aspectNow.coerceAtLeast(0.45f)).coerceAtLeast(1f)
                            val vx0 = (down.position.x * xform.drawnScale).coerceIn(0f, curW0Px)
                            val vy0 = (down.position.y * xform.drawnScale).coerceIn(0f, curH0Px)

                            val cBandX = minOf(cornerZoneMaxPx, curW0Px * 0.30f)
                            val cBandY = minOf(cornerZoneMaxPx, curH0Px * 0.34f)
                            val inCornerL = vx0 <= cBandX
                            val inCornerR = vx0 >= curW0Px - cBandX
                            val inCornerT = vy0 <= cBandY
                            val inCornerB = vy0 >= curH0Px - cBandY
                            val isCornerHit = stashedNow == 0 && (inCornerL || inCornerR) && (inCornerT || inCornerB)
                            val cornerDirX = if (inCornerL) -1 else 1
                            val cornerDirY = if (inCornerT) -1 else 1
                            val downAtWall = android.os.SystemClock.uptimeMillis()

                            var moved = false
                            var pinching = false
                            var cornerResizing = false
                            var hitBound = false
                            var lastTier = -1
                            var upTimeMs = down.uptimeMillis

                            // Pinch baseline
                            var pStartSpan = 1f
                            var pStartW = 200f
                            var pRelX = 0.5f
                            var pRelY = 0.5f

                            // 1-Finger 4-Corner resize baseline (exact opposite-corner anchor + 1:1 C1-smooth tracking!)
                            var cAnchorX = 0f
                            var cAnchorY = 0f
                            var cStartFinger = Offset.Zero
                            var cStartW = 200f

                            fun beginCornerResize(fingerC: Offset, fromHold: Boolean) {
                                cornerResizing = true
                                moved = true
                                isDragging = false
                                isResizing = true
                                showControls = false
                                Haptics.fire(view, if (fromHold) Hx.HOLD else Hx.DRAG_START)

                                val curW = liveW
                                val curWPx = with(density) { curW.dp.toPx() }
                                val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                cStartW = curW
                                cStartFinger = fingerC
                                activeResizeX = cornerDirX
                                activeResizeY = cornerDirY
                                cAnchorX = if (cornerDirX < 0) liveX + curWPx else liveX
                                cAnchorY = if (cornerDirY < 0) liveY + curHPx else liveY
                                lastTier = pipSizeTier(curW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                resizeBadgeText = when (lastTier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                            }

                            while (true) {
                                val ev = if (isCornerHit && !moved && !pinching && !cornerResizing) {
                                    val rem = (cornerHoldMs - (android.os.SystemClock.uptimeMillis() - downAtWall)).coerceAtLeast(1L)
                                    val timed = withTimeoutOrNull(rem) { awaitPointerEvent() }
                                    if (timed == null) {
                                        // Held on any of the 4 corners for 120ms -> arm corner resize with crisp haptic!
                                        beginCornerResize(lastFingerC, fromHold = true)
                                        continue
                                    }
                                    timed
                                } else {
                                    awaitPointerEvent()
                                }

                                val pressed = ev.changes.filter { it.pressed }
                                if (pressed.isEmpty()) {
                                    upTimeMs = ev.changes.firstOrNull()?.uptimeMillis ?: android.os.SystemClock.uptimeMillis()
                                    break
                                }

                                if (pressed.size >= 2) {
                                    val c0 = toContainer(pressed[0].position)
                                    val c1 = toContainer(pressed[1].position)
                                    val span = (c0 - c1).getDistance().coerceAtLeast(minSpanPx)
                                    val centroid = (c0 + c1) * 0.5f
                                    ev.changes.forEach { it.consume() }

                                    if (!pinching) {
                                        pinching = true
                                        cornerResizing = false
                                        activeResizeX = 0
                                        activeResizeY = 0
                                        moved = true
                                        isDragging = false
                                        isResizing = true
                                        showControls = false
                                        Haptics.fire(view, Hx.DRAG_START)
                                        if (stashedNow != 0) {
                                            stashedSide = 0
                                            s.miniPipRevive()
                                        }
                                        val curW = liveW
                                        val curWPx = with(density) { curW.dp.toPx() }
                                        val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                        pStartSpan = span
                                        pStartW = curW
                                        pRelX = ((centroid.x - liveX) / curWPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        pRelY = ((centroid.y - liveY) / curHPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        lastTier = pipSizeTier(curW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                    } else {
                                        val rawW = pStartW * (span / pStartSpan)
                                        val elasticW = pipElasticWidth(rawW, minWDpNow, maxWDpNow)
                                        val atBound = rawW <= minWDpNow || rawW >= maxWDpNow
                                        if (atBound && !hitBound) {
                                            hitBound = true
                                            Haptics.fire(view, Hx.THRESHOLD)
                                        } else if (!atBound) {
                                            hitBound = false
                                        }
                                        val tier = pipSizeTier(elasticW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                        if (tier != lastTier) {
                                            lastTier = tier
                                            Haptics.fire(view, Hx.TICK)
                                        }
                                        resizeBadgeText = when (tier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                                        val nextWPx = with(density) { elasticW.dp.toPx() }
                                        val nextHPx = nextWPx / aspectNow.coerceAtLeast(0.45f)
                                        val maxXAllow = (fullWPxNow - padHPxNow * 0.5f - nextWPx).coerceAtLeast(minXPxNow * 0.5f)
                                        val maxYAllow = (fullHPxNow - bottomClearPxNow * 0.6f - nextHPx).coerceAtLeast(minYPxNow)
                                        liveW = elasticW
                                        liveX = (centroid.x - pRelX * nextWPx).coerceIn(minXPxNow * 0.5f, maxXAllow)
                                        liveY = (centroid.y - pRelY * nextHPx).coerceIn(minYPxNow, maxYAllow)
                                    }
                                } else if (cornerResizing) {
                                    val ch = pressed.first()
                                    ch.consume()
                                    val curC = toContainer(ch.position)
                                    val a = aspectNow.coerceAtLeast(0.45f)
                                    // Smooth 1:1 outward corner tracking along horizontal, vertical, AND diagonal pulls!
                                    val u = (curC.x - cStartFinger.x) * cornerDirX
                                    val v = (curC.y - cStartFinger.y) * cornerDirY * a
                                    val denom = abs(u) + abs(v)
                                    val deltaWPx = if (denom > 0.001f) (u * abs(u) + v * abs(v)) / denom else 0f
                                    val deltaWDp = with(density) { deltaWPx.toDp().value }
                                    val rawW = cStartW + deltaWDp
                                    val elasticW = pipElasticWidth(rawW, minWDpNow, maxWDpNow)
                                    val atBound = rawW <= minWDpNow || rawW >= maxWDpNow
                                    if (atBound && !hitBound) {
                                        hitBound = true
                                        Haptics.fire(view, Hx.THRESHOLD)
                                    } else if (!atBound) {
                                        hitBound = false
                                    }
                                    val tier = pipSizeTier(elasticW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                    if (tier != lastTier) {
                                        lastTier = tier
                                        Haptics.fire(view, Hx.TICK)
                                    }
                                    resizeBadgeText = when (tier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                                    val nextWPx = with(density) { elasticW.dp.toPx() }
                                    val nextHPx = nextWPx / a
                                    val maxXAllow = (fullWPxNow - padHPxNow * 0.5f - nextWPx).coerceAtLeast(minXPxNow * 0.5f)
                                    val maxYAllow = (fullHPxNow - bottomClearPxNow * 0.6f - nextHPx).coerceAtLeast(minYPxNow)
                                    val rawX = if (cornerDirX < 0) cAnchorX - nextWPx else cAnchorX
                                    val rawY = if (cornerDirY < 0) cAnchorY - nextHPx else cAnchorY
                                    liveW = elasticW
                                    liveX = rawX.coerceIn(minXPxNow * 0.5f, maxXAllow)
                                    liveY = rawY.coerceIn(minYPxNow, maxYAllow)
                                } else if (!pinching) {
                                    val ch = pressed.first()
                                    val curC = toContainer(ch.position)
                                    lastFingerC = curC
                                    val totalDelta = curC - startDownC
                                    if (!moved && totalDelta.getDistance() > slop) {
                                        if (isCornerHit) {
                                            // Immediate 1-finger corner grab-and-drag -> resizes directly without moving window!
                                            ch.consume()
                                            beginCornerResize(startDownC, fromHold = false)
                                            continue
                                        }
                                        moved = true
                                        isDragging = true
                                        showControls = false
                                        Haptics.fire(view, Hx.DRAG_START)
                                        if (stashedNow != 0) {
                                            stashedSide = 0
                                            s.miniPipRevive()
                                        }
                                    }
                                    if (moved) {
                                        ch.consume()
                                        tracker.addPosition(ch.uptimeMillis, curC)
                                        val curWPx = with(density) { liveW.dp.toPx() }
                                        val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                        val allowLeft = -curWPx * 0.58f
                                        val allowRight = fullWPxNow - curWPx * 0.42f
                                        val maxYDrag = (fullHPxNow - bottomClearPxNow - curHPx).coerceAtLeast(minYPxNow)
                                        liveX = (dragStartLiveX + totalDelta.x).coerceIn(allowLeft, allowRight)
                                        liveY = (dragStartLiveY + totalDelta.y).coerceIn(minYPxNow, maxYDrag)
                                    }
                                }
                            }

                            if (!moved && !pinching && !cornerResizing) {
                                // 0ms instant tap response (NO 300ms double-tap delay!)
                                val tapDuration = upTimeMs - down.uptimeMillis
                                if (tapDuration < 400L) {
                                    if (stashedNow != 0) {
                                        Haptics.fire(view, Hx.TAP)
                                        val curWPx = with(density) { liveW.dp.toPx() }
                                        val rightEdge = (fullWPxNow - padHPxNow - curWPx).coerceAtLeast(minXPxNow)
                                        val snapX = if (stashedNow < 0) minXPxNow else rightEdge
                                        dockedRight = stashedNow > 0
                                        stashedSide = 0
                                        s.miniPipRevive()
                                        springMoveTo(snapX, liveY)
                                    } else {
                                        val nowTap = android.os.SystemClock.uptimeMillis()
                                        val isDoubleTap = (nowTap - lastTapAtMs) in 40L..260L
                                        if (isDoubleTap) {
                                            lastTapAtMs = 0L
                                            showControls = false
                                            Haptics.fire(view, Hx.THRESHOLD)
                                            val targetW = if (liveW < mediumWDpNow) largeWDpNow else compactWDpNow
                                            val targetWPx = with(density) { targetW.dp.toPx() }
                                            val targetHPx = targetWPx / aspectNow.coerceAtLeast(0.45f)
                                            val maxXNext = (fullWPxNow - padHPxNow - targetWPx).coerceAtLeast(minXPxNow)
                                            val maxYNext = (fullHPxNow - bottomClearPxNow - targetHPx).coerceAtLeast(minYPxNow)
                                            val targetX = if (dockedRightNow) maxXNext else minXPxNow
                                            val targetY = liveY.coerceIn(minYPxNow, maxYNext)
                                            springSettleResize(targetW, targetX, targetY, persistSize = true)
                                        } else {
                                            lastTapAtMs = nowTap
                                            Haptics.fire(view, Hx.TAP)
                                            showControls = !showControlsNow
                                            interactionTick++
                                        }
                                    }
                                }
                            } else if (pinching || cornerResizing) {
                                isResizing = false
                                activeResizeX = 0
                                activeResizeY = 0
                                resizeBadgeText = ""
                                Haptics.fire(view, Hx.DRAG_END)
                                val finalW = pipMagneticSnap(liveW, minWDpNow, compactWDpNow, mediumWDpNow, largeWDpNow, maxWDpNow)
                                val finalWPx = with(density) { finalW.dp.toPx() }
                                val finalHPx = finalWPx / aspectNow.coerceAtLeast(0.45f)
                                val maxXNext = (fullWPxNow - padHPxNow - finalWPx).coerceAtLeast(minXPxNow)
                                val maxYNext = (fullHPxNow - bottomClearPxNow - finalHPx).coerceAtLeast(minYPxNow)
                                val curWPx = with(density) { liveW.dp.toPx() }
                                val snapRight = (liveX + curWPx / 2f) >= fullWPxNow / 2f
                                dockedRight = snapRight
                                val snapX = if (snapRight) maxXNext else minXPxNow
                                val snapY = liveY.coerceIn(minYPxNow, maxYNext)
                                springSettleResize(finalW, snapX, snapY, persistSize = true)
                            } else if (moved) {
                                val vel = tracker.calculateVelocity()
                                isDragging = false
                                val curWPx = with(density) { liveW.dp.toPx() }
                                val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                val maxXNext = (fullWPxNow - padHPxNow - curWPx).coerceAtLeast(minXPxNow)
                                val maxYNext = (fullHPxNow - bottomClearPxNow - curHPx).coerceAtLeast(minYPxNow)
                                val curX = liveX
                                val curY = liveY.coerceIn(minYPxNow, maxYNext)
                                val stashLeft = curX < -curWPx * 0.28f || (curX < minXPxNow + 8f && vel.x < -1200f)
                                val stashRight = curX > fullWPxNow - curWPx * 0.72f || (curX > maxXNext - 8f && vel.x > 1200f)
                                val targetX = when {
                                    stashLeft -> {
                                        stashedSide = -1
                                        dockedRight = false
                                        Haptics.fire(view, Hx.TICK)
                                        -curWPx + stashPeekPx
                                    }
                                    stashRight -> {
                                        stashedSide = 1
                                        dockedRight = true
                                        Haptics.fire(view, Hx.TICK)
                                        fullWPxNow - stashPeekPx
                                    }
                                    else -> {
                                        stashedSide = 0
                                        Haptics.fire(view, Hx.DRAG_END)
                                        val mid = curX + curWPx / 2f + vel.x * 0.08f
                                        val toRight = mid >= fullWPxNow / 2f
                                        dockedRight = toRight
                                        if (toRight) maxXNext else minXPxNow
                                    }
                                }
                                springMoveTo(targetX, curY)
                            }
                        }
                    }
            )

            // 3. Edge-Stash Chevron Indicator
            AnimatedVisibility(
                visible = stashedSide != 0,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(100)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.70f))
                ) {
                    Icon(
                        if (stashedSide < 0) AppleIcons.ChevronRight else AppleIcons.ArrowBack,
                        "Unstash PiP",
                        tint = Color.White,
                        modifier = Modifier
                            .align(if (stashedSide < 0) Alignment.CenterEnd else Alignment.CenterStart)
                            .padding(horizontal = 5.dp)
                            .size(18.dp)
                    )
                }
            }

            // 4. Active Corner Glow Arc (invisible at rest — appears ONLY during corner hold-resize!)
            if (isResizing && activeResizeX != 0 && activeResizeY != 0 && stashedSide == 0) {
                val cornerAlign = when {
                    activeResizeX < 0 && activeResizeY < 0 -> Alignment.TopStart
                    activeResizeX > 0 && activeResizeY < 0 -> Alignment.TopEnd
                    activeResizeX < 0 && activeResizeY > 0 -> Alignment.BottomStart
                    else -> Alignment.BottomEnd
                }
                val arcShape = when {
                    activeResizeX < 0 && activeResizeY < 0 -> RoundedCornerShape(topStart = 14.dp)
                    activeResizeX > 0 && activeResizeY < 0 -> RoundedCornerShape(topEnd = 14.dp)
                    activeResizeX < 0 && activeResizeY > 0 -> RoundedCornerShape(bottomStart = 14.dp)
                    else -> RoundedCornerShape(bottomEnd = 14.dp)
                }
                Box(
                    Modifier
                        .align(cornerAlign)
                        .padding(3.dp)
                        .size(20.dp)
                        .border(2.5.dp, style.accent, arcShape)
                )
            }

            // 5. Live Size Tier Pill (shown ONLY while actively pinching or corner/border hold-resizing)
            AnimatedVisibility(
                visible = isResizing && resizeBadgeText.isNotEmpty() && stashedSide == 0,
                enter = fadeIn(tween(90)) + scaleIn(initialScale = 0.85f),
                exit = fadeOut(tween(120)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 7.dp)
            ) {
                Text(
                    resizeBadgeText,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(Capsule)
                        .background(Color.Black.copy(alpha = 0.64f), Capsule)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            // 5b. Subtle centered frosted loading indicator while buffering & controls are hidden
            AnimatedVisibility(
                visible = isBuffering && !showControls && !isResizing && stashedSide == 0,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(110)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF121726).copy(alpha = 0.76f), CircleShape)
                        .border(0.85.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(Modifier.size(19.dp), color = Color.White, strokeWidth = 2.2.dp)
                }
            }

            // 6. Floating PiP Controls (Top-Left Expand, Top-Right Close, Bottom-Center 3-Button Frosted Pill)
            //    Auto-hides cleanly (2.8s playing / 4.8s paused) and uses generous hit areas so even tiny PiP taps never miss!
            AnimatedVisibility(
                visible = showControls && !isResizing && stashedSide == 0,
                enter = fadeIn(tween(130, easing = SpiderMotion.EaseApple)) +
                    scaleIn(SpiderMotion.SpringBloom, initialScale = 0.96f),
                exit = fadeOut(tween(125, easing = SpiderMotion.EaseExit)),
                modifier = Modifier.fillMaxSize()
            ) {
                val isUltraNarrow = drawnWDp < 156f
                val cornerVisual = when { isUltraNarrow -> 26.dp; isTinyPip -> 28.dp; isSmallPip -> 32.dp; else -> 36.dp }
                val cornerHit = when { isUltraNarrow -> 36.dp; isTinyPip -> 40.dp; isSmallPip -> 42.dp; else -> 46.dp }
                val cornerIcon = when { isUltraNarrow -> 13.5.dp; isTinyPip -> 15.dp; isSmallPip -> 16.5.dp; else -> 18.dp }
                val cornerInset = if (isUltraNarrow || isTinyPip) 2.dp else 4.dp

                val pillH = when { isUltraNarrow -> 36.dp; isTinyPip -> 40.dp; isSmallPip -> 44.dp; else -> 50.dp }
                val playVisual = when { isUltraNarrow -> 30.dp; isTinyPip -> 34.dp; isSmallPip -> 38.dp; else -> 42.dp }
                val sideHitW = when { isUltraNarrow -> 33.dp; isTinyPip -> 38.dp; isSmallPip -> 44.dp; else -> 52.dp }
                val playHitW = when { isUltraNarrow -> 34.dp; isTinyPip -> 38.dp; isSmallPip -> 42.dp; else -> 48.dp }
                val sideIcon = when { isUltraNarrow -> 14.5.dp; isTinyPip -> 16.5.dp; isSmallPip -> 18.5.dp; else -> 20.5.dp }
                val playIcon = when { isUltraNarrow -> 15.5.dp; isTinyPip -> 17.5.dp; isSmallPip -> 19.5.dp; else -> 21.5.dp }
                val pillBottomPad = when { isUltraNarrow -> 5.dp; isTinyPip -> 6.dp; isSmallPip -> 8.dp; else -> 10.dp }

                val glassFill = remember {
                    Brush.verticalGradient(
                        0f to Color(0xFF283456).copy(alpha = 0.84f),
                        0.55f to Color(0xFF1A2239).copy(alpha = 0.88f),
                        1f to Color(0xFF121726).copy(alpha = 0.92f)
                    )
                }
                val glassRim = remember {
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.44f),
                        0.48f to Color.White.copy(alpha = 0.16f),
                        1f to Color.White.copy(alpha = 0.28f)
                    )
                }
                val blueFill = remember(style.accent) {
                    val lit = androidx.compose.ui.graphics.lerp(style.accent, Color.White, 0.14f)
                    val deep = androidx.compose.ui.graphics.lerp(style.accent, Color.Black, 0.10f)
                    Brush.verticalGradient(0f to lit, 0.55f to style.accent, 1f to deep)
                }
                val blueRim = remember {
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.55f),
                        0.5f to Color.White.copy(alpha = 0.14f),
                        1f to Color.White.copy(alpha = 0.22f)
                    )
                }

                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.34f),
                                0.42f to Color.Black.copy(alpha = 0.08f),
                                1f to Color.Black.copy(alpha = 0.48f)
                            )
                        )
                ) {
                    // Top-Left: Frosted Glass Expand Circle (oversized 40-46dp corner hit zone!)
                    PipActionButton(
                        contentDescription = "Expand video",
                        size = cornerVisual,
                        hitWidth = cornerHit,
                        hitHeight = cornerHit,
                        hapticKind = Hx.WINDOW_OPEN,
                        backgroundBrush = glassFill,
                        borderBrush = glassRim,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = cornerInset, top = cornerInset),
                        onClick = { animateClose(returnToTab = true, pauseVideo = false) }
                    ) {
                        Icon(AppleIcons.Fullscreen, null, tint = Color.White, modifier = Modifier.size(cornerIcon))
                    }

                    // Top-Right: Frosted Glass Close Circle (oversized 40-46dp corner hit zone!)
                    PipActionButton(
                        contentDescription = "Close PiP",
                        size = cornerVisual,
                        hitWidth = cornerHit,
                        hitHeight = cornerHit,
                        hapticKind = Hx.WINDOW_CLOSE,
                        backgroundBrush = glassFill,
                        borderBrush = glassRim,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = cornerInset, top = cornerInset),
                        onClick = { animateClose(returnToTab = false, pauseVideo = true) }
                    ) {
                        Icon(AppleIcons.Close, null, tint = Color.White, modifier = Modifier.size(cornerIcon))
                    }

                    // Bottom-Center: Compact 3-Button Frosted Glass Capsule [Audio | Apple Blue Play/Pause | Next]
                    Row(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 6.dp, end = 6.dp, bottom = pillBottomPad)
                            .height(pillH)
                            .shadow(10.dp, Capsule, clip = false)
                            .clip(Capsule)
                            .background(glassFill, Capsule)
                            .border(0.95.dp, glassRim, Capsule)
                            .padding(horizontal = if (isUltraNarrow) 2.dp else 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Audio-Only Mode (full-height generous hit slot!)
                        PipActionButton(
                            contentDescription = "Audio only",
                            size = sideHitW.coerceAtMost(pillH - 4.dp),
                            hitWidth = sideHitW,
                            hitHeight = pillH,
                            hapticKind = Hx.TOGGLE_ON,
                            background = Color.Transparent,
                            onClick = {
                                showControls = false
                                s.miniPipEnterAudioOnly()
                            }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_pip_audio),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(sideIcon)
                            )
                        }

                        // Center: Prominent Apple System Blue Play / Pause Circle
                        PipActionButton(
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            size = playVisual,
                            hitWidth = playHitW,
                            hitHeight = pillH,
                            hapticKind = if (isPlaying) Hx.TOGGLE_OFF else Hx.TOGGLE_ON,
                            backgroundBrush = blueFill,
                            borderBrush = blueRim,
                            onClick = {
                                interactionTick++
                                s.miniPipTogglePlay()
                            }
                        ) {
                            AnimatedContent(
                                targetState = if (isBuffering) 2 else if (isPlaying) 1 else 0,
                                transitionSpec = {
                                    (fadeIn(tween(85)) + scaleIn(SpiderMotion.SpringBloom, initialScale = 0.76f)) togetherWith
                                        (fadeOut(tween(60)) + scaleOut(tween(60), targetScale = 0.76f))
                                },
                                label = "pipPlayIcon"
                            ) { btnState ->
                                if (btnState == 2) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(playIcon),
                                        color = onAccent(style.accent),
                                        strokeWidth = 2.2.dp
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(if (btnState == 1) R.drawable.ic_pip_pause else R.drawable.ic_pip_play),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(onAccent(style.accent)),
                                        modifier = Modifier.size(playIcon)
                                    )
                                }
                            }
                        }

                        // Right: Next Video (full-height generous hit slot!)
                        PipActionButton(
                            contentDescription = "Next video",
                            size = sideHitW.coerceAtMost(pillH - 4.dp),
                            hitWidth = sideHitW,
                            hitHeight = pillH,
                            enabled = hasNext,
                            hapticKind = Hx.TAP,
                            background = Color.Transparent,
                            onClick = {
                                interactionTick++
                                s.miniPipPlayNext()
                            }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_pip_next),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(sideIcon)
                            )
                        }
                    }
                }
            }
        }
    }
}


/**
 * GPU-native 120 FPS In-App Floating Video PiP for Spider Player (`LocalVideoPip`):
 *  - Preserves EXACT screen-space position & size when silently converted from External System PiP
 *    (zero jump, zero controls flash, zero black frame via 1-VSync `TextureView` handoff).
 *  - Full feature parity with `MiniPipOverlay`:
 *      * 1-Finger 4-Corner Resize (hold 110ms OR grab-drag ANY of the 4 corners -> opposite corner pinned,
 *        glowing accent corner arc, Small/Medium/Large live size badge, elastic rubber-band, haptics!)
 *      * 2-Finger Pinch-to-Resize (centroid-anchored + elastic bounds + tier haptics)
 *      * 1-Finger Body Drag + VelocityTracker fling + spring edge-dock + left/right edge-stash
 *      * Instant Tap (controls) + Double-Tap (expand to Spider Video Player)
 */
@Composable
internal fun LocalVideoPipOverlay(
    bottomClearDp: Dp = 92.dp
) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val style = LocalGlassStyle.current
    val scope = rememberCoroutineScope()
    val exo = LocalVideoPip.player ?: return
    val isPlaying = LocalVideoPip.isPlaying
    val isBuffering = LocalVideoPip.isBuffering
    val hasNext = LocalVideoPip.hasNext
    val aspect by animateFloatAsState(
        LocalVideoPip.aspectRatio.coerceIn(0.55f, 2.25f),
        SpiderMotion.SpringFluid,
        label = "localPipAspect"
    )
    val isPortraitVideo = aspect < 0.92f

    // Consume silent adoption ONCE on mount: External -> Internal PiP mounts seamlessly in-place!
    val silentAdopt = remember { LocalVideoPip.consumeSilentAdopt() }
    var showControls by remember { mutableStateOf(!silentAdopt) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }
    var isResizing by remember { mutableStateOf(false) }
    var settlingAnim by remember { mutableStateOf(false) }
    var activeResizeX by remember { mutableIntStateOf(0) }
    var activeResizeY by remember { mutableIntStateOf(0) }
    var resizeBadgeText by remember { mutableStateOf("") }
    var dockedRight by remember { mutableStateOf(LocalVideoPip.savedDockedRight) }
    var stashedSide by remember { mutableIntStateOf(if (silentAdopt) 0 else LocalVideoPip.savedStashedSide) }

    LaunchedEffect(showControls, interactionTick, isPlaying, isDragging, isResizing) {
        if (showControls && isPlaying && !isDragging && !isResizing) {
            delay(2_800L)
            showControls = false
        }
    }

    val density = LocalDensity.current
    val statusTopPx = WindowInsets.statusBars.getTop(density)
    val rootScreenLoc = remember { IntArray(2) }
    runCatching { view.getLocationOnScreen(rootScreenLoc) }
    var containerScreenX by remember { mutableFloatStateOf(rootScreenLoc[0].toFloat()) }
    var containerScreenY by remember { mutableFloatStateOf((rootScreenLoc[1] + statusTopPx).toFloat()) }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .comfortableNavBarsPadding()
            .onGloballyPositioned { coords ->
                runCatching { view.getLocationOnScreen(rootScreenLoc) }
                val rootPos = coords.positionInRoot()
                containerScreenX = rootScreenLoc[0] + rootPos.x
                containerScreenY = rootScreenLoc[1] + rootPos.y
            }
    ) {
        val padH = 12.dp
        val padV = 12.dp
        val padHPx = with(density) { padH.toPx() }
        val padVPx = with(density) { padV.toPx() }
        val stashPeekPx = with(density) { 28.dp.toPx() }
        val fullWPx = constraints.maxWidth.toFloat()
        val fullHPx = constraints.maxHeight.toFloat()
        val availW = (maxWidth - padH * 2).coerceAtLeast(160.dp)
        val availH = (maxHeight - padV * 2).coerceAtLeast(160.dp)
        val bottomGuardPx = with(density) { bottomClearDp.toPx() }

        // Aspect-locked size bounds (exact same tier math as MiniPipOverlay!)
        val minHFloor = if (isPortraitVideo) 136.dp else 96.dp
        val minWFloor = if (isPortraitVideo) 124.dp else 168.dp
        val maxAllowedH = (availH - bottomClearDp - 20.dp).coerceAtLeast(minHFloor)
        val rawMaxW = if (isPortraitVideo) minOf(232.dp, availW * 0.68f) else minOf(364.dp, availW)
        val effectiveMaxW = minOf(rawMaxW, maxAllowedH * aspect).coerceAtLeast(minWFloor)
        val minW = maxOf(minWFloor, minHFloor * aspect).coerceAtMost(effectiveMaxW)
        val compactW = (if (isPortraitVideo) 142.dp else 210.dp).coerceIn(minW, effectiveMaxW)
        val largeW = (if (isPortraitVideo) minOf(216.dp, effectiveMaxW) else minOf(336.dp, effectiveMaxW)).coerceIn(compactW, effectiveMaxW)
        val mediumW = ((compactW + largeW) / 2f).coerceIn(minW, effectiveMaxW)

        val preservedRect = remember { LocalVideoPip.savedScreenRect }
        val initWDp = remember {
            val fromRect = preservedRect?.let { r ->
                if (r.width() > 40) (r.width() / density.density) else 0f
            } ?: 0f
            val base = when {
                fromRect > 0f -> fromRect
                LocalVideoPip.savedWidthDp > 0f -> LocalVideoPip.savedWidthDp
                else -> compactW.value
            }
            base.coerceIn(minW.value, effectiveMaxW.value)
        }

        val initWPx = with(density) { initWDp.dp.toPx() }
        val initHPx = initWPx / aspect
        val initMaxXPx = (fullWPx - padHPx - initWPx).coerceAtLeast(padHPx)
        val initMaxYPx = (fullHPx - bottomGuardPx - initHPx).coerceAtLeast(padVPx)

        // Frame-0 exact screen-space coordinate mapping: External PiP stays at the EXACT same pixel!
        val initPos = remember {
            val r = preservedRect
            if (r != null && r.width() > 40 && r.height() > 40) {
                val rawX = (r.left - containerScreenX).coerceIn(padHPx, initMaxXPx)
                val rawY = (r.top - containerScreenY).coerceIn(padVPx, (fullHPx - initHPx).coerceAtLeast(padVPx))
                val rightSide = ((r.left + r.right) * 0.5f) >= (containerScreenX + fullWPx * 0.5f)
                dockedRight = rightSide
                rawX to rawY
            } else {
                val tx = if (dockedRight) initMaxXPx else padHPx
                tx to initMaxYPx
            }
        }

        var liveW by remember { mutableFloatStateOf(initWDp) }
        var liveX by remember { mutableFloatStateOf(initPos.first) }
        var liveY by remember { mutableFloatStateOf(initPos.second) }
        val wAnim = remember { Animatable(initWDp) }
        val xAnim = remember { Animatable(initPos.first) }
        val yAnim = remember { Animatable(initPos.second) }
        val xform = remember { PipTransformBox() }

        val drawnWDp = (if (settlingAnim) wAnim.value else liveW)
            .coerceIn(minW.value * 0.85f, effectiveMaxW.value * 1.12f)
        val drawnHDp = (drawnWDp / aspect).coerceAtLeast(48f)
        val cardWPx = with(density) { drawnWDp.dp.toPx() }
        val cardHPx = with(density) { drawnHDp.dp.toPx() }
        val maxXPx = (fullWPx - padHPx - cardWPx).coerceAtLeast(padHPx)
        val maxYPx = (fullHPx - bottomGuardPx - cardHPx).coerceAtLeast(padVPx)

        val enterAnim = remember { Animatable(if (silentAdopt) 1f else 0f) }

        fun syncPersistedBounds(cx: Float, cy: Float, wDpVal: Float) {
            val cwPx = with(density) { wDpVal.dp.toPx() }
            val chPx = cwPx / aspect.coerceAtLeast(0.45f)
            val sl = (containerScreenX + cx).roundToInt()
            val st = (containerScreenY + cy).roundToInt()
            LocalVideoPip.recordScreenBounds(
                rect = android.graphics.Rect(sl, st, sl + cwPx.roundToInt(), st + chPx.roundToInt()),
                widthDp = wDpVal,
                dockedRight = dockedRight,
                stashedSide = stashedSide
            )
        }

        LaunchedEffect(Unit) {
            if (!silentAdopt) {
                Haptics.fire(view, Hx.WINDOW_OPEN)
                enterAnim.animateTo(1f, SpiderMotion.SpringBloom)
            }
            if (liveY > maxYPx + 2f) {
                settlingAnim = true
                yAnim.snapTo(liveY)
                yAnim.animateTo(maxYPx, SpiderMotion.SpringFluid)
                liveY = maxYPx
                settlingAnim = false
                syncPersistedBounds(liveX, liveY, liveW)
            }
        }

        // Reconcile smoothly on rotation / toolbar height / stash changes (never jumps during silent adopt!)
        var firstReconcile by remember { mutableStateOf(true) }
        LaunchedEffect(fullWPx, fullHPx, bottomClearDp, isPortraitVideo, stashedSide) {
            if (firstReconcile) {
                firstReconcile = false
                syncPersistedBounds(liveX, liveY, liveW)
                return@LaunchedEffect
            }
            if (!isDragging && !isResizing && !settlingAnim) {
                val safeW = liveW.coerceIn(minW.value, effectiveMaxW.value)
                val wPx = with(density) { safeW.dp.toPx() }
                val hPx = wPx / aspect.coerceAtLeast(0.45f)
                val mx = (fullWPx - padHPx - wPx).coerceAtLeast(padHPx)
                val my = (fullHPx - bottomGuardPx - hPx).coerceAtLeast(padVPx)
                val tx = when (stashedSide) {
                    -1 -> -wPx + stashPeekPx
                    1 -> fullWPx - stashPeekPx
                    else -> if (dockedRight) mx else padHPx
                }
                val ty = liveY.coerceIn(padVPx, my)
                liveW = safeW; liveX = tx; liveY = ty
                wAnim.snapTo(safeW); xAnim.snapTo(tx); yAnim.snapTo(ty)
                syncPersistedBounds(tx, ty, safeW)
            }
        }

        val fullWPxNow by rememberUpdatedState(fullWPx)
        val fullHPxNow by rememberUpdatedState(fullHPx)
        val padHPxNow by rememberUpdatedState(padHPx)
        val minXPxNow by rememberUpdatedState(padHPx)
        val minYPxNow by rememberUpdatedState(padVPx)
        val bottomClearPxNow by rememberUpdatedState(bottomGuardPx)
        val minWDpNow by rememberUpdatedState(minW.value)
        val maxWDpNow by rememberUpdatedState(effectiveMaxW.value)
        val compactWDpNow by rememberUpdatedState(compactW.value)
        val mediumWDpNow by rememberUpdatedState(mediumW.value)
        val largeWDpNow by rememberUpdatedState(largeW.value)
        val aspectNow by rememberUpdatedState(aspect)
        val stashedNow by rememberUpdatedState(stashedSide)
        val dockedRightNow by rememberUpdatedState(dockedRight)

        val liftScaleState = animateFloatAsState(
            when {
                isDragging -> 1.032f
                isResizing -> 1.015f
                else -> 1f
            },
            SpiderMotion.SpringSnappy,
            label = "localPipLift"
        )
        val borderAlphaState = animateFloatAsState(
            if (isResizing) 0.92f else 0.28f,
            tween(120),
            label = "localPipBorderAlpha"
        )

        val cardShape = RoundedCornerShape(20.dp)
        val glassFill = remember {
            Brush.verticalGradient(listOf(Color(0xB81A1A1C), Color(0xCC0E0E10)))
        }
        val glassRim = remember {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.14f)))
        }
        val blueFill = remember {
            Brush.verticalGradient(listOf(Color.White, Color(0xFFE4E4E6)))
        }
        val blueRim = remember {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.14f)))
        }

        fun animateCloseOut(openFull: Boolean) {
            Haptics.fire(view, if (openFull) Hx.WINDOW_OPEN else Hx.WINDOW_CLOSE)
            if (openFull) {
                LocalVideoPip.openFullPlayer(ctx)
                return
            }
            scope.launch {
                enterAnim.animateTo(0f, tween(95, easing = SpiderMotion.EaseExit))
                LocalVideoPip.close()
            }
        }

        fun settleToBounds(targetW: Float, targetX: Float, targetY: Float, saveW: Float = targetW) {
            val startW = liveW
            val startX = liveX
            val startY = liveY
            scope.launch {
                wAnim.snapTo(startW)
                xAnim.snapTo(startX)
                yAnim.snapTo(startY)
                settlingAnim = true
                val jw = launch { wAnim.animateTo(targetW, SpiderMotion.SpringFluid) }
                val jx = launch { xAnim.animateTo(targetX, SpiderMotion.SpringFluid) }
                val jy = launch { yAnim.animateTo(targetY, SpiderMotion.SpringFluid) }
                jw.join(); jx.join(); jy.join()
                liveW = targetW
                liveX = targetX
                liveY = targetY
                settlingAnim = false
                syncPersistedBounds(targetX, targetY, saveW)
            }
        }

        Box(
            Modifier
                .graphicsLayer {
                    val p = enterAnim.value.coerceIn(0f, 1.04f)
                    val curX = if (settlingAnim) xAnim.value else liveX
                    val curY = if (settlingAnim) yAnim.value else liveY
                    val sc = (0.88f + 0.12f * p) * liftScaleState.value
                    xform.drawnX = curX
                    xform.drawnY = curY
                    xform.drawnScale = sc
                    translationX = curX
                    translationY = curY
                    scaleX = sc
                    scaleY = sc
                    alpha = p.coerceIn(0f, 1f)
                    shadowElevation = (if (isDragging || isResizing) 22.dp else 14.dp).toPx()
                    shape = cardShape
                    clip = true
                }
                .size(drawnWDp.dp, drawnHDp.dp)
                .background(Color.Black, cardShape)
                .drawWithContent {
                    drawContent()
                    val sw = (if (isResizing) 2.dp else 1.dp).toPx()
                    val cr = CornerRadius(20.dp.toPx())
                    drawRoundRect(
                        color = if (isResizing) style.accent.copy(alpha = borderAlphaState.value) else Color.White.copy(alpha = borderAlphaState.value),
                        cornerRadius = cr,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(sw)
                    )
                }
        ) {
            // 1. GPU-native TextureView: zero HWC lag, perfect rounded corners & 1-VSync silent adoption!
            AndroidView(
                factory = { c ->
                    android.view.TextureView(c).apply {
                        val tv = this
                        surfaceTextureListener = object : android.view.TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(st: android.graphics.SurfaceTexture, w: Int, h: Int) {
                                tv.tag = exo
                                runCatching { exo.setVideoTextureView(tv) }
                                LocalVideoPip.notifyInternalSurfaceReady()
                            }
                            override fun onSurfaceTextureSizeChanged(st: android.graphics.SurfaceTexture, w: Int, h: Int) = Unit
                            override fun onSurfaceTextureDestroyed(st: android.graphics.SurfaceTexture): Boolean = true
                            override fun onSurfaceTextureUpdated(st: android.graphics.SurfaceTexture) {
                                LocalVideoPip.notifyInternalSurfaceReady()
                            }
                        }
                        if (isAvailable) {
                            tag = exo
                            runCatching { exo.setVideoTextureView(this) }
                            LocalVideoPip.notifyInternalSurfaceReady()
                        }
                    }
                },
                update = { tv ->
                    if (tv.isAvailable && tv.tag !== exo) {
                        tv.tag = exo
                        runCatching { exo.setVideoTextureView(tv) }
                        LocalVideoPip.notifyInternalSurfaceReady()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // 2. Unified Gesture Surface (under controls): 1-Finger 4-Corner Resize + 2-Finger Pinch + Body Drag/Stash + Tap/DoubleTap
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                        val minSpanPx = with(density) { 36.dp.toPx() }
                        val cornerZoneMaxPx = with(density) { 40.dp.toPx() }
                        val slop = viewConfiguration.touchSlop
                        val cornerHoldMs = 110L
                        var lastTapAtMs = 0L

                        fun toContainer(local: Offset): Offset = Offset(
                            xform.drawnX + local.x * xform.drawnScale,
                            xform.drawnY + local.y * xform.drawnScale
                        )

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (settlingAnim) {
                                liveW = wAnim.value
                                liveX = xAnim.value
                                liveY = yAnim.value
                                settlingAnim = false
                                scope.launch { wAnim.stop(); xAnim.stop(); yAnim.stop() }
                            }
                            val startDownC = toContainer(down.position)
                            var lastFingerC = startDownC
                            val dragStartLiveX = liveX
                            val dragStartLiveY = liveY
                            tracker.resetTracking()
                            tracker.addPosition(down.uptimeMillis, startDownC)

                            val curW0Px = with(density) { liveW.dp.toPx() }.coerceAtLeast(1f)
                            val curH0Px = (curW0Px / aspectNow.coerceAtLeast(0.45f)).coerceAtLeast(1f)
                            val vx0 = (down.position.x * xform.drawnScale).coerceIn(0f, curW0Px)
                            val vy0 = (down.position.y * xform.drawnScale).coerceIn(0f, curH0Px)

                            val cBandX = minOf(cornerZoneMaxPx, curW0Px * 0.30f)
                            val cBandY = minOf(cornerZoneMaxPx, curH0Px * 0.34f)
                            val inCornerL = vx0 <= cBandX
                            val inCornerR = vx0 >= curW0Px - cBandX
                            val inCornerT = vy0 <= cBandY
                            val inCornerB = vy0 >= curH0Px - cBandY
                            val isCornerHit = stashedNow == 0 && (inCornerL || inCornerR) && (inCornerT || inCornerB)
                            val cornerDirX = if (inCornerL) -1 else 1
                            val cornerDirY = if (inCornerT) -1 else 1
                            val downAtWall = android.os.SystemClock.uptimeMillis()

                            var moved = false
                            var pinching = false
                            var cornerResizing = false
                            var hitBound = false
                            var stashArmed = false
                            var lastTier = -1
                            var upTimeMs = down.uptimeMillis

                            var pStartSpan = 1f
                            var pStartW = 200f
                            var pRelX = 0.5f
                            var pRelY = 0.5f

                            var cAnchorX = 0f
                            var cAnchorY = 0f
                            var cStartFinger = Offset.Zero
                            var cStartW = 200f

                            fun beginCornerResize(fingerC: Offset, fromHold: Boolean) {
                                cornerResizing = true
                                moved = true
                                isDragging = false
                                isResizing = true
                                showControls = false
                                Haptics.fire(view, if (fromHold) Hx.HOLD else Hx.DRAG_START)

                                val curW = liveW
                                val curWPx = with(density) { curW.dp.toPx() }
                                val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                cStartW = curW
                                cStartFinger = fingerC
                                activeResizeX = cornerDirX
                                activeResizeY = cornerDirY
                                cAnchorX = if (cornerDirX < 0) liveX + curWPx else liveX
                                cAnchorY = if (cornerDirY < 0) liveY + curHPx else liveY
                                lastTier = pipSizeTier(curW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                resizeBadgeText = when (lastTier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                            }

                            while (true) {
                                val ev = if (isCornerHit && !moved && !pinching && !cornerResizing) {
                                    val rem = (cornerHoldMs - (android.os.SystemClock.uptimeMillis() - downAtWall)).coerceAtLeast(1L)
                                    val timed = withTimeoutOrNull(rem) { awaitPointerEvent() }
                                    if (timed == null) {
                                        beginCornerResize(lastFingerC, fromHold = true)
                                        continue
                                    }
                                    timed
                                } else {
                                    awaitPointerEvent()
                                }

                                val pressed = ev.changes.filter { it.pressed }
                                if (pressed.isEmpty()) {
                                    upTimeMs = ev.changes.firstOrNull()?.uptimeMillis ?: android.os.SystemClock.uptimeMillis()
                                    break
                                }

                                if (pressed.size >= 2) {
                                    val c0 = toContainer(pressed[0].position)
                                    val c1 = toContainer(pressed[1].position)
                                    val span = (c0 - c1).getDistance().coerceAtLeast(minSpanPx)
                                    val centroid = (c0 + c1) * 0.5f
                                    ev.changes.forEach { it.consume() }

                                    if (!pinching) {
                                        pinching = true
                                        cornerResizing = false
                                        activeResizeX = 0
                                        activeResizeY = 0
                                        moved = true
                                        isDragging = false
                                        isResizing = true
                                        showControls = false
                                        Haptics.fire(view, Hx.DRAG_START)
                                        if (stashedNow != 0) stashedSide = 0
                                        val curW = liveW
                                        val curWPx = with(density) { curW.dp.toPx() }
                                        val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                        pStartSpan = span
                                        pStartW = curW
                                        pRelX = ((centroid.x - liveX) / curWPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        pRelY = ((centroid.y - liveY) / curHPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        lastTier = pipSizeTier(curW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                    } else {
                                        val rawW = pStartW * (span / pStartSpan)
                                        val elasticW = pipElasticWidth(rawW, minWDpNow, maxWDpNow)
                                        val atBound = rawW <= minWDpNow || rawW >= maxWDpNow
                                        if (atBound && !hitBound) {
                                            hitBound = true
                                            Haptics.fire(view, Hx.THRESHOLD)
                                        } else if (!atBound) {
                                            hitBound = false
                                        }
                                        val tier = pipSizeTier(elasticW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                        if (tier != lastTier) {
                                            lastTier = tier
                                            Haptics.fire(view, Hx.TICK)
                                        }
                                        resizeBadgeText = when (tier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                                        val nextWPx = with(density) { elasticW.dp.toPx() }
                                        val nextHPx = nextWPx / aspectNow.coerceAtLeast(0.45f)
                                        val maxXAllow = (fullWPxNow - padHPxNow * 0.5f - nextWPx).coerceAtLeast(minXPxNow * 0.5f)
                                        val maxYAllow = (fullHPxNow - bottomClearPxNow * 0.6f - nextHPx).coerceAtLeast(minYPxNow)
                                        liveW = elasticW
                                        liveX = (centroid.x - pRelX * nextWPx).coerceIn(minXPxNow * 0.5f, maxXAllow)
                                        liveY = (centroid.y - pRelY * nextHPx).coerceIn(minYPxNow, maxYAllow)
                                    }
                                } else if (cornerResizing) {
                                    val ch = pressed.first()
                                    ch.consume()
                                    val curC = toContainer(ch.position)
                                    val a = aspectNow.coerceAtLeast(0.45f)
                                    val u = (curC.x - cStartFinger.x) * cornerDirX
                                    val v = (curC.y - cStartFinger.y) * cornerDirY * a
                                    val denom = abs(u) + abs(v)
                                    val deltaWPx = if (denom > 0.001f) (u * abs(u) + v * abs(v)) / denom else 0f
                                    val deltaWDp = with(density) { deltaWPx.toDp().value }
                                    val rawW = cStartW + deltaWDp
                                    val elasticW = pipElasticWidth(rawW, minWDpNow, maxWDpNow)
                                    val atBound = rawW <= minWDpNow || rawW >= maxWDpNow
                                    if (atBound && !hitBound) {
                                        hitBound = true
                                        Haptics.fire(view, Hx.THRESHOLD)
                                    } else if (!atBound) {
                                        hitBound = false
                                    }
                                    val tier = pipSizeTier(elasticW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                    if (tier != lastTier) {
                                        lastTier = tier
                                        Haptics.fire(view, Hx.TICK)
                                    }
                                    resizeBadgeText = when (tier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                                    val nextWPx = with(density) { elasticW.dp.toPx() }
                                    val nextHPx = nextWPx / a
                                    val maxXAllow = (fullWPxNow - padHPxNow * 0.5f - nextWPx).coerceAtLeast(minXPxNow * 0.5f)
                                    val maxYAllow = (fullHPxNow - bottomClearPxNow * 0.6f - nextHPx).coerceAtLeast(minYPxNow)
                                    val rawX = if (cornerDirX < 0) cAnchorX - nextWPx else cAnchorX
                                    val rawY = if (cornerDirY < 0) cAnchorY - nextHPx else cAnchorY
                                    liveW = elasticW
                                    liveX = rawX.coerceIn(minXPxNow * 0.5f, maxXAllow)
                                    liveY = rawY.coerceIn(minYPxNow, maxYAllow)
                                } else if (!pinching) {
                                    val ch = pressed.first()
                                    val curC = toContainer(ch.position)
                                    lastFingerC = curC
                                    val totalDelta = curC - startDownC
                                    if (!moved && totalDelta.getDistance() > slop) {
                                        if (isCornerHit) {
                                            ch.consume()
                                            beginCornerResize(startDownC, fromHold = false)
                                            continue
                                        }
                                        moved = true
                                        isDragging = true
                                        showControls = false
                                        Haptics.fire(view, Hx.DRAG_START)
                                        if (stashedNow != 0) stashedSide = 0
                                    }
                                    if (moved) {
                                        ch.consume()
                                        tracker.addPosition(ch.uptimeMillis, curC)
                                        val curWPx = with(density) { liveW.dp.toPx() }
                                        val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                        val allowLeft = -curWPx * 0.58f
                                        val allowRight = fullWPxNow - curWPx * 0.42f
                                        val maxYDrag = (fullHPxNow - bottomClearPxNow - curHPx).coerceAtLeast(minYPxNow)
                                        liveX = (dragStartLiveX + totalDelta.x).coerceIn(allowLeft, allowRight)
                                        liveY = (dragStartLiveY + totalDelta.y).coerceIn(minYPxNow, maxYDrag)
                                        val nearStash = liveX < -curWPx * 0.22f || liveX > (fullWPxNow - padHPxNow - curWPx) + curWPx * 0.22f
                                        if (nearStash && !stashArmed) {
                                            Haptics.fire(view, Hx.THRESHOLD)
                                            stashArmed = true
                                        } else if (!nearStash) {
                                            stashArmed = false
                                        }
                                    }
                                }
                            }

                            if (!moved && !pinching && !cornerResizing) {
                                if (stashedNow != 0) {
                                    val pullRight = stashedNow > 0
                                    stashedSide = 0
                                    dockedRight = pullRight
                                    Haptics.fire(view, Hx.TICK)
                                    val wPx = with(density) { liveW.dp.toPx() }
                                    val hPx = wPx / aspectNow.coerceAtLeast(0.45f)
                                    val mx = (fullWPxNow - padHPxNow - wPx).coerceAtLeast(minXPxNow)
                                    val my = (fullHPxNow - bottomClearPxNow - hPx).coerceAtLeast(minYPxNow)
                                    settleToBounds(liveW, if (pullRight) mx else minXPxNow, liveY.coerceIn(minYPxNow, my))
                                    showControls = true
                                    interactionTick++
                                } else if (upTimeMs - lastTapAtMs in 40L..290L) {
                                    lastTapAtMs = 0L
                                    animateCloseOut(openFull = true)
                                } else {
                                    lastTapAtMs = upTimeMs
                                    Haptics.fire(view, Hx.TAP)
                                    showControls = !showControls
                                    interactionTick++
                                }
                            } else if (pinching || cornerResizing) {
                                isResizing = false
                                activeResizeX = 0
                                activeResizeY = 0
                                resizeBadgeText = ""
                                val finalW = liveW.coerceIn(minWDpNow, maxWDpNow)
                                val wPx = with(density) { finalW.dp.toPx() }
                                val hPx = wPx / aspectNow.coerceAtLeast(0.45f)
                                val mx = (fullWPxNow - padHPxNow - wPx).coerceAtLeast(minXPxNow)
                                val my = (fullHPxNow - bottomClearPxNow - hPx).coerceAtLeast(minYPxNow)
                                val snapRight = (liveX + wPx * 0.5f) >= (fullWPxNow * 0.5f)
                                dockedRight = snapRight
                                Haptics.fire(view, Hx.DRAG_END)
                                settleToBounds(finalW, if (snapRight) mx else minXPxNow, liveY.coerceIn(minYPxNow, my), finalW)
                            } else {
                                isDragging = false
                                val vel = tracker.calculateVelocity()
                                val wPx = with(density) { liveW.dp.toPx() }
                                val hPx = wPx / aspectNow.coerceAtLeast(0.45f)
                                val mx = (fullWPxNow - padHPxNow - wPx).coerceAtLeast(minXPxNow)
                                val my = (fullHPxNow - bottomClearPxNow - hPx).coerceAtLeast(minYPxNow)
                                val projX = liveX + vel.x * 0.14f
                                val projY = (liveY + vel.y * 0.14f).coerceIn(minYPxNow, my)
                                val stashLeft = liveX < -wPx * 0.22f || (liveX < minXPxNow * 2f && vel.x < -1100f)
                                val stashRight = liveX > mx + wPx * 0.22f || (liveX > mx - padHPxNow * 2f && vel.x > 1100f)
                                val nextStash = when {
                                    stashLeft -> -1
                                    stashRight -> 1
                                    else -> 0
                                }
                                stashedSide = nextStash
                                if (nextStash == 0) {
                                    dockedRight = (projX + wPx * 0.5f) >= (fullWPxNow * 0.5f)
                                }
                                val targetX = when (nextStash) {
                                    -1 -> -wPx + stashPeekPx
                                    1 -> fullWPxNow - stashPeekPx
                                    else -> if (dockedRightNow || dockedRight) mx else minXPxNow
                                }
                                val finalX = if (nextStash == 0) (if (dockedRight) mx else minXPxNow) else targetX
                                Haptics.fire(view, if (nextStash != 0) Hx.THRESHOLD else Hx.TICK)
                                settleToBounds(liveW, finalX, projY)
                            }
                        }
                    }
            )

            // 3. Active Corner Glow Arc (appears ONLY during 1-finger corner resize!)
            if (isResizing && activeResizeX != 0 && activeResizeY != 0 && stashedSide == 0) {
                val cornerAlign = when {
                    activeResizeX < 0 && activeResizeY < 0 -> Alignment.TopStart
                    activeResizeX > 0 && activeResizeY < 0 -> Alignment.TopEnd
                    activeResizeX < 0 && activeResizeY > 0 -> Alignment.BottomStart
                    else -> Alignment.BottomEnd
                }
                val arcShape = when {
                    activeResizeX < 0 && activeResizeY < 0 -> RoundedCornerShape(topStart = 14.dp)
                    activeResizeX > 0 && activeResizeY < 0 -> RoundedCornerShape(topEnd = 14.dp)
                    activeResizeX < 0 && activeResizeY > 0 -> RoundedCornerShape(bottomStart = 14.dp)
                    else -> RoundedCornerShape(bottomEnd = 14.dp)
                }
                Box(
                    Modifier
                        .align(cornerAlign)
                        .padding(3.dp)
                        .size(20.dp)
                        .border(2.5.dp, style.accent, arcShape)
                )
            }

            // 4. Live Size Tier Pill (shown ONLY while actively resizing!)
            AnimatedVisibility(
                visible = isResizing && resizeBadgeText.isNotEmpty() && stashedSide == 0,
                enter = fadeIn(tween(90)) + scaleIn(initialScale = 0.85f),
                exit = fadeOut(tween(120)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 7.dp)
            ) {
                Text(
                    resizeBadgeText,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(Capsule)
                        .background(Color.Black.copy(alpha = 0.64f), Capsule)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            // 5. Floating Controls Overlay (exact parity with MiniPipOverlay!)
            AnimatedVisibility(
                visible = showControls && stashedSide == 0 && !isDragging && !isResizing,
                enter = fadeIn(tween(105, easing = SpiderMotion.EaseApple)),
                exit = fadeOut(tween(120, easing = SpiderMotion.EaseExit)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(Modifier.fillMaxSize()) {
                    // Top-Left: Expand back to Spider Player full screen
                    PipActionButton(
                        contentDescription = "Open player",
                        size = 30.dp,
                        hitWidth = 38.dp,
                        hitHeight = 38.dp,
                        hapticKind = Hx.WINDOW_OPEN,
                        backgroundBrush = glassFill,
                        borderBrush = glassRim,
                        modifier = Modifier.align(Alignment.TopStart).padding(start = 7.dp, top = 7.dp),
                        onClick = { animateCloseOut(openFull = true) }
                    ) {
                        Icon(AppleIcons.Fullscreen, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    }

                    // Top-Right: Close PiP
                    PipActionButton(
                        contentDescription = "Close PiP",
                        size = 30.dp,
                        hitWidth = 38.dp,
                        hitHeight = 38.dp,
                        hapticKind = Hx.WINDOW_CLOSE,
                        backgroundBrush = glassFill,
                        borderBrush = glassRim,
                        modifier = Modifier.align(Alignment.TopEnd).padding(end = 7.dp, top = 7.dp),
                        onClick = { animateCloseOut(openFull = false) }
                    ) {
                        Icon(AppleIcons.Close, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    }

                    // Bottom-Center: Identical 3-Button Frosted Glass Capsule [Audio | Apple Blue Play/Pause | Next]
                    Row(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 6.dp, end = 6.dp, bottom = 7.dp)
                            .height(38.dp)
                            .shadow(10.dp, Capsule, clip = false)
                            .clip(Capsule)
                            .background(glassFill, Capsule)
                            .border(0.95.dp, glassRim, Capsule)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PipActionButton(
                            contentDescription = "Audio only",
                            size = 32.dp,
                            hitWidth = 38.dp,
                            hitHeight = 38.dp,
                            hapticKind = Hx.TOGGLE_ON,
                            background = Color.Transparent,
                            onClick = {
                                showControls = false
                                LocalVideoPip.enterAudioOnly()
                            }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_pip_audio),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        PipActionButton(
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            size = 32.dp,
                            hitWidth = 40.dp,
                            hitHeight = 38.dp,
                            hapticKind = if (isPlaying) Hx.TOGGLE_OFF else Hx.TOGGLE_ON,
                            backgroundBrush = blueFill,
                            borderBrush = blueRim,
                            onClick = {
                                interactionTick++
                                LocalVideoPip.togglePlay()
                            }
                        ) {
                            AnimatedContent(
                                targetState = if (isBuffering) 2 else if (isPlaying) 1 else 0,
                                transitionSpec = {
                                    (fadeIn(tween(80)) + scaleIn(SpiderMotion.SpringBloom, initialScale = 0.78f)) togetherWith
                                        (fadeOut(tween(55)) + scaleOut(tween(55), targetScale = 0.78f))
                                },
                                label = "localPipPlayIcon"
                            ) { btnState ->
                                if (btnState == 2) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = SpiderInk.Black,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(if (btnState == 1) R.drawable.ic_pip_pause else R.drawable.ic_pip_play),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(SpiderInk.Black),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        PipActionButton(
                            contentDescription = "Next video",
                            size = 32.dp,
                            hitWidth = 38.dp,
                            hitHeight = 38.dp,
                            enabled = hasNext,
                            hapticKind = Hx.TICK,
                            background = Color.Transparent,
                            onClick = {
                                interactionTick++
                                LocalVideoPip.playNext()
                            }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_pip_next),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color.White.copy(alpha = if (hasNext) 1f else 0.36f)),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
internal fun OnlineVideoPipOverlay(
    bottomClearDp: Dp = 92.dp
) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val style = LocalGlassStyle.current
    val scope = rememberCoroutineScope()
    val pipWeb = OnlineVideoPip.webView ?: return
    val isPlaying = OnlineVideoPip.isPlaying
    val isBuffering = OnlineVideoPip.isBuffering
    val hasNext = OnlineVideoPip.hasNext
    val aspect by animateFloatAsState(
        OnlineVideoPip.aspectRatio.coerceIn(0.55f, 2.25f),
        SpiderMotion.SpringFluid,
        label = "onlinePipAspect"
    )
    val isPortraitVideo = aspect < 0.92f

    // Consume silent adoption ONCE on mount: External -> Internal PiP mounts seamlessly in-place!
    val silentAdopt = remember { OnlineVideoPip.consumeSilentAdopt() }
    var showControls by remember { mutableStateOf(!silentAdopt) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }
    var isResizing by remember { mutableStateOf(false) }
    var settlingAnim by remember { mutableStateOf(false) }
    var activeResizeX by remember { mutableIntStateOf(0) }
    var activeResizeY by remember { mutableIntStateOf(0) }
    var resizeBadgeText by remember { mutableStateOf("") }
    var dockedRight by remember { mutableStateOf(OnlineVideoPip.savedDockedRight) }
    var stashedSide by remember { mutableIntStateOf(if (silentAdopt) 0 else OnlineVideoPip.savedStashedSide) }

    LaunchedEffect(showControls, interactionTick, isPlaying, isDragging, isResizing) {
        if (showControls && isPlaying && !isDragging && !isResizing) {
            delay(2_800L)
            showControls = false
        }
    }

    val density = LocalDensity.current
    val statusTopPx = WindowInsets.statusBars.getTop(density)
    val rootScreenLoc = remember { IntArray(2) }
    runCatching { view.getLocationOnScreen(rootScreenLoc) }
    var containerScreenX by remember { mutableFloatStateOf(rootScreenLoc[0].toFloat()) }
    var containerScreenY by remember { mutableFloatStateOf((rootScreenLoc[1] + statusTopPx).toFloat()) }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .comfortableNavBarsPadding()
            .onGloballyPositioned { coords ->
                runCatching { view.getLocationOnScreen(rootScreenLoc) }
                val rootPos = coords.positionInRoot()
                containerScreenX = rootScreenLoc[0] + rootPos.x
                containerScreenY = rootScreenLoc[1] + rootPos.y
            }
    ) {
        val padH = 12.dp
        val padV = 12.dp
        val padHPx = with(density) { padH.toPx() }
        val padVPx = with(density) { padV.toPx() }
        val stashPeekPx = with(density) { 28.dp.toPx() }
        val fullWPx = constraints.maxWidth.toFloat()
        val fullHPx = constraints.maxHeight.toFloat()
        val availW = (maxWidth - padH * 2).coerceAtLeast(160.dp)
        val availH = (maxHeight - padV * 2).coerceAtLeast(160.dp)
        val bottomGuardPx = with(density) { bottomClearDp.toPx() }

        // Aspect-locked size bounds (exact same tier math as MiniPipOverlay!)
        val minHFloor = if (isPortraitVideo) 136.dp else 96.dp
        val minWFloor = if (isPortraitVideo) 124.dp else 168.dp
        val maxAllowedH = (availH - bottomClearDp - 20.dp).coerceAtLeast(minHFloor)
        val rawMaxW = if (isPortraitVideo) minOf(232.dp, availW * 0.68f) else minOf(364.dp, availW)
        val effectiveMaxW = minOf(rawMaxW, maxAllowedH * aspect).coerceAtLeast(minWFloor)
        val minW = maxOf(minWFloor, minHFloor * aspect).coerceAtMost(effectiveMaxW)
        val compactW = (if (isPortraitVideo) 142.dp else 210.dp).coerceIn(minW, effectiveMaxW)
        val largeW = (if (isPortraitVideo) minOf(216.dp, effectiveMaxW) else minOf(336.dp, effectiveMaxW)).coerceIn(compactW, effectiveMaxW)
        val mediumW = ((compactW + largeW) / 2f).coerceIn(minW, effectiveMaxW)

        val preservedRect = remember { OnlineVideoPip.savedScreenRect }
        val initWDp = remember {
            val fromRect = preservedRect?.let { r ->
                if (r.width() > 40) (r.width() / density.density) else 0f
            } ?: 0f
            val base = when {
                fromRect > 0f -> fromRect
                OnlineVideoPip.savedWidthDp > 0f -> OnlineVideoPip.savedWidthDp
                else -> compactW.value
            }
            base.coerceIn(minW.value, effectiveMaxW.value)
        }

        val initWPx = with(density) { initWDp.dp.toPx() }
        val initHPx = initWPx / aspect
        val initMaxXPx = (fullWPx - padHPx - initWPx).coerceAtLeast(padHPx)
        val initMaxYPx = (fullHPx - bottomGuardPx - initHPx).coerceAtLeast(padVPx)

        // Frame-0 exact screen-space coordinate mapping: External PiP stays at the EXACT same pixel!
        val initPos = remember {
            val r = preservedRect
            if (r != null && r.width() > 40 && r.height() > 40) {
                val rawX = (r.left - containerScreenX).coerceIn(padHPx, initMaxXPx)
                val rawY = (r.top - containerScreenY).coerceIn(padVPx, (fullHPx - initHPx).coerceAtLeast(padVPx))
                val rightSide = ((r.left + r.right) * 0.5f) >= (containerScreenX + fullWPx * 0.5f)
                dockedRight = rightSide
                rawX to rawY
            } else {
                val tx = if (dockedRight) initMaxXPx else padHPx
                tx to initMaxYPx
            }
        }

        var liveW by remember { mutableFloatStateOf(initWDp) }
        var liveX by remember { mutableFloatStateOf(initPos.first) }
        var liveY by remember { mutableFloatStateOf(initPos.second) }
        val wAnim = remember { Animatable(initWDp) }
        val xAnim = remember { Animatable(initPos.first) }
        val yAnim = remember { Animatable(initPos.second) }
        val xform = remember { PipTransformBox() }

        val drawnWDp = (if (settlingAnim) wAnim.value else liveW)
            .coerceIn(minW.value * 0.85f, effectiveMaxW.value * 1.12f)
        val drawnHDp = (drawnWDp / aspect).coerceAtLeast(48f)
        val cardWPx = with(density) { drawnWDp.dp.toPx() }
        val cardHPx = with(density) { drawnHDp.dp.toPx() }
        val webBaseW = if (isPortraitVideo) 260.dp else 440.dp
        val webBaseH = (webBaseW / aspect.coerceAtLeast(0.45f)).coerceAtLeast(180.dp)
        val maxXPx = (fullWPx - padHPx - cardWPx).coerceAtLeast(padHPx)
        val maxYPx = (fullHPx - bottomGuardPx - cardHPx).coerceAtLeast(padVPx)

        val enterAnim = remember { Animatable(if (silentAdopt) 1f else 0f) }

        fun syncPersistedBounds(cx: Float, cy: Float, wDpVal: Float) {
            val cwPx = with(density) { wDpVal.dp.toPx() }
            val chPx = cwPx / aspect.coerceAtLeast(0.45f)
            val sl = (containerScreenX + cx).roundToInt()
            val st = (containerScreenY + cy).roundToInt()
            OnlineVideoPip.recordScreenBounds(
                rect = android.graphics.Rect(sl, st, sl + cwPx.roundToInt(), st + chPx.roundToInt()),
                widthDp = wDpVal,
                dockedRight = dockedRight,
                stashedSide = stashedSide
            )
        }

        LaunchedEffect(Unit) {
            if (!silentAdopt) {
                Haptics.fire(view, Hx.WINDOW_OPEN)
                enterAnim.animateTo(1f, SpiderMotion.SpringBloom)
            }
            if (liveY > maxYPx + 2f) {
                settlingAnim = true
                yAnim.snapTo(liveY)
                yAnim.animateTo(maxYPx, SpiderMotion.SpringFluid)
                liveY = maxYPx
                settlingAnim = false
                syncPersistedBounds(liveX, liveY, liveW)
            }
        }

        // Reconcile smoothly on rotation / toolbar height / stash changes (never jumps during silent adopt!)
        var firstReconcile by remember { mutableStateOf(true) }
        LaunchedEffect(fullWPx, fullHPx, bottomClearDp, isPortraitVideo, stashedSide) {
            if (firstReconcile) {
                firstReconcile = false
                syncPersistedBounds(liveX, liveY, liveW)
                return@LaunchedEffect
            }
            if (!isDragging && !isResizing && !settlingAnim) {
                val safeW = liveW.coerceIn(minW.value, effectiveMaxW.value)
                val wPx = with(density) { safeW.dp.toPx() }
                val hPx = wPx / aspect.coerceAtLeast(0.45f)
                val mx = (fullWPx - padHPx - wPx).coerceAtLeast(padHPx)
                val my = (fullHPx - bottomGuardPx - hPx).coerceAtLeast(padVPx)
                val tx = when (stashedSide) {
                    -1 -> -wPx + stashPeekPx
                    1 -> fullWPx - stashPeekPx
                    else -> if (dockedRight) mx else padHPx
                }
                val ty = liveY.coerceIn(padVPx, my)
                liveW = safeW; liveX = tx; liveY = ty
                wAnim.snapTo(safeW); xAnim.snapTo(tx); yAnim.snapTo(ty)
                syncPersistedBounds(tx, ty, safeW)
            }
        }

        val fullWPxNow by rememberUpdatedState(fullWPx)
        val fullHPxNow by rememberUpdatedState(fullHPx)
        val padHPxNow by rememberUpdatedState(padHPx)
        val minXPxNow by rememberUpdatedState(padHPx)
        val minYPxNow by rememberUpdatedState(padVPx)
        val bottomClearPxNow by rememberUpdatedState(bottomGuardPx)
        val minWDpNow by rememberUpdatedState(minW.value)
        val maxWDpNow by rememberUpdatedState(effectiveMaxW.value)
        val compactWDpNow by rememberUpdatedState(compactW.value)
        val mediumWDpNow by rememberUpdatedState(mediumW.value)
        val largeWDpNow by rememberUpdatedState(largeW.value)
        val aspectNow by rememberUpdatedState(aspect)
        val stashedNow by rememberUpdatedState(stashedSide)
        val dockedRightNow by rememberUpdatedState(dockedRight)

        val liftScaleState = animateFloatAsState(
            when {
                isDragging -> 1.032f
                isResizing -> 1.015f
                else -> 1f
            },
            SpiderMotion.SpringSnappy,
            label = "onlinePipLift"
        )
        val borderAlphaState = animateFloatAsState(
            if (isResizing) 0.92f else 0.28f,
            tween(120),
            label = "onlinePipBorderAlpha"
        )

        val cardShape = RoundedCornerShape(20.dp)
        val glassFill = remember {
            Brush.verticalGradient(listOf(Color(0xB81A1A1C), Color(0xCC0E0E10)))
        }
        val glassRim = remember {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.14f)))
        }
        val blueFill = remember {
            Brush.verticalGradient(listOf(Color.White, Color(0xFFE4E4E6)))
        }
        val blueRim = remember {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.14f)))
        }

        fun animateCloseOut(openFull: Boolean) {
            Haptics.fire(view, if (openFull) Hx.WINDOW_OPEN else Hx.WINDOW_CLOSE)
            if (openFull) {
                OnlineVideoPip.openFullPlayer(ctx)
                return
            }
            scope.launch {
                enterAnim.animateTo(0f, tween(95, easing = SpiderMotion.EaseExit))
                OnlineVideoPip.close()
            }
        }

        fun settleToBounds(targetW: Float, targetX: Float, targetY: Float, saveW: Float = targetW) {
            val startW = liveW
            val startX = liveX
            val startY = liveY
            scope.launch {
                wAnim.snapTo(startW)
                xAnim.snapTo(startX)
                yAnim.snapTo(startY)
                settlingAnim = true
                val jw = launch { wAnim.animateTo(targetW, SpiderMotion.SpringFluid) }
                val jx = launch { xAnim.animateTo(targetX, SpiderMotion.SpringFluid) }
                val jy = launch { yAnim.animateTo(targetY, SpiderMotion.SpringFluid) }
                jw.join(); jx.join(); jy.join()
                liveW = targetW
                liveX = targetX
                liveY = targetY
                settlingAnim = false
                syncPersistedBounds(targetX, targetY, saveW)
            }
        }

        Box(
            Modifier
                .graphicsLayer {
                    val p = enterAnim.value.coerceIn(0f, 1.04f)
                    val curX = if (settlingAnim) xAnim.value else liveX
                    val curY = if (settlingAnim) yAnim.value else liveY
                    val sc = (0.88f + 0.12f * p) * liftScaleState.value
                    xform.drawnX = curX
                    xform.drawnY = curY
                    xform.drawnScale = sc
                    translationX = curX
                    translationY = curY
                    scaleX = sc
                    scaleY = sc
                    alpha = p.coerceIn(0f, 1f)
                    shadowElevation = (if (isDragging || isResizing) 22.dp else 14.dp).toPx()
                    shape = cardShape
                    clip = true
                }
                .size(drawnWDp.dp, drawnHDp.dp)
                .background(Color.Black, cardShape)
                .drawWithContent {
                    drawContent()
                    val sw = (if (isResizing) 2.dp else 1.dp).toPx()
                    val cr = CornerRadius(20.dp.toPx())
                    drawRoundRect(
                        color = if (isResizing) style.accent.copy(alpha = borderAlphaState.value) else Color.White.copy(alpha = borderAlphaState.value),
                        cornerRadius = cr,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(sw)
                    )
                }
        ) {
            // 1. Fixed-Layout High-Res SpiderWebView + Pure-GPU Supersampled Scaling (0 WebView relayouts -> 0 resize blink!)
            Box(
                Modifier
                    .fillMaxSize()
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .requiredSize(webBaseW, webBaseH)
                        .graphicsLayer {
                            val sc = (drawnWDp / webBaseW.value.coerceAtLeast(1f)).coerceAtLeast(0.2f)
                            scaleX = sc
                            scaleY = sc
                        }
                ) {
                    key(OnlineVideoPip.tabId) {
                        AndroidView(
                            factory = { c ->
                                FrameLayout(c).apply { setBackgroundColor(android.graphics.Color.BLACK) }
                            },
                            update = { fl ->
                                if (fl.getChildAt(0) !== pipWeb) {
                                    val wantPlay = OnlineVideoPip.wantPlaying || OnlineVideoPip.isPlaying
                                    if (wantPlay) pipWeb.armSeamlessReparent(3_800L)
                                    fl.removeAllViews()
                                    (pipWeb.parent as? ViewGroup)?.removeView(pipWeb)
                                    fl.addView(pipWeb, ViewGroup.LayoutParams(-1, -1))
                                    pipWeb.ensureSeamlessPlayAfterAttach(wasPlaying = wantPlay)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // 2. Unified Gesture Surface (under controls): 1-Finger 4-Corner Resize + 2-Finger Pinch + Body Drag/Stash + Tap/DoubleTap
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                        val minSpanPx = with(density) { 36.dp.toPx() }
                        val cornerZoneMaxPx = with(density) { 40.dp.toPx() }
                        val slop = viewConfiguration.touchSlop
                        val cornerHoldMs = 110L
                        var lastTapAtMs = 0L

                        fun toContainer(local: Offset): Offset = Offset(
                            xform.drawnX + local.x * xform.drawnScale,
                            xform.drawnY + local.y * xform.drawnScale
                        )

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (settlingAnim) {
                                liveW = wAnim.value
                                liveX = xAnim.value
                                liveY = yAnim.value
                                settlingAnim = false
                                scope.launch { wAnim.stop(); xAnim.stop(); yAnim.stop() }
                            }
                            val startDownC = toContainer(down.position)
                            var lastFingerC = startDownC
                            val dragStartLiveX = liveX
                            val dragStartLiveY = liveY
                            tracker.resetTracking()
                            tracker.addPosition(down.uptimeMillis, startDownC)

                            val curW0Px = with(density) { liveW.dp.toPx() }.coerceAtLeast(1f)
                            val curH0Px = (curW0Px / aspectNow.coerceAtLeast(0.45f)).coerceAtLeast(1f)
                            val vx0 = (down.position.x * xform.drawnScale).coerceIn(0f, curW0Px)
                            val vy0 = (down.position.y * xform.drawnScale).coerceIn(0f, curH0Px)

                            val cBandX = minOf(cornerZoneMaxPx, curW0Px * 0.30f)
                            val cBandY = minOf(cornerZoneMaxPx, curH0Px * 0.34f)
                            val inCornerL = vx0 <= cBandX
                            val inCornerR = vx0 >= curW0Px - cBandX
                            val inCornerT = vy0 <= cBandY
                            val inCornerB = vy0 >= curH0Px - cBandY
                            val isCornerHit = stashedNow == 0 && (inCornerL || inCornerR) && (inCornerT || inCornerB)
                            val cornerDirX = if (inCornerL) -1 else 1
                            val cornerDirY = if (inCornerT) -1 else 1
                            val downAtWall = android.os.SystemClock.uptimeMillis()

                            var moved = false
                            var pinching = false
                            var cornerResizing = false
                            var hitBound = false
                            var stashArmed = false
                            var lastTier = -1
                            var upTimeMs = down.uptimeMillis

                            var pStartSpan = 1f
                            var pStartW = 200f
                            var pRelX = 0.5f
                            var pRelY = 0.5f

                            var cAnchorX = 0f
                            var cAnchorY = 0f
                            var cStartFinger = Offset.Zero
                            var cStartW = 200f

                            fun beginCornerResize(fingerC: Offset, fromHold: Boolean) {
                                cornerResizing = true
                                moved = true
                                isDragging = false
                                isResizing = true
                                showControls = false
                                Haptics.fire(view, if (fromHold) Hx.HOLD else Hx.DRAG_START)

                                val curW = liveW
                                val curWPx = with(density) { curW.dp.toPx() }
                                val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                cStartW = curW
                                cStartFinger = fingerC
                                activeResizeX = cornerDirX
                                activeResizeY = cornerDirY
                                cAnchorX = if (cornerDirX < 0) liveX + curWPx else liveX
                                cAnchorY = if (cornerDirY < 0) liveY + curHPx else liveY
                                lastTier = pipSizeTier(curW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                resizeBadgeText = when (lastTier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                            }

                            while (true) {
                                val ev = if (isCornerHit && !moved && !pinching && !cornerResizing) {
                                    val rem = (cornerHoldMs - (android.os.SystemClock.uptimeMillis() - downAtWall)).coerceAtLeast(1L)
                                    val timed = withTimeoutOrNull(rem) { awaitPointerEvent() }
                                    if (timed == null) {
                                        beginCornerResize(lastFingerC, fromHold = true)
                                        continue
                                    }
                                    timed
                                } else {
                                    awaitPointerEvent()
                                }

                                val pressed = ev.changes.filter { it.pressed }
                                if (pressed.isEmpty()) {
                                    upTimeMs = ev.changes.firstOrNull()?.uptimeMillis ?: android.os.SystemClock.uptimeMillis()
                                    break
                                }

                                if (pressed.size >= 2) {
                                    val c0 = toContainer(pressed[0].position)
                                    val c1 = toContainer(pressed[1].position)
                                    val span = (c0 - c1).getDistance().coerceAtLeast(minSpanPx)
                                    val centroid = (c0 + c1) * 0.5f
                                    ev.changes.forEach { it.consume() }

                                    if (!pinching) {
                                        pinching = true
                                        cornerResizing = false
                                        activeResizeX = 0
                                        activeResizeY = 0
                                        moved = true
                                        isDragging = false
                                        isResizing = true
                                        showControls = false
                                        Haptics.fire(view, Hx.DRAG_START)
                                        if (stashedNow != 0) stashedSide = 0
                                        val curW = liveW
                                        val curWPx = with(density) { curW.dp.toPx() }
                                        val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                        pStartSpan = span
                                        pStartW = curW
                                        pRelX = ((centroid.x - liveX) / curWPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        pRelY = ((centroid.y - liveY) / curHPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        lastTier = pipSizeTier(curW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                    } else {
                                        val rawW = pStartW * (span / pStartSpan)
                                        val elasticW = pipElasticWidth(rawW, minWDpNow, maxWDpNow)
                                        val atBound = rawW <= minWDpNow || rawW >= maxWDpNow
                                        if (atBound && !hitBound) {
                                            hitBound = true
                                            Haptics.fire(view, Hx.THRESHOLD)
                                        } else if (!atBound) {
                                            hitBound = false
                                        }
                                        val tier = pipSizeTier(elasticW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                        if (tier != lastTier) {
                                            lastTier = tier
                                            Haptics.fire(view, Hx.TICK)
                                        }
                                        resizeBadgeText = when (tier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                                        val nextWPx = with(density) { elasticW.dp.toPx() }
                                        val nextHPx = nextWPx / aspectNow.coerceAtLeast(0.45f)
                                        val maxXAllow = (fullWPxNow - padHPxNow * 0.5f - nextWPx).coerceAtLeast(minXPxNow * 0.5f)
                                        val maxYAllow = (fullHPxNow - bottomClearPxNow * 0.6f - nextHPx).coerceAtLeast(minYPxNow)
                                        liveW = elasticW
                                        liveX = (centroid.x - pRelX * nextWPx).coerceIn(minXPxNow * 0.5f, maxXAllow)
                                        liveY = (centroid.y - pRelY * nextHPx).coerceIn(minYPxNow, maxYAllow)
                                    }
                                } else if (cornerResizing) {
                                    val ch = pressed.first()
                                    ch.consume()
                                    val curC = toContainer(ch.position)
                                    val a = aspectNow.coerceAtLeast(0.45f)
                                    val u = (curC.x - cStartFinger.x) * cornerDirX
                                    val v = (curC.y - cStartFinger.y) * cornerDirY * a
                                    val denom = abs(u) + abs(v)
                                    val deltaWPx = if (denom > 0.001f) (u * abs(u) + v * abs(v)) / denom else 0f
                                    val deltaWDp = with(density) { deltaWPx.toDp().value }
                                    val rawW = cStartW + deltaWDp
                                    val elasticW = pipElasticWidth(rawW, minWDpNow, maxWDpNow)
                                    val atBound = rawW <= minWDpNow || rawW >= maxWDpNow
                                    if (atBound && !hitBound) {
                                        hitBound = true
                                        Haptics.fire(view, Hx.THRESHOLD)
                                    } else if (!atBound) {
                                        hitBound = false
                                    }
                                    val tier = pipSizeTier(elasticW, compactWDpNow, mediumWDpNow, largeWDpNow)
                                    if (tier != lastTier) {
                                        lastTier = tier
                                        Haptics.fire(view, Hx.TICK)
                                    }
                                    resizeBadgeText = when (tier) { 0 -> "Small"; 1 -> "Medium"; else -> "Large" }
                                    val nextWPx = with(density) { elasticW.dp.toPx() }
                                    val nextHPx = nextWPx / a
                                    val maxXAllow = (fullWPxNow - padHPxNow * 0.5f - nextWPx).coerceAtLeast(minXPxNow * 0.5f)
                                    val maxYAllow = (fullHPxNow - bottomClearPxNow * 0.6f - nextHPx).coerceAtLeast(minYPxNow)
                                    val rawX = if (cornerDirX < 0) cAnchorX - nextWPx else cAnchorX
                                    val rawY = if (cornerDirY < 0) cAnchorY - nextHPx else cAnchorY
                                    liveW = elasticW
                                    liveX = rawX.coerceIn(minXPxNow * 0.5f, maxXAllow)
                                    liveY = rawY.coerceIn(minYPxNow, maxYAllow)
                                } else if (!pinching) {
                                    val ch = pressed.first()
                                    val curC = toContainer(ch.position)
                                    lastFingerC = curC
                                    val totalDelta = curC - startDownC
                                    if (!moved && totalDelta.getDistance() > slop) {
                                        if (isCornerHit) {
                                            ch.consume()
                                            beginCornerResize(startDownC, fromHold = false)
                                            continue
                                        }
                                        moved = true
                                        isDragging = true
                                        showControls = false
                                        Haptics.fire(view, Hx.DRAG_START)
                                        if (stashedNow != 0) stashedSide = 0
                                    }
                                    if (moved) {
                                        ch.consume()
                                        tracker.addPosition(ch.uptimeMillis, curC)
                                        val curWPx = with(density) { liveW.dp.toPx() }
                                        val curHPx = curWPx / aspectNow.coerceAtLeast(0.45f)
                                        val allowLeft = -curWPx * 0.58f
                                        val allowRight = fullWPxNow - curWPx * 0.42f
                                        val maxYDrag = (fullHPxNow - bottomClearPxNow - curHPx).coerceAtLeast(minYPxNow)
                                        liveX = (dragStartLiveX + totalDelta.x).coerceIn(allowLeft, allowRight)
                                        liveY = (dragStartLiveY + totalDelta.y).coerceIn(minYPxNow, maxYDrag)
                                        val nearStash = liveX < -curWPx * 0.22f || liveX > (fullWPxNow - padHPxNow - curWPx) + curWPx * 0.22f
                                        if (nearStash && !stashArmed) {
                                            Haptics.fire(view, Hx.THRESHOLD)
                                            stashArmed = true
                                        } else if (!nearStash) {
                                            stashArmed = false
                                        }
                                    }
                                }
                            }

                            if (!moved && !pinching && !cornerResizing) {
                                if (stashedNow != 0) {
                                    val pullRight = stashedNow > 0
                                    stashedSide = 0
                                    dockedRight = pullRight
                                    Haptics.fire(view, Hx.TICK)
                                    val wPx = with(density) { liveW.dp.toPx() }
                                    val hPx = wPx / aspectNow.coerceAtLeast(0.45f)
                                    val mx = (fullWPxNow - padHPxNow - wPx).coerceAtLeast(minXPxNow)
                                    val my = (fullHPxNow - bottomClearPxNow - hPx).coerceAtLeast(minYPxNow)
                                    settleToBounds(liveW, if (pullRight) mx else minXPxNow, liveY.coerceIn(minYPxNow, my))
                                    showControls = true
                                    interactionTick++
                                } else if (upTimeMs - lastTapAtMs in 40L..290L) {
                                    lastTapAtMs = 0L
                                    animateCloseOut(openFull = true)
                                } else {
                                    lastTapAtMs = upTimeMs
                                    Haptics.fire(view, Hx.TAP)
                                    showControls = !showControls
                                    interactionTick++
                                }
                            } else if (pinching || cornerResizing) {
                                isResizing = false
                                activeResizeX = 0
                                activeResizeY = 0
                                resizeBadgeText = ""
                                val finalW = liveW.coerceIn(minWDpNow, maxWDpNow)
                                val wPx = with(density) { finalW.dp.toPx() }
                                val hPx = wPx / aspectNow.coerceAtLeast(0.45f)
                                val mx = (fullWPxNow - padHPxNow - wPx).coerceAtLeast(minXPxNow)
                                val my = (fullHPxNow - bottomClearPxNow - hPx).coerceAtLeast(minYPxNow)
                                val snapRight = (liveX + wPx * 0.5f) >= (fullWPxNow * 0.5f)
                                dockedRight = snapRight
                                Haptics.fire(view, Hx.DRAG_END)
                                settleToBounds(finalW, if (snapRight) mx else minXPxNow, liveY.coerceIn(minYPxNow, my), finalW)
                            } else {
                                isDragging = false
                                val vel = tracker.calculateVelocity()
                                val wPx = with(density) { liveW.dp.toPx() }
                                val hPx = wPx / aspectNow.coerceAtLeast(0.45f)
                                val mx = (fullWPxNow - padHPxNow - wPx).coerceAtLeast(minXPxNow)
                                val my = (fullHPxNow - bottomClearPxNow - hPx).coerceAtLeast(minYPxNow)
                                val projX = liveX + vel.x * 0.14f
                                val projY = (liveY + vel.y * 0.14f).coerceIn(minYPxNow, my)
                                val stashLeft = liveX < -wPx * 0.22f || (liveX < minXPxNow * 2f && vel.x < -1100f)
                                val stashRight = liveX > mx + wPx * 0.22f || (liveX > mx - padHPxNow * 2f && vel.x > 1100f)
                                val nextStash = when {
                                    stashLeft -> -1
                                    stashRight -> 1
                                    else -> 0
                                }
                                stashedSide = nextStash
                                if (nextStash == 0) {
                                    dockedRight = (projX + wPx * 0.5f) >= (fullWPxNow * 0.5f)
                                }
                                val targetX = when (nextStash) {
                                    -1 -> -wPx + stashPeekPx
                                    1 -> fullWPxNow - stashPeekPx
                                    else -> if (dockedRightNow || dockedRight) mx else minXPxNow
                                }
                                val finalX = if (nextStash == 0) (if (dockedRight) mx else minXPxNow) else targetX
                                Haptics.fire(view, if (nextStash != 0) Hx.THRESHOLD else Hx.TICK)
                                settleToBounds(liveW, finalX, projY)
                            }
                        }
                    }
            )

            // 3. Active Corner Glow Arc (appears ONLY during 1-finger corner resize!)
            if (isResizing && activeResizeX != 0 && activeResizeY != 0 && stashedSide == 0) {
                val cornerAlign = when {
                    activeResizeX < 0 && activeResizeY < 0 -> Alignment.TopStart
                    activeResizeX > 0 && activeResizeY < 0 -> Alignment.TopEnd
                    activeResizeX < 0 && activeResizeY > 0 -> Alignment.BottomStart
                    else -> Alignment.BottomEnd
                }
                val arcShape = when {
                    activeResizeX < 0 && activeResizeY < 0 -> RoundedCornerShape(topStart = 14.dp)
                    activeResizeX > 0 && activeResizeY < 0 -> RoundedCornerShape(topEnd = 14.dp)
                    activeResizeX < 0 && activeResizeY > 0 -> RoundedCornerShape(bottomStart = 14.dp)
                    else -> RoundedCornerShape(bottomEnd = 14.dp)
                }
                Box(
                    Modifier
                        .align(cornerAlign)
                        .padding(3.dp)
                        .size(20.dp)
                        .border(2.5.dp, style.accent, arcShape)
                )
            }

            // 4. Live Size Tier Pill (shown ONLY while actively resizing!)
            AnimatedVisibility(
                visible = isResizing && resizeBadgeText.isNotEmpty() && stashedSide == 0,
                enter = fadeIn(tween(90)) + scaleIn(initialScale = 0.85f),
                exit = fadeOut(tween(120)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 7.dp)
            ) {
                Text(
                    resizeBadgeText,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(Capsule)
                        .background(Color.Black.copy(alpha = 0.64f), Capsule)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            // 5. Floating Controls Overlay (exact parity with MiniPipOverlay!)
            AnimatedVisibility(
                visible = showControls && stashedSide == 0 && !isDragging && !isResizing,
                enter = fadeIn(tween(105, easing = SpiderMotion.EaseApple)),
                exit = fadeOut(tween(120, easing = SpiderMotion.EaseExit)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(Modifier.fillMaxSize()) {
                    // Top-Left: Expand back to Spider Player full screen
                    PipActionButton(
                        contentDescription = "Open player",
                        size = 30.dp,
                        hitWidth = 38.dp,
                        hitHeight = 38.dp,
                        hapticKind = Hx.WINDOW_OPEN,
                        backgroundBrush = glassFill,
                        borderBrush = glassRim,
                        modifier = Modifier.align(Alignment.TopStart).padding(start = 7.dp, top = 7.dp),
                        onClick = { animateCloseOut(openFull = true) }
                    ) {
                        Icon(AppleIcons.Fullscreen, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    }

                    // Top-Right: Close PiP
                    PipActionButton(
                        contentDescription = "Close PiP",
                        size = 30.dp,
                        hitWidth = 38.dp,
                        hitHeight = 38.dp,
                        hapticKind = Hx.WINDOW_CLOSE,
                        backgroundBrush = glassFill,
                        borderBrush = glassRim,
                        modifier = Modifier.align(Alignment.TopEnd).padding(end = 7.dp, top = 7.dp),
                        onClick = { animateCloseOut(openFull = false) }
                    ) {
                        Icon(AppleIcons.Close, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    }

                    // Bottom-Center: Identical 3-Button Frosted Glass Capsule [Audio | Apple Blue Play/Pause | Next]
                    Row(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 6.dp, end = 6.dp, bottom = 7.dp)
                            .height(38.dp)
                            .shadow(10.dp, Capsule, clip = false)
                            .clip(Capsule)
                            .background(glassFill, Capsule)
                            .border(0.95.dp, glassRim, Capsule)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PipActionButton(
                            contentDescription = "Audio only",
                            size = 32.dp,
                            hitWidth = 38.dp,
                            hitHeight = 38.dp,
                            hapticKind = Hx.TOGGLE_ON,
                            background = Color.Transparent,
                            onClick = {
                                showControls = false
                                OnlineVideoPip.enterAudioOnly()
                            }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_pip_audio),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        PipActionButton(
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            size = 32.dp,
                            hitWidth = 40.dp,
                            hitHeight = 38.dp,
                            hapticKind = if (isPlaying) Hx.TOGGLE_OFF else Hx.TOGGLE_ON,
                            backgroundBrush = blueFill,
                            borderBrush = blueRim,
                            onClick = {
                                interactionTick++
                                OnlineVideoPip.togglePlay()
                            }
                        ) {
                            AnimatedContent(
                                targetState = if (isBuffering) 2 else if (isPlaying) 1 else 0,
                                transitionSpec = {
                                    (fadeIn(tween(80)) + scaleIn(SpiderMotion.SpringBloom, initialScale = 0.78f)) togetherWith
                                        (fadeOut(tween(55)) + scaleOut(tween(55), targetScale = 0.78f))
                                },
                                label = "onlinePipPlayIcon"
                            ) { btnState ->
                                if (btnState == 2) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = SpiderInk.Black,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(if (btnState == 1) R.drawable.ic_pip_pause else R.drawable.ic_pip_play),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(SpiderInk.Black),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        PipActionButton(
                            contentDescription = "Next video",
                            size = 32.dp,
                            hitWidth = 38.dp,
                            hitHeight = 38.dp,
                            enabled = hasNext,
                            hapticKind = Hx.TICK,
                            background = Color.Transparent,
                            onClick = {
                                interactionTick++
                                OnlineVideoPip.playNext()
                            }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_pip_next),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color.White.copy(alpha = if (hasNext) 1f else 0.36f)),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Unified Ambient-Tinted Audio Pill for Spider Player (both Audio-Only Video & Music),
 * matching Spider Browser's YouTube Audio Pill 1:1 (same height, ambient gradient, rim,
 * horizontal swipe-to-dismiss, PiP restore button when video, solid white Play/Pause, Next).
 */
@Composable
private fun BoxScope.SpiderUnifiedAudioPill(
    s: BrowserState,
    title: String,
    subtitle: String,
    thumbBmp: android.graphics.Bitmap?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasVideo: Boolean,
    hasNext: Boolean,
    mediaFabVisible: Boolean,
    onOpen: () -> Unit,
    onRestorePip: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val audioBottom = if (s.onTop) 12.dp else s.dockRoom + 10.dp
    val audioEndPad = if (mediaFabVisible) 76.dp else 12.dp
    val thumbImage = remember(thumbBmp) { thumbBmp?.takeIf { !it.isRecycled }?.asImageBitmap() }
    val ambientColor = remember(thumbBmp) { extractPillAmbientColor(thumbBmp) }
    val pillBrush = remember(ambientColor) {
        val leftTint = androidx.compose.ui.graphics.lerp(ambientColor, Color(0xFF080B12), 0.10f)
        val midTint = androidx.compose.ui.graphics.lerp(ambientColor, Color(0xFF080A11), 0.34f)
        val rightTint = androidx.compose.ui.graphics.lerp(ambientColor, Color(0xFF0A090B), 0.68f)
        Brush.horizontalGradient(0.00f to leftTint, 0.50f to midTint, 1.00f to rightTint)
    }
    val pillRimBrush = remember {
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.42f),
            0.48f to Color.White.copy(alpha = 0.14f),
            1.0f to Color.White.copy(alpha = 0.28f)
        )
    }
    val enterAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        Haptics.fire(view, Hx.WINDOW_OPEN)
        enterAnim.animateTo(1f, SpiderMotion.SpringBloom)
    }
    val swipeOffset = remember { Animatable(0f) }
    var swipeLiveX by remember { mutableFloatStateOf(0f) }
    var swipeDragging by remember { mutableStateOf(false) }
    var dismissArmed by remember { mutableStateOf(false) }
    val shownSub = when {
        isBuffering -> "Loading…"
        isPlaying -> subtitle
        else -> "Paused"
    }

    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .comfortableNavBarsPadding()
            .padding(start = 12.dp, end = audioEndPad, bottom = audioBottom)
            .widthIn(min = 240.dp, max = 388.dp)
            .fillMaxWidth()
            .height(58.dp)
            .graphicsLayer {
                val e = enterAnim.value.coerceIn(0f, 1.04f)
                val x = if (swipeDragging) swipeLiveX else swipeOffset.value
                val w = size.width.coerceAtLeast(1f)
                val swipeFrac = (abs(x) / w).coerceIn(0f, 1f)
                translationX = x
                translationY = (1f - e.coerceIn(0f, 1f)) * 28.dp.toPx()
                val sc = 0.93f + 0.07f * e
                scaleX = sc
                scaleY = sc
                rotationZ = (x / w).coerceIn(-1f, 1f) * 3.0f
                alpha = ((1f - swipeFrac * 0.72f) * e.coerceIn(0f, 1f)).coerceIn(0f, 1f)
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        swipeDragging = true
                        swipeLiveX = swipeOffset.value
                        dismissArmed = false
                        Haptics.fire(view, Hx.TICK)
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        swipeLiveX += dragAmount
                        val armed = abs(swipeLiveX) > size.width * 0.34f
                        if (armed && !dismissArmed) Haptics.fire(view, Hx.THRESHOLD)
                        dismissArmed = armed
                    },
                    onDragEnd = {
                        val finalX = swipeLiveX
                        val shouldDismiss = abs(finalX) > size.width * 0.34f
                        scope.launch {
                            swipeOffset.snapTo(finalX)
                            swipeDragging = false
                            if (shouldDismiss) {
                                Haptics.fire(view, Hx.WINDOW_CLOSE)
                                swipeOffset.animateTo(if (finalX >= 0f) size.width * 1.15f else -size.width * 1.15f, tween(160))
                                onDismiss()
                            } else {
                                swipeOffset.animateTo(0f, SpiderMotion.SpringFluid)
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            swipeOffset.snapTo(swipeLiveX)
                            swipeDragging = false
                            swipeOffset.animateTo(0f, SpiderMotion.SpringFluid)
                        }
                    }
                )
            }
            .shadow(16.dp, Capsule, clip = false)
            .clip(Capsule)
            .background(pillBrush, Capsule)
            .border(0.95.dp, pillRimBrush, Capsule)
            .padding(start = 8.dp, end = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left: Artwork + Title + Subtitle (tap opens Spider Player!)
            Row(
                Modifier
                    .weight(1f)
                    .clip(Capsule)
                    .clickableHaptic(kind = Hx.WINDOW_OPEN, onClick = onOpen)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f), CircleShape)
                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbImage != null) {
                        Image(
                            bitmap = thumbImage,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(AppleIcons.MusicNote, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(11.dp),
                                color = Color.White.copy(alpha = 0.88f),
                                strokeWidth = 1.6.dp
                            )
                        } else {
                            AudioEqualizerBars(
                                playing = isPlaying,
                                color = Color.White,
                                secondaryColor = Color.White.copy(alpha = 0.86f)
                            )
                        }
                        Text(
                            shownSub,
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right controls: PiP Restore (video only) | Prominent Solid White Play/Pause | Next
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (hasVideo) {
                    PipActionButton(
                        contentDescription = "Switch to video PiP",
                        size = 32.dp,
                        hapticKind = Hx.WINDOW_OPEN,
                        background = Color.Transparent,
                        onClick = onRestorePip
                    ) {
                        Icon(
                            AppleIcons.PictureInPictureAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                PipActionButton(
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    size = 40.dp,
                    hapticKind = if (isPlaying) Hx.TOGGLE_OFF else Hx.TOGGLE_ON,
                    background = Color.White,
                    onClick = onTogglePlay
                ) {
                    AnimatedContent(
                        targetState = if (isBuffering) 2 else if (isPlaying) 1 else 0,
                        transitionSpec = {
                            (fadeIn(tween(85)) + scaleIn(SpiderMotion.SpringBloom, initialScale = 0.76f)) togetherWith
                                (fadeOut(tween(60)) + scaleOut(tween(60), targetScale = 0.76f))
                        },
                        label = "spiderUnifiedPillPlay"
                    ) { btnState ->
                        if (btnState == 2) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color(0xFF0C101A),
                                strokeWidth = 2.2.dp
                            )
                        } else {
                            Image(
                                painter = painterResource(if (btnState == 1) R.drawable.ic_pip_pause else R.drawable.ic_pip_play),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(Color(0xFF0C101A)),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                PipActionButton(
                    contentDescription = "Next",
                    size = 32.dp,
                    enabled = hasNext,
                    hapticKind = Hx.TAP,
                    background = Color.Transparent,
                    onClick = onNext
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_pip_next),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color.White.copy(alpha = if (hasNext) 1f else 0.36f)),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
