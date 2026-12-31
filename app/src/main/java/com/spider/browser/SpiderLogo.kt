package com.spider.browser

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/**
 * The Spider logo: a glass spider with a black orb on its back, on a black glass tile
 * with soft aurora glows.
 * All gradients, paths, and strokes are cached per size in [drawWithCache] (0 allocations per frame).
 */
@Composable
fun SpiderLogo(size: Dp, modifier: Modifier = Modifier, corner: Float = 0.2237f) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * corner))
            .drawWithCache {
                val px = this.size.minDimension
                val u = px / 72f
                fun x(v: Float): Float = (v - 18f) * u
                fun p(xv: Float, yv: Float): Offset = Offset(x(xv), x(yv))

                val bgMain = Brush.linearGradient(
                    0f to lc(0x4A4A50), 0.46f to lc(0x1C1C1F), 1f to lc(0x050506),
                    start = p(0f, 0f), end = p(108f, 108f)
                )
                val bgTopLeft = Brush.radialGradient(
                    0f to lc(0xFFFFFF, .22f), 0.55f to lc(0xFFFFFF, .10f), 1f to lc(0xFFFFFF, 0f),
                    center = p(22f, 12f), radius = (74f * u).coerceAtLeast(1f)
                )
                val bgAurora = Brush.radialGradient(
                    0f to lc(0x9A9AA2, .25f), 0.5f to lc(0x9A9AA2, .08f), 1f to lc(0x9A9AA2, 0f),
                    center = p(6f, 104f), radius = (62f * u).coerceAtLeast(1f)
                )
                val bgViolet = Brush.radialGradient(
                    0f to lc(0x8A8A92, .19f), 1f to lc(0x8A8A92, 0f),
                    center = p(100f, 22f), radius = (46f * u).coerceAtLeast(1f)
                )
                val bgDepth = Brush.linearGradient(
                    0f to lc(0x000000, 0f), 0.6f to lc(0x000000, .03f), 1f to lc(0x000000, .30f),
                    start = p(0f, 0f), end = p(0f, 108f)
                )

                val ox = 54f;   val oy = 61f
                val orbR = 5f
                fun legs(dy: Float) = Path().apply {
                        moveTo(x(56f), x(45f + dy)); lineTo(x(64.5f), x(38f + dy)); lineTo(x(68f), x(27.5f + dy))
                        moveTo(x(57f), x(49f + dy)); lineTo(x(70.5f), x(44.5f + dy)); lineTo(x(77.5f), x(36f + dy))
                        moveTo(x(57f), x(54f + dy)); lineTo(x(70.5f), x(57.5f + dy)); lineTo(x(77.5f), x(67f + dy))
                        moveTo(x(56f), x(58f + dy)); lineTo(x(65f), x(65.5f + dy)); lineTo(x(68f), x(79f + dy))
                        moveTo(x(52f), x(45f + dy)); lineTo(x(43.5f), x(38f + dy)); lineTo(x(40f), x(27.5f + dy))
                        moveTo(x(51f), x(49f + dy)); lineTo(x(37.5f), x(44.5f + dy)); lineTo(x(30.5f), x(36f + dy))
                        moveTo(x(51f), x(54f + dy)); lineTo(x(37.5f), x(57.5f + dy)); lineTo(x(30.5f), x(67f + dy))
                        moveTo(x(52f), x(58f + dy)); lineTo(x(43f), x(65.5f + dy)); lineTo(x(40f), x(79f + dy))
                }
                fun oval(cy: Float, rx: Float, ry: Float) = Rect(p(54f - rx, cy - ry), p(54f + rx, cy + ry))

                val legPath = legs(0f)
                val legShadow = legs(1.8f)
                val belly = Path().apply { addOval(oval(60f, 9.5f, 12f)) }
                val bellyShadow = Path().apply { addOval(oval(61.8f, 10.5f, 13f)) }
                val head = Path().apply { addOval(oval(43f, 6f, 6f)) }
                val shadowColor = lc(0x000000, .05f)
                val shadowStrokes = Array(5) { i ->
                    Stroke(width = (4.4f + 0.9f * i) * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
                }
                val legStroke = Stroke(width = 4.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val legColor = lc(0xF4F4F6)
                val body = Brush.linearGradient(
                    0f to lc(0xFFFFFF), 0.55f to lc(0xF7F7F9), 1f to lc(0xD2D2D8),
                    start = p(54f, 37f), end = p(54f, 72f)
                )
                val orbCenter = p(ox, oy)
                val orbFill = Brush.radialGradient(
                    0f to lc(0xFFFFFF), 0.28f to lc(0x6A6A70), 0.72f to lc(0x26262A), 1f to lc(0x0B0B0D),
                    center = p(ox - 1.7f, oy - 2f), radius = (orbR * 1.55f * u).coerceAtLeast(1f)
                )
                val orbSpecCenter = p(ox - 1.6f, oy - 1.9f)
                val orbSpecColor = lc(0xFFFFFF, .95f)

                onDrawBehind {
                    drawRect(bgMain)
                    drawRect(bgTopLeft)
                    drawRect(bgAurora)
                    drawRect(bgViolet)
                    drawRect(bgDepth)
                    for (stroke in shadowStrokes) {
                        drawPath(legShadow, shadowColor, style = stroke)
                        drawPath(bellyShadow, shadowColor)
                    }
                    drawPath(legPath, legColor, style = legStroke)
                    drawPath(belly, body)
                    drawPath(head, body)
                    drawCircle(orbFill, radius = orbR * u, center = orbCenter)
                    drawCircle(orbSpecColor, radius = u, center = orbSpecCenter)
                }
            }
    )
}

private fun lc(rgb: Int, a: Float = 1f): Color = Color((0xFF shl 24) or rgb).copy(alpha = a)

