package com.spider.browser

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.cos
import kotlin.math.sin

/** The design's four backgrounds: a slanted wash of four colours with four soft lights drifting over it. */
object Walls {
    const val AURORA = 0
    const val OCEAN = 1
    const val SUNSET = 2
    const val MIDNIGHT = 3
    val NAMES = listOf("Aurora", "Ocean", "Sunset", "Midnight")

    /** The one in use, shared by every screen of the app. */
    var current by mutableIntStateOf(AURORA)
    private var loaded = false

    fun load(ctx: Context) {
        if (loaded) return
        loaded = true
        current = ctx.applicationContext.getSharedPreferences("liquid", Context.MODE_PRIVATE).getInt("wall", AURORA).coerceIn(AURORA, MIDNIGHT)
    }

    internal class Wash(val angle: Float, val colors: IntArray, val stops: FloatArray)

    private fun wash(angle: Float, a: Long, b: Long, c: Long, d: Long, second: Float, third: Float) =
        Wash(angle, intArrayOf(a.toInt(), b.toInt(), c.toInt(), d.toInt()), floatArrayOf(0f, second, third, 1f))

    private val light = arrayOf(
        wash(155f, 0xFFC7F0FF, 0xFFDBEAFE, 0xFFEDE9FE, 0xFFFCE7F3, 0.34f, 0.68f),
        wash(160f, 0xFFCFFAFE, 0xFFBAE6FD, 0xFF93C5FD, 0xFFA5F3FC, 0.35f, 0.70f),
        wash(155f, 0xFFFEF3C7, 0xFFFED7AA, 0xFFFECDD3, 0xFFE9D5FF, 0.38f, 0.72f),
        wash(160f, 0xFFE0E7FF, 0xFFDBEAFE, 0xFFE0E7FF, 0xFFE2E8F0, 0.42f, 0.78f)
    )
    private val dark = arrayOf(
        wash(155f, 0xFF071326, 0xFF0F1D3A, 0xFF1D1138, 0xFF2A1236, 0.42f, 0.76f),
        wash(160f, 0xFF041923, 0xFF082F49, 0xFF0C4A6E, 0xFF115E59, 0.45f, 0.80f),
        wash(155f, 0xFF27101F, 0xFF431407, 0xFF4C0519, 0xFF2E1065, 0.40f, 0.75f),
        wash(160f, 0xFF090D1A, 0xFF111827, 0xFF1E1B4B, 0xFF0F172A, 0.42f, 0.78f)
    )
    private val lights = arrayOf(
        intArrayOf(0x38BDF8, 0xA855F7, 0x34D399, 0xF472B6), intArrayOf(0x06B6D4, 0x2563EB, 0x14B8A6, 0x60A5FA),
        intArrayOf(0xFB923C, 0xF43F5E, 0xFACC15, 0xC084FC), intArrayOf(0x4F46E5, 0x0EA5E9, 0x7C3AED, 0xEC4899)
    )
    private val midnightShares = floatArrayOf(0.68f, 0.58f, 0.62f, 0.42f)

    internal fun wash(wall: Int, night: Boolean) = (if (night) dark else light)[wall]
    internal fun light(wall: Int, n: Int) = lights[wall][n]
    internal fun share(wall: Int, n: Int) = if (wall == MIDNIGHT) midnightShares[n] else SHARE
}

private const val DAYBREAK_LOOP_MS = 36_000L

/**
 * Process-wide monotonic frame-delta clock for [AppBackground]:
 *  - Deduplicates VSync frames (`frameNanos <= prev`) so overlapping screens always run at exact 1x speed & stay 100% pixel-synced.
 *  - Ignores pause/background gaps (`dt > 100ms`) so returning from Android Recents / app switch resumes from the EXACT
 *    frozen snapshot phase with ZERO sudden jump!
 *  - Wraps seamlessly modulo 2π with pure integer harmonics for an invisible infinite loop.
 */
private object DaybreakClock {
    private const val TWO_PI = 2.0 * Math.PI
    private const val RAD_PER_NS = TWO_PI / (DAYBREAK_LOOP_MS * 1_000_000.0)
    private const val MAX_FRAME_GAP_NS = 100_000_000L
    private const val MAX_STEP_NS = 50_000_000L

    private var accumRad: Double = 0.0
    private var lastFrameNanos: Long = 0L

    val phaseState = mutableFloatStateOf(0f)

    private var lastEmitNanos: Long = 0L

    fun tick(frameNanos: Long, minEmitIntervalNs: Long = 0L) {
        val prev = lastFrameNanos
        if (prev == 0L) {
            lastFrameNanos = frameNanos
            lastEmitNanos = frameNanos
            return
        }
        if (frameNanos <= prev) return
        val dt = frameNanos - prev
        lastFrameNanos = frameNanos
        if (dt > MAX_FRAME_GAP_NS) {
            lastEmitNanos = frameNanos
            return
        }
        val clamped = if (dt > MAX_STEP_NS) MAX_STEP_NS else dt
        accumRad = (accumRad + clamped * RAD_PER_NS) % TWO_PI
        if (minEmitIntervalNs <= 0L || frameNanos - lastEmitNanos >= minEmitIntervalNs) {
            lastEmitNanos = frameNanos
            phaseState.floatValue = accumRad.toFloat()
        }
    }
}

private const val SHARE = 0.88f

// How a disc blurred as much as the design's looks from its middle to its edge.
private val FADE_STOPS = floatArrayOf(0f, 0.30f, 0.48f, 0.62f, 0.76f, 0.88f, 1f)
private val FADE = floatArrayOf(1f, 0.96f, 0.80f, 0.54f, 0.25f, 0.08f, 0f)

/** Paints one background; the shaders are made once per size and colour. */
private class WallPainter {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN) }
    private val place = Matrix()
    private var key = Triple(-1, 0f, 0f)
    private val discs = arrayOfNulls<RadialGradient>(4)

    fun draw(canvas: Canvas, w: Float, h: Float, density: Float, wall: Int, night: Boolean, strength: Float, turn: Float) {
        val now = Triple(wall * 1000 + (strength * 100).toInt() * 2 + if (night) 1 else 0, w, h)
        if (now != key) {
            key = now
            val wash = Walls.wash(wall, night)
            // A CSS angle: 0 points up and it turns clockwise; the line is long enough to reach the corners.
            val a = Math.toRadians(wash.angle.toDouble())
            val dx = sin(a).toFloat()
            val dy = -cos(a).toFloat()
            val half = (kotlin.math.abs(w * dx) + kotlin.math.abs(h * dy)) / 2f
            paint.shader = LinearGradient(
                w / 2 - dx * half, h / 2 - dy * half, w / 2 + dx * half, h / 2 + dy * half,
                wash.colors, wash.stops, Shader.TileMode.CLAMP
            )
            for (n in 0..3) {
                val alpha = Walls.share(wall, n) * strength * 255
                val rgb = Walls.light(wall, n)
                discs[n] = RadialGradient(0f, 0f, 1f, IntArray(FADE.size) { ((alpha * FADE[it]).toInt() shl 24) or rgb }, FADE_STOPS, Shader.TileMode.CLAMP)
            }
        }
        canvas.drawRect(0f, 0f, w, h, paint)
        if (strength <= 0.005f) return
        // The design is drawn for a phone 393 dp wide; larger screens get larger lights.
        val dp = density * (minOf(w, h) / density / 393f).coerceIn(1f, 2.4f)
        for (n in 0..3) {
            val size = floatArrayOf(320f, 360f, 340f, 220f)[n]
            val x = when (n) { 0 -> 100f * dp; 1 -> w + 100f * dp - 180f * dp; 2 -> w * 0.10f + 170f * dp; else -> w * 0.84f - 110f * dp }
            val y = when (n) { 0 -> 100f * dp; 1 -> h * 0.18f + 180f * dp; 2 -> h + 80f * dp - 170f * dp; else -> h * 0.74f - 110f * dp }
            val phase = turn * (if (n % 2 == 0) 1f else 2f) + n * 1.7f
            val swing = sin(phase)
            // The blur spreads the disc by about its own radius.
            val r = (size / 2 + 52f) * dp * (1f + 0.06f * swing)
            place.setScale(r, r)
            place.postTranslate(x + 24f * dp * swing, y + 28f * dp * cos(phase))
            val disc = discs[n] ?: continue
            disc.setLocalMatrix(place)
            glow.shader = disc
            canvas.drawRect(0f, 0f, w, h, glow)
        }
    }
}

/** The background behind the start page, the panels and the players. */
@Composable
fun AppBackground(modifier: Modifier = Modifier) {
    val night = LocalPalette.current.dark
    val wall = Walls.current
    val strength = LocalGlassStyle.current.bgGlow.coerceIn(0f, 1f)
    if (LocalViewerScrollBridge.current?.capturingScrollShot == true) {
        Box(modifier.fillMaxSize().background(LocalPalette.current.bg))
        return
    }
    val drifts = strength > 0.005f && !PerfTier.lightGpu
    val turn = DaybreakClock.phaseState
    LaunchedEffect(drifts) {
        // 30 steps a second are plenty for lights this slow and soft.
        while (drifts) withFrameNanos { DaybreakClock.tick(it, 33_333_333L) }
    }
    val painter = remember { WallPainter() }
    Box(
        modifier.fillMaxSize().drawBehind {
            if (size.width > 1f && size.height > 1f) {
                painter.draw(drawContext.canvas.nativeCanvas, size.width, size.height, density, wall, night, strength, turn.floatValue)
            }
        }
    )
}
