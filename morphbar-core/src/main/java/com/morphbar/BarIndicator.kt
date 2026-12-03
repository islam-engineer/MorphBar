package com.morphbar

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Marks the selected item. Drawn above the container, below the icons. */
@Stable
interface BarIndicator {
    /** How far the selected icon moves up (e.g. into a raised circle). */
    val selectedIconLift: Dp get() = 0.dp

    /** [anchor] is the selected icon's resting center; it slides between items while animating. */
    fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors)

    /**
     * Used when labels show under the icons. [labelShift] is how far (px) the icon was moved up to make
     * room for its label, so icon + label are centered at `anchor.y + labelShift`.
     * By default the indicator ignores the label.
     */
    fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors, labelShift: Float) =
        drawIndicator(anchor, colors)
}

object NoIndicator : BarIndicator {
    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) = Unit
}

/**
 * Rounded background behind the icon. [cornerRadius] null = fully rounded.
 * When labels are shown it grows to cover the icon and its label.
 */
data class PillIndicator(
    val width: Dp = 60.dp,
    val height: Dp = 36.dp,
    val cornerRadius: Dp? = null,
) : BarIndicator {
    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) =
        drawIndicator(anchor, colors, labelShift = 0f)

    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors, labelShift: Float) {
        val w = width.toPx()
        val baseHeight = height.toPx()
        val h = baseHeight + 2f * labelShift
        // Keep the corner of the icon-only pill so a taller pill becomes a rounded rectangle, not an oval.
        val r = cornerRadius?.toPx() ?: (baseHeight / 2f)
        val centerY = anchor.y + labelShift
        drawRoundRect(
            color = colors.indicator,
            topLeft = Offset(anchor.x - w / 2f, centerY - h / 2f),
            size = Size(w, h),
            cornerRadius = CornerRadius(r),
        )
    }
}

/** Small dot under the icon. */
data class DotIndicator(
    val diameter: Dp = 5.dp,
    val offsetY: Dp = 19.dp,
) : BarIndicator {
    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        drawCircle(
            color = colors.indicator,
            radius = diameter.toPx() / 2f,
            center = Offset(anchor.x, anchor.y + offsetY.toPx()),
        )
    }
}

/** Short bar along the bottom (or top) edge. */
data class UnderlineIndicator(
    val width: Dp = 22.dp,
    val thickness: Dp = 3.dp,
    val edgePadding: Dp = 7.dp,
    val atTop: Boolean = false,
) : BarIndicator {
    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        val w = width.toPx()
        val t = thickness.toPx()
        val y = if (atTop) edgePadding.toPx() else size.height - edgePadding.toPx() - t
        drawRoundRect(
            color = colors.indicator,
            topLeft = Offset(anchor.x - w / 2f, y),
            size = Size(w, t),
            cornerRadius = CornerRadius(t / 2f),
        )
    }
}

/** Soft radial glow behind the icon; [beam] adds a bright line on the top edge. */
data class GlowIndicator(
    val radius: Dp = 30.dp,
    val beam: Boolean = false,
) : BarIndicator {
    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        val r = radius.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.indicator.copy(alpha = 0.55f), Color.Transparent),
                center = anchor,
                radius = r,
            ),
            radius = r,
            center = anchor,
        )
        if (beam) {
            val w = 26.dp.toPx()
            val t = 3.dp.toPx()
            drawRoundRect(
                color = colors.indicator,
                topLeft = Offset(anchor.x - w / 2f, 0f),
                size = Size(w, t),
                cornerRadius = CornerRadius(t / 2f),
            )
        }
    }
}

/** Circle that floats above the bar and lifts the selected icon into it. */
data class RaisedCircleIndicator(
    val diameter: Dp = 52.dp,
    val lift: Dp = 30.dp,
) : BarIndicator {
    override val selectedIconLift: Dp get() = lift

    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        drawCircle(
            color = colors.indicator,
            radius = diameter.toPx() / 2f,
            center = Offset(anchor.x, anchor.y - lift.toPx()),
        )
    }
}

/**
 * Glassy water-drop bubble: soft fill, bright rim and a specular highlight.
 * Visual approximation; true refraction (AGSL, API 33+) is planned for v0.2.
 */
data class LensIndicator(
    val diameter: Dp = 44.dp,
    val lift: Dp = 0.dp,
) : BarIndicator {
    override val selectedIconLift: Dp get() = lift

    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        val r = diameter.toPx() / 2f
        val c = Offset(anchor.x, anchor.y - lift.toPx())
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.Black.copy(alpha = 0.18f), Color.Transparent),
                center = c + Offset(0f, r * 0.2f),
                radius = r * 1.12f,
            ),
            radius = r * 1.12f,
            center = c + Offset(0f, r * 0.2f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(colors.indicator.copy(alpha = 0.10f), colors.indicator.copy(alpha = 0.35f)),
                center = c,
                radius = r,
            ),
            radius = r,
            center = c,
        )
        drawCircle(
            brush = Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.9f), Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.6f)),
                start = c - Offset(r, r),
                end = c + Offset(r, r),
            ),
            radius = r,
            center = c,
            style = Stroke(1.5.dp.toPx()),
        )
        // Small highlight near the top rim, kept clear of the icon.
        drawOval(
            color = Color.White.copy(alpha = 0.4f),
            topLeft = c + Offset(-r * 0.48f, -r * 0.84f),
            size = Size(r * 0.56f, r * 0.2f),
        )
    }
}

/**
 * Raised regular polygon (hexagon = 6 sides, diamond = 4) that the selected icon lifts into.
 * [outlined] draws a container-filled shape with an [BarColors.accent] border instead of a solid one.
 */
data class PolygonIndicator(
    val sides: Int = 6,
    val diameter: Dp = 54.dp,
    val lift: Dp = 26.dp,
    val rotationDegrees: Float = 0f,
    val outlined: Boolean = false,
    val glow: Boolean = false,
) : BarIndicator {
    override val selectedIconLift: Dp get() = lift

    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        val r = diameter.toPx() / 2f
        val c = Offset(anchor.x, anchor.y - lift.toPx())
        if (glow) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(colors.accent.copy(alpha = 0.45f), Color.Transparent),
                    center = c,
                    radius = r * 1.6f,
                ),
                radius = r * 1.6f,
                center = c,
            )
        }
        val path = polygonPath(c, r, sides, rotationDegrees)
        if (outlined) {
            drawPath(path, colors.container)
            drawPath(path, colors.accent, style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
        } else {
            drawPath(path, colors.indicator)
        }
    }
}

/** Filled glowing orb; set selectedContent to transparent for the "magnetic dot" look. */
data class OrbIndicator(
    val diameter: Dp = 20.dp,
    val glowRadius: Dp = 30.dp,
) : BarIndicator {
    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        val g = glowRadius.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(colors.indicator.copy(alpha = 0.6f), Color.Transparent),
                center = anchor,
                radius = g,
            ),
            radius = g,
            center = anchor,
        )
        drawCircle(colors.indicator, radius = diameter.toPx() / 2f, center = anchor)
    }
}

/** Regular polygon with its first vertex pointing up, rotated by [rotationDegrees]. */
internal fun polygonPath(center: Offset, radius: Float, sides: Int, rotationDegrees: Float): Path {
    val n = sides.coerceAtLeast(3)
    val start = -PI / 2 + rotationDegrees * PI / 180
    return Path().apply {
        for (i in 0 until n) {
            val a = start + 2 * PI * i / n
            val x = center.x + radius * cos(a).toFloat()
            val y = center.y + radius * sin(a).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/** Draws several indicators on top of each other, in order (e.g. a segment plus a glow). */
data class CombinedIndicator(val indicators: List<BarIndicator>) : BarIndicator {
    constructor(vararg indicators: BarIndicator) : this(indicators.toList())

    override val selectedIconLift: Dp
        get() = indicators.maxOfOrNull { it.selectedIconLift } ?: 0.dp

    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        indicators.forEach { with(it) { drawIndicator(anchor, colors) } }
    }

    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors, labelShift: Float) {
        indicators.forEach { with(it) { drawIndicator(anchor, colors, labelShift) } }
    }
}
