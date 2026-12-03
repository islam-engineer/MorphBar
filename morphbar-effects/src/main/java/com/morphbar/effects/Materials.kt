package com.morphbar.effects

import android.graphics.BlurMaskFilter
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.morphbar.BarColors
import com.morphbar.BarMaterial

// Blur glows use BlurMaskFilter, which hardware-accelerated canvases support from API 28.
// On older devices the glow is skipped and the crisp stroke/fill still draws.

/** Draws [path] blurred by [radius] — the base of every glow and soft shadow here. */
private fun DrawScope.drawBlurred(
    path: Path,
    radius: Float,
    stroke: Float? = null,
    configure: Paint.() -> Unit,
) {
    if (radius <= 0f) return
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            if (stroke != null) {
                style = PaintingStyle.Stroke
                strokeWidth = stroke
            }
            configure()
        }
        paint.asFrameworkPaint().maskFilter = blurFilter(radius)
        canvas.drawPath(path, paint)
    }
}

// BlurMaskFilter is immutable and the same few radii are used over and over, so reuse them
// instead of creating native objects on every draw. Drawing happens on the main thread only.
private val blurFilters = HashMap<Float, BlurMaskFilter>()

private fun blurFilter(radius: Float): BlurMaskFilter {
    if (blurFilters.size > 32) blurFilters.clear()
    return blurFilters.getOrPut(radius) { BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL) }
}

/** Fill plus a thin border in [BarColors.accent], optionally glowing. */
class OutlineMaterial(
    private val width: Dp = 1.5.dp,
    private val glow: Dp = 0.dp,
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        drawPath(path, colors.container)
        drawBlurred(path, glow.toPx(), stroke = width.toPx() * 2f) { color = colors.accent }
        drawPath(path, colors.accent, style = Stroke(width.toPx()))
    }
}

/** Two-tone glowing border, [BarColors.accent] → [BarColors.accentSecondary]. */
class NeonMaterial(
    private val width: Dp = 1.5.dp,
    private val glow: Dp = 10.dp,
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        val brush = Brush.horizontalGradient(listOf(colors.accent, colors.accentSecondary))
        drawPath(path, colors.container)
        drawBlurred(path, glow.toPx(), stroke = width.toPx() * 3f) {
            brush.applyTo(size, this, alpha = 0.9f)
        }
        drawPath(path, brush, style = Stroke(width.toPx()))
    }
}

/** Soft-UI extrusion: light shadow top-left, dark shadow bottom-right. Use on mid-tone backgrounds. */
class NeumorphicMaterial(
    private val distance: Dp = 5.dp,
    private val blur: Dp = 10.dp,
    private val lightShadow: Color = Color.White.copy(alpha = 0.75f),
    private val darkShadow: Color = Color.Black.copy(alpha = 0.22f),
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        val d = distance.toPx()
        translate(d, d) { drawBlurred(path, blur.toPx()) { color = darkShadow } }
        translate(-d, -d) { drawBlurred(path, blur.toPx()) { color = lightShadow } }
        drawPath(path, colors.container)
    }
}

/** Thick border and a hard offset shadow, both in [BarColors.accent]. */
class BrutalistMaterial(
    private val borderWidth: Dp = 2.5.dp,
    private val shadowOffset: Dp = 5.dp,
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        val o = shadowOffset.toPx()
        translate(o, o) { drawPath(path, colors.accent) }
        drawPath(path, colors.container)
        drawPath(path, colors.accent, style = Stroke(borderWidth.toPx()))
    }
}

/**
 * Translucent frosted tint with a specular top edge.
 * v0.1 fallback: no real backdrop blur yet (planned with RenderEffect on API 31+).
 */
class FrostedGlassMaterial(
    private val opacity: Float = 0.55f,
    private val highlight: Color = Color.White.copy(alpha = 0.35f),
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        drawPath(
            path,
            Brush.verticalGradient(
                listOf(
                    colors.container.copy(alpha = opacity),
                    colors.container.copy(alpha = opacity * 0.6f),
                ),
            ),
        )
        drawPath(
            path,
            Brush.verticalGradient(listOf(highlight, Color.Transparent)),
            style = Stroke(1.dp.toPx()),
        )
    }
}

/** Iridescent pastel gradient with a glassy rim. */
class HolographicMaterial(
    private val spectrum: List<Color> = listOf(
        Color(0xFFB8F3FF),
        Color(0xFFD9C2FF),
        Color(0xFFFFC6E8),
        Color(0xFFFFF1B8),
        Color(0xFFB8FFD9),
    ),
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        drawPath(
            path,
            Brush.linearGradient(spectrum, start = Offset.Zero, end = Offset(size.width, size.height)),
            alpha = 0.9f,
        )
        drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(1.dp.toPx()))
    }
}

/**
 * Liquid glass: translucent body, a bright sheen across the top half and a two-sided rim.
 * v0.1 approximation without backdrop blur.
 */
class LiquidGlassMaterial(
    private val opacity: Float = 0.35f,
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        drawPath(path, colors.container.copy(alpha = opacity))
        clipPath(path) {
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    endY = size.height * 0.55f,
                ),
            )
        }
        drawPath(
            path,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.75f),
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.45f),
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            style = Stroke(1.2.dp.toPx()),
        )
    }
}

/** Thick outer frame, a gap, then a thin inner line — all inside the outline, in [BarColors.accent]. */
class DoubleBorderMaterial(
    private val outer: Dp = 3.dp,
    private val gap: Dp = 3.dp,
    private val inner: Dp = 1.2.dp,
) : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        val o = outer.toPx()
        val g = gap.toPx()
        val i = inner.toPx()
        drawPath(path, colors.container)
        clipPath(path) {
            // Strokes are centered on the path; clipping keeps the inner half only.
            drawPath(path, colors.accent, style = Stroke(2 * (o + g + i)))
            drawPath(path, colors.container, style = Stroke(2 * (o + g)))
            drawPath(path, colors.accent, style = Stroke(2 * o))
        }
    }
}
