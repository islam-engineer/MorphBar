package com.morphbar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Small built-in icons drawn with paths, so the islands need no icon dependency
 * (and stay Compose Multiplatform friendly).
 */
enum class Glyph { Play, Pause, Next, Previous, Close, Mic, Plus, Send, Repeat }

@Composable
fun GlyphIcon(glyph: Glyph, tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier.size(size)) { drawGlyph(glyph, tint) }
}

internal fun DrawScope.drawGlyph(glyph: Glyph, color: Color) {
    val s = min(size.width, size.height)
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f
    fun p(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)
    val stroke = s * 0.1f

    fun triangle(a: Offset, b: Offset, c: Offset) = Path().apply {
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
    }

    fun line(a: Offset, b: Offset) = drawLine(color, a, b, strokeWidth = stroke, cap = StrokeCap.Round)

    fun bar(x0: Float, x1: Float, y0: Float = 0.2f, y1: Float = 0.8f) = drawRoundRect(
        color,
        topLeft = p(x0, y0),
        size = Size((x1 - x0) * s, (y1 - y0) * s),
        cornerRadius = CornerRadius(s * 0.04f),
    )

    when (glyph) {
        Glyph.Play -> drawPath(triangle(p(0.28f, 0.18f), p(0.84f, 0.5f), p(0.28f, 0.82f)), color)
        Glyph.Pause -> {
            bar(0.24f, 0.42f)
            bar(0.58f, 0.76f)
        }
        Glyph.Next -> {
            drawPath(triangle(p(0.18f, 0.2f), p(0.64f, 0.5f), p(0.18f, 0.8f)), color)
            bar(0.68f, 0.8f)
        }
        Glyph.Previous -> {
            drawPath(triangle(p(0.82f, 0.2f), p(0.36f, 0.5f), p(0.82f, 0.8f)), color)
            bar(0.2f, 0.32f)
        }
        Glyph.Close -> {
            line(p(0.26f, 0.26f), p(0.74f, 0.74f))
            line(p(0.74f, 0.26f), p(0.26f, 0.74f))
        }
        Glyph.Plus -> {
            line(p(0.5f, 0.2f), p(0.5f, 0.8f))
            line(p(0.2f, 0.5f), p(0.8f, 0.5f))
        }
        Glyph.Mic -> {
            drawRoundRect(
                color,
                topLeft = p(0.38f, 0.1f),
                size = Size(0.24f * s, 0.46f * s),
                cornerRadius = CornerRadius(0.12f * s),
            )
            drawArc(
                color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = p(0.26f, 0.28f),
                size = Size(0.48f * s, 0.42f * s),
                style = Stroke(stroke * 0.8f, cap = StrokeCap.Round),
            )
            line(p(0.5f, 0.7f), p(0.5f, 0.86f))
        }
        Glyph.Send -> drawPath(
            Path().apply {
                val a = p(0.14f, 0.18f); val b = p(0.88f, 0.5f); val c = p(0.14f, 0.82f); val d = p(0.28f, 0.5f)
                moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
            },
            color,
        )
        Glyph.Repeat -> {
            drawRoundRect(
                color,
                topLeft = p(0.18f, 0.3f),
                size = Size(0.64f * s, 0.4f * s),
                cornerRadius = CornerRadius(0.14f * s),
                style = Stroke(stroke * 0.8f),
            )
            drawPath(triangle(p(0.6f, 0.18f), p(0.74f, 0.3f), p(0.6f, 0.42f)), color)
        }
    }
}
