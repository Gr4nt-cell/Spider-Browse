package com.spider.browser

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.roundToInt

// Paints what the interface written in Blood decided (spiderwebview/ui_scene.blood describes the picture). Nothing here
// knows what a dock or a menu is: it paints glass, text, drawings and site badges where it is told and reports touches.

private object Kind {
    const val END = 0
    const val GLASS = 1
    const val FILL = 2
    const val TEXT = 3
    const val ICON = 4
    const val SITE = 5
    const val FIELD = 6
    const val HIT = 7
    const val BLUR = 8
    const val CLOCK = 9
    const val GROUP = 10
    const val SCROLL = 11
    const val RING = 12
}

private const val HIT_HOLD = 1
private const val HIT_SWIPE = 2
private const val HIT_QUIET = 4
private const val HIT_OFF = 8
private const val HIT_FLICK = 16

/** One thing to paint. Lengths are in dp. */
@Immutable
internal data class Node(
    val kind: Int, val flags: Int, val align: Int, val lines: Int, val id: Int,
    val x: Float, val y: Float, val w: Float, val h: Float,
    val radius: Float, val alpha: Float, val color: Color, val color2: Int,
    val size: Float, val weight: Int, val extra: Int, val text: String, val label: String,
    val inside: Picture
)

/** Things painted one after the other; plain drawings that follow each other are painted together. */
@Immutable
internal data class Picture(val nodes: List<Node>) {
    companion object {
        val Empty = Picture(emptyList())

        /** Reads a picture; [moving] says whether another one should follow with the next frame. */
        fun read(data: ByteArray?): Pair<Picture, Boolean> {
            if (data == null || data.isEmpty()) return Empty to false
            val from = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
            val moving = from.get().toInt() != 0
            return part(from, data) to moving
        }

        private fun part(from: ByteBuffer, data: ByteArray): Picture {
            val out = ArrayList<Node>()
            fun dp() = from.int / 16f
            fun half() = from.short.toInt() and 0xFFFF
            fun words(n: Int) = String(data, from.position(), n, Charsets.UTF_8).also { from.position(from.position() + n) }
            while (from.remaining() >= 48) {
                val kind = from.get().toInt()
                val flags = from.get().toInt()
                val align = from.get().toInt()
                val lines = from.get().toInt()
                val id = from.int
                val x = dp(); val y = dp(); val w = dp(); val h = dp()
                val radius = half() / 16f
                val alpha = half() / 1000f
                val color = from.int
                val color2 = from.int
                val size = half() / 16f
                val weight = half()
                val extra = half()
                val text = half()
                val label = half()
                half()
                val said = words(text)
                val spoken = words(label)
                if (kind == Kind.END) break
                val inside = if (kind == Kind.GROUP || kind == Kind.SCROLL) part(from, data) else Empty
                out.add(Node(kind, flags, align, lines, id, x, y, w, h, radius, alpha, Color(color), color2, size, weight, extra, said, spoken, inside))
            }
            return Picture(out)
        }
    }
}

/** What the painter reports. */
internal interface Touches {
    fun tap(id: Int)
    fun hold(id: Int)
    fun flick(id: Int)
    fun typed(text: String)
    fun entered()
    /** The gesture along the address bar, [width] dp wide: changes tabs, or opens the tab overview. */
    fun slide(width: Float): Modifier
}

/** True on the start page, whose wallpaper is calm enough for thin glass on phones that can't blur. */
internal val LocalOnWall = staticCompositionLocalOf { false }

private fun Modifier.at(n: Node): Modifier = at(n.x, n.y, n.w, n.h)

private fun Modifier.at(x: Float, y: Float, w: Float, h: Float): Modifier = layout { it, room ->
    val left = (x * density).roundToInt()
    val top = (y * density).roundToInt()
    val wide = (((x + w) * density).roundToInt() - left).coerceAtLeast(0)
    val high = (((y + h) * density).roundToInt() - top).coerceAtLeast(0)
    val placed = it.measure(Constraints.fixed(wide, high))
    layout(wide.coerceIn(room.minWidth, room.maxWidth), high.coerceIn(room.minHeight, room.maxHeight)) { placed.place(left, top) }
}

@Composable
internal fun PaintPicture(picture: Picture, touches: Touches, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier.fillMaxSize()) { Parts(picture, touches) }
    }
}

@Composable
private fun Parts(picture: Picture, touches: Touches) {
    // Plain drawings are gathered until something that is more than a drawing has to go on top of them.
    val steps = remember(picture) {
        val out = ArrayList<Any>()
        var plain = ArrayList<Node>()
        val hits = ArrayList<Node>()
        fun flush() {
            if (plain.isNotEmpty()) { out.add(Picture(plain)); plain = ArrayList() }
            out.addAll(hits)
            hits.clear()
        }
        for (n in picture.nodes) when (n.kind) {
            Kind.FILL, Kind.TEXT, Kind.ICON, Kind.RING, Kind.CLOCK -> plain.add(n)
            Kind.HIT -> hits.add(n)
            else -> { flush(); out.add(n) }
        }
        flush()
        out
    }
    val seen = HashMap<Int, Int>()
    for (step in steps) {
        if (step is Picture) {
            Drawings(step, picture)
            continue
        }
        val n = step as Node
        val name = n.kind * 1_000_000 + n.id
        val nth = seen.merge(name, 1, Int::plus)
        key(name, nth) {
            when (n.kind) {
                Kind.GLASS -> Box(Modifier.at(n).designGlass(RoundedCornerShape(n.radius.dp), n.color))
                Kind.SITE -> Box(Modifier.at(n)) { SiteBadge(hostOf(n.text), n.w.dp, n.label) }
                Kind.HIT -> Hit(n, touches)
                Kind.BLUR -> Veil(n)
                Kind.FIELD -> Field(n, touches)
                Kind.GROUP -> Group(n, touches)
                Kind.SCROLL -> Scroller(n, touches)
            }
        }
    }
}

@Composable
private fun Group(n: Node, touches: Touches) {
    val clip = if (n.flags and 1 != 0) Modifier.clip(RoundedCornerShape(n.radius.dp)) else Modifier.graphicsLayer {
        alpha = n.alpha
        scaleX = n.extra / 1000f
        scaleY = n.extra / 1000f
    }
    Box(Modifier.at(n).then(clip)) { Parts(n.inside, touches) }
}

@Composable
private fun Scroller(n: Node, touches: Touches) {
    val state: ScrollState = rememberScrollState()
    Box(
        Modifier.at(n)
            .then(if (n.radius > 0f) Modifier.clip(RoundedCornerShape(n.radius.dp)) else Modifier.clip(RectangleShape))
            .verticalScroll(state)
    ) {
        Box(Modifier.fillMaxWidth().height(maxOf(n.color2 / 16f, n.h).dp)) { Parts(n.inside, touches) }
    }
}

/** The blurred page behind something that covers the whole screen, or a plain shade behind a sheet. */
@Composable
private fun Veil(n: Node) {
    val dark = n.color.red < 0.5f
    val live = n.size > 8f && LocalGlassBackdrop.current != null && Build.VERSION.SDK_INT >= 31 && !PerfTier.lightGpu
    val base = Modifier.at(n).graphicsLayer { alpha = n.alpha }
    if (live) Box(base.liquidBackdrop(RectangleShape, dark, n.color, n.size, refractionScale = 0.4f))
    else Box(base.background(if (n.size > 8f) n.color.copy(alpha = 0.93f) else n.color))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Hit(n: Node, touches: Touches) {
    val view = LocalView.current
    val off = n.flags and HIT_OFF != 0
    if (n.flags and HIT_QUIET != 0) {
        val holds = n.flags and HIT_HOLD != 0
        Box(
            Modifier.at(n)
                .then(if (n.label.isNotEmpty()) Modifier.semantics { contentDescription = n.label } else Modifier)
                .pointerInput(n.id, holds) {
                    detectTapGestures(
                        onTap = { touches.tap(n.id) },
                        onLongPress = if (holds) ({ performHold(view); touches.hold(n.id) }) else null
                    )
                }
        )
        return
    }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val ink = LocalPalette.current.textPrimary
    Box(
        Modifier.at(n)
            .then(if (n.flags and HIT_SWIPE != 0) touches.slide(n.w) else Modifier)
            .then(if (n.flags and HIT_FLICK != 0) Modifier.flicks { touches.flick(n.id) } else Modifier)
            .semantics { contentDescription = n.label }
            .combinedClickable(
                interactionSource = source, indication = null, enabled = !off, role = Role.Button,
                onLongClick = if (n.flags and HIT_HOLD != 0) ({ performHold(view); touches.hold(n.id) }) else null,
                onClick = { performTap(view); touches.tap(n.id) }
            )
            .drawBehind {
                if (pressed) drawRoundRect(ink.copy(alpha = 0.10f), cornerRadius = CornerRadius(n.radius.dp.toPx()))
            }
    )
}

/** Calls [done] when a finger flicks upwards from here. */
private fun Modifier.flicks(done: () -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
            val up = down.position.y - change.position.y
            if (up > 30.dp.toPx() && up > abs(change.position.x - down.position.x)) {
                change.consume()
                done()
                return@awaitEachGesture
            }
            if (change.changedToUpIgnoreConsumed()) return@awaitEachGesture
        }
    }
}

@Composable
private fun Field(n: Node, touches: Touches) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var edition by remember { mutableIntStateOf(n.extra) }
    var value by remember { mutableStateOf(TextFieldValue(n.text, TextRange(0, n.text.length))) }
    if (edition != n.extra) {
        edition = n.extra
        value = TextFieldValue(n.text, TextRange(n.text.length))
    }
    LaunchedEffect(Unit) {
        runCatching { focus.requestFocus() }
        keyboard?.show()
    }
    val style = TextStyle(color = n.color, fontSize = n.size.sp, fontWeight = FontWeight(n.weight))
    Box(Modifier.at(n), contentAlignment = Alignment.CenterStart) {
        if (value.text.isEmpty()) Text(n.label, style = style.copy(color = n.color.copy(alpha = 0.55f)), maxLines = 1, overflow = TextOverflow.Ellipsis)
        BasicTextField(
            value = value,
            onValueChange = {
                val same = it.text == value.text
                value = it
                if (!same) touches.typed(it.text)
            },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(Color(n.color2)),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go, keyboardType = KeyboardType.Uri),
            keyboardActions = KeyboardActions(onGo = { keyboard?.hide(); touches.entered() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = n.label }
        )
    }
}

// ── Plain drawings ───────────────────────────────────────────────────────────

private val paths = HashMap<String, Path>()

private fun drawing(data: String): Path = paths.getOrPut(data) {
    runCatching { PathParser().parsePathString(data).toPath() }.getOrElse { Path() }
}

@Composable
private fun Drawings(run: Picture, whole: Picture) {
    val measurer = rememberTextMeasurer(cacheSize = 48)
    val density = LocalDensity.current
    // Large text settings are followed as far as the design has room for them.
    val grow = density.fontScale.coerceIn(0.9f, 1.15f) / density.fontScale
    val spoken = remember(run, whole) {
        val hits = whole.nodes.filter { it.kind == Kind.HIT && it.label.isNotEmpty() && it.flags and HIT_QUIET == 0 }
        run.nodes.filter { t ->
            (t.kind == Kind.TEXT || t.kind == Kind.CLOCK) && hits.none { t.x + t.w / 2 in it.x..(it.x + it.w) && t.y + t.h / 2 in it.y..(it.y + it.h) }
        }.joinToString(", ") { it.text }
    }
    Box(
        Modifier.fillMaxSize()
            .then(if (spoken.isEmpty()) Modifier else Modifier.semantics { contentDescription = spoken })
            .drawWithCache {
                val texts = run.nodes.map { n ->
                    when (n.kind) {
                        Kind.TEXT -> lay(measurer, n, n.size * grow, density.density)
                        Kind.CLOCK -> lay(measurer, n, n.size, density.density)
                        else -> null
                    }
                }
                onDrawBehind {
                    run.nodes.forEachIndexed { i, n ->
                        when (n.kind) {
                            Kind.FILL -> fill(n)
                            Kind.RING -> ring(n)
                            Kind.ICON -> icon(n)
                            Kind.TEXT -> texts[i]?.let { drawText(it, n.color, spot(n, it)) }
                            Kind.CLOCK -> texts[i]?.let { clock(n, it, spot(n, it)) }
                        }
                    }
                }
            }
    )
}

private fun lay(measurer: TextMeasurer, n: Node, size: Float, density: Float): TextLayoutResult = measurer.measure(
    n.text,
    TextStyle(
        fontSize = size.sp, fontWeight = FontWeight(n.weight),
        letterSpacing = if (n.size > 40f) (-0.02).em else if (n.size > 12f) (-0.01).em else 0.em,
        lineHeight = if (n.lines > 1) (size * 1.28f).sp else androidx.compose.ui.unit.TextUnit.Unspecified,
        textAlign = when (n.align) { 1 -> TextAlign.Center; 2 -> TextAlign.Right; else -> TextAlign.Left }
    ),
    overflow = TextOverflow.Ellipsis, softWrap = n.lines > 1, maxLines = n.lines.coerceAtLeast(1),
    constraints = (n.w * density).roundToInt().coerceAtLeast(0).let { Constraints(minWidth = it, maxWidth = it) }
)

private fun DrawScope.spot(n: Node, text: TextLayoutResult): Offset =
    Offset(n.x.dp.toPx(), n.y.dp.toPx() + if (n.lines > 1) 0f else (n.h.dp.toPx() - text.size.height) / 2f)

private fun DrawScope.fill(n: Node) {
    val from = Offset(n.x.dp.toPx(), n.y.dp.toPx())
    val size = Size(n.w.dp.toPx(), n.h.dp.toPx())
    val end = Color(n.color2)
    val round = CornerRadius(n.radius.dp.toPx())
    if (end == n.color) {
        if (n.color.alpha > 0f) drawRoundRect(n.color, from, size, round)
        return
    }
    val brush = Brush.linearGradient(
        listOf(n.color, end), start = from,
        end = if (n.flags and 1 != 0) Offset(from.x + size.width, from.y + size.height) else Offset(from.x, from.y + size.height)
    )
    drawRoundRect(brush, from, size, round)
}

private fun DrawScope.ring(n: Node) {
    val wide = n.size.dp.toPx()
    drawRoundRect(
        n.color, Offset(n.x.dp.toPx() + wide / 2, n.y.dp.toPx() + wide / 2),
        Size(n.w.dp.toPx() - wide, n.h.dp.toPx() - wide),
        CornerRadius((n.radius.dp.toPx() - wide / 2).coerceAtLeast(0f)), Stroke(wide)
    )
}

private fun DrawScope.icon(n: Node) {
    val scale = n.w.dp.toPx() / 24f
    val left = n.x.dp.toPx()
    val top = n.y.dp.toPx()
    withTransform({
        translate(left, top)
        scale(scale, scale, Offset.Zero)
    }) {
        drawPath(drawing(n.text), n.color, style = Stroke(n.extra / 1000f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** The clock is glass itself: lit from above, with a bright rim. Its label holds the colours. */
private fun DrawScope.clock(n: Node, text: TextLayoutResult, at: Offset) {
    val c = n.label.split(' ').mapNotNull { it.toLongOrNull(16)?.let { v -> Color(v.toInt()) } }
    if (c.size < 6) return
    if (n.flags and 1 != 0) {
        drawText(text, Brush.linearGradient(listOf(c[4], c[5]), Offset(text.size.width * 0.3f, 0f), Offset(text.size.width * 0.7f, text.size.height.toFloat())), at, alpha = 1f, drawStyle = Fill)
        return
    }
    val h = text.size.height.toFloat()
    drawText(text, Color(0xFF0F172A), at.copy(y = at.y + 4.dp.toPx()), alpha = 0.12f, drawStyle = Fill)
    drawText(text, Brush.verticalGradient(0.12f to c[0], 0.52f to c[1], 0.92f to c[2], startY = 0f, endY = h), at, alpha = 1f, drawStyle = Fill)
    drawText(text, Brush.verticalGradient(0.1f to c[3], 0.9f to c[3].copy(alpha = c[3].alpha * 0.55f), startY = 0f, endY = h), at, alpha = 1f, drawStyle = Stroke(1.2.dp.toPx(), join = StrokeJoin.Round))
}

// ── Glass ────────────────────────────────────────────────────────────────────

/**
 * The design's glass: what is behind it blurred and richer in colour, a thin [fill], light from the top left and a rim
 * that catches it at two corners. Phones that can't blur get a denser fill instead, so text stays readable.
 */
internal fun Modifier.designGlass(shape: Shape, fill: Color): Modifier = composed {
    val dark = fill.red < 0.5f
    val live = LocalGlassBackdrop.current != null && Build.VERSION.SDK_INT >= 31 && !PerfTier.lightGpu
    val plain = when {
        LocalOnWall.current -> fill.copy(alpha = (fill.alpha + if (dark) 0.10f else 0.20f).coerceAtMost(0.95f))
        dark -> fill.copy(alpha = (fill.alpha + 0.44f).coerceIn(0.86f, 0.97f))
        else -> fill.copy(alpha = (fill.alpha + 0.50f).coerceIn(0.88f, 0.97f))
    }
    var m: Modifier = this
    if (!PerfTier.low) m = m.outerShadow(shape, 22.dp, 9.dp, Color(0xFF0F172A).copy(alpha = if (dark) 0.40f else 0.17f))
    m = m.clip(shape)
    m = if (live) m.liquidBackdrop(shape, dark, fill, blurDp = 14f) else m.background(plain)
    m.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val none = Color.White.copy(alpha = 0f)
        val k = if (dark) 0.5f else 1f
        val sheen = Brush.radialGradient(
            0f to Color.White.copy(alpha = 0.30f * k), 1f to none,
            center = Offset(size.width * 0.18f, 0f), radius = (size.maxDimension * 0.6f).coerceAtLeast(1f)
        )
        val rim = Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.85f * k), 0.38f to Color.White.copy(alpha = 0.22f * k),
            0.62f to Color.White.copy(alpha = 0.10f * k), 1f to Color.White.copy(alpha = 0.50f * k),
            start = Offset.Zero, end = Offset(size.width, size.height)
        )
        val top = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.55f * k), 1f to none, startY = 0f, endY = 7.dp.toPx().coerceAtMost(size.height)
        )
        // On white pages a white rim alone would not show where the glass ends.
        val edge = if (dark) none else Color(0xFF0F172A).copy(alpha = 0.07f)
        val thin = Stroke(2.dp.toPx())
        val soft = Stroke(5.dp.toPx())
        onDrawBehind {
            drawRect(sheen)
            drawOutline(outline, top, style = soft)
            drawOutline(outline, edge, style = thin)
            drawOutline(outline, rim, style = thin)
        }
    }
}
