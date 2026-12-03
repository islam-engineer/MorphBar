package com.morphbar

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos

/**
 * The outline of the bar container.
 *
 * Kept free of android.* APIs on purpose, so it can move to Compose Multiplatform `commonMain`.
 */
@Stable
interface BarShape {
    /** Space kept free in the middle of the item row, e.g. for a center FAB. */
    val centerGap: Dp get() = 0.dp

    /** Vertical offset of the center action from the bar's top edge. */
    val centerActionOffset: Dp get() = 0.dp

    /** True when the path depends on the selected item, so it is rebuilt while animating. */
    val followsSelection: Boolean get() = false

    /** Extra start/end padding for the items, so edge items stay clear of the corners. */
    val horizontalInset: Dp get() = 0.dp

    /**
     * Builds the outline for a bar of [size] holding [itemCount] items;
     * [anchorX] is the selected item's center.
     */
    fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path
}

/**
 * Floating capsule. [cornerRadius] null = fully rounded ends.
 * Give it a [centerGap] to hold an inline or raised center action.
 */
data class PillBarShape(
    val cornerRadius: Dp? = null,
    override val centerGap: Dp = 0.dp,
    override val centerActionOffset: Dp = 0.dp,
) : BarShape {
    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path {
        val r = cornerRadius?.let { with(density) { it.toPx() } } ?: (size.height / 2f)
        return Path().apply { addRoundRect(RoundRect(size.toRect(), CornerRadius(r))) }
    }
}

/** Rectangle with separate top and bottom corner radii (bottom 0 = docked to screen edge). */
data class RoundedBarShape(
    val topCorner: Dp = 24.dp,
    val bottomCorner: Dp = 24.dp,
    override val centerGap: Dp = 0.dp,
    override val centerActionOffset: Dp = 0.dp,
) : BarShape {
    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path =
        with(density) { buildBarPath(size, topCorner.toPx(), bottomCorner.toPx()) }
}

/** Two separate capsules: the first half of the items on the left, the rest on the right. */
data class SplitDockBarShape(val gap: Dp = 12.dp) : BarShape {
    override val centerGap: Dp get() = gap

    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path {
        val g = with(density) { gap.toPx() }
        val leftWidth = (size.width - g) * (itemCount / 2) / itemCount.coerceAtLeast(1)
        val r = CornerRadius(size.height / 2f)
        return Path().apply {
            if (leftWidth > 0f) addRoundRect(RoundRect(0f, 0f, leftWidth, size.height, r))
            addRoundRect(RoundRect(leftWidth + g, 0f, size.width, size.height, r))
        }
    }
}

/** Fixed notch in the middle, cradling a center action (FAB) of [fabSize]. */
data class CenterNotchBarShape(
    val fabSize: Dp = 56.dp,
    val notchMargin: Dp = 6.dp,
    val cornerRadius: Dp = 24.dp,
) : BarShape {
    private val notchRadius get() = fabSize / 2 + notchMargin
    override val centerGap: Dp get() = notchRadius * 3
    override val centerActionOffset: Dp get() = -(fabSize / 2)

    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path =
        with(density) {
            val r = notchRadius.toPx()
            buildBarPath(
                size = size,
                topCorner = cornerRadius.toPx(),
                bottomCorner = cornerRadius.toPx(),
                notchCenterX = size.width / 2f,
                notchRadius = r,
                notchDepth = r,
            )
        }
}

/** Notch that slides to the selected item. Pairs well with [RaisedCircleIndicator]. */
data class FollowNotchBarShape(
    val notchRadius: Dp = 34.dp,
    val notchDepth: Dp = 34.dp,
    val cornerRadius: Dp = 24.dp,
) : BarShape {
    override val followsSelection: Boolean get() = true
    override val horizontalInset: Dp get() = 24.dp

    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path =
        with(density) {
            buildBarPath(
                size = size,
                topCorner = cornerRadius.toPx(),
                bottomCorner = cornerRadius.toPx(),
                notchCenterX = anchorX,
                notchRadius = notchRadius.toPx(),
                notchDepth = notchDepth.toPx(),
            )
        }
}

/** Convex bump that rises above the selected item. */
data class BumpBarShape(
    val bumpRadius: Dp = 36.dp,
    val bumpHeight: Dp = 14.dp,
    val cornerRadius: Dp = 24.dp,
) : BarShape {
    override val followsSelection: Boolean get() = true
    override val horizontalInset: Dp get() = 24.dp

    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path =
        with(density) {
            buildBarPath(
                size = size,
                topCorner = cornerRadius.toPx(),
                bottomCorner = cornerRadius.toPx(),
                notchCenterX = anchorX,
                notchRadius = bumpRadius.toPx(),
                notchDepth = -bumpHeight.toPx(),
            )
        }
}

/** Rolling wave along the top edge whose crest follows the selected item. */
data class WaveBarShape(
    val amplitude: Dp = 6.dp,
    val wavelength: Dp = 88.dp,
    val bottomCorner: Dp = 24.dp,
) : BarShape {
    override val followsSelection: Boolean get() = true

    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density): Path =
        with(density) {
            val amp = amplitude.toPx()
            val len = wavelength.toPx()
            val bc = bottomCorner.toPx().coerceAtMost(size.height / 2f)
            val w = size.width
            val h = size.height
            fun y(x: Float) = amp * (1f - cos(2f * PI.toFloat() * (x - anchorX) / len))
            Path().apply {
                moveTo(0f, y(0f))
                var x = 0f
                while (x < w) {
                    x = (x + 4f).coerceAtMost(w)
                    lineTo(x, y(x))
                }
                lineTo(w, h - bc)
                if (bc > 0f) arcTo(Rect(w - 2 * bc, h - 2 * bc, w, h), 0f, 90f, false)
                lineTo(bc, h)
                if (bc > 0f) arcTo(Rect(0f, h - 2 * bc, 2 * bc, h), 90f, 90f, false)
                close()
            }
        }
}

private fun Size.toRect() = Rect(0f, 0f, width, height)

/** Narrowest the outer side of a notch or bump may get near an edge, as a fraction of its normal width. */
private const val MinShoulder = 0.72f

/**
 * Rounded rectangle with an optional smooth dip (positive [notchDepth]) or bump
 * (negative [notchDepth]) in the top edge, centered at [notchCenterX].
 */
internal fun buildBarPath(
    size: Size,
    topCorner: Float,
    bottomCorner: Float,
    notchCenterX: Float = 0f,
    notchRadius: Float = 0f,
    notchDepth: Float = 0f,
): Path {
    val w = size.width
    val h = size.height
    val tc = topCorner.coerceAtMost(h / 2f).coerceAtMost(w / 2f)
    val bc = bottomCorner.coerceAtMost(h / 2f).coerceAtMost(w / 2f)
    val half = notchRadius * 1.35f
    val hasNotch = notchDepth != 0f && notchRadius > 0f && w > 2f * half
    // Near an edge, first narrow the notch's outer side (down to MinShoulder of its width) so the
    // top corner keeps its full radius; only if that is not enough does the corner shrink.
    val cxMin = half * MinShoulder
    val cx = if (hasNotch) notchCenterX.coerceIn(cxMin, w - cxMin) else 0f
    val kLeft = if (hasNotch) ((cx - tc) / half).coerceIn(MinShoulder, 1f) else 1f
    val kRight = if (hasNotch) ((w - cx - tc) / half).coerceIn(MinShoulder, 1f) else 1f
    val left = if (hasNotch) tc.coerceAtMost(cx - half * kLeft).coerceAtLeast(0f) else tc
    val right = if (hasNotch) tc.coerceAtMost(w - cx - half * kRight).coerceAtLeast(0f) else tc

    return Path().apply {
        moveTo(0f, left)
        if (left > 0f) arcTo(Rect(0f, 0f, 2 * left, 2 * left), 180f, 90f, false) else lineTo(0f, 0f)
        if (hasNotch) {
            val rl = notchRadius * kLeft
            val rr = notchRadius * kRight
            lineTo(cx - half * kLeft, 0f)
            cubicTo(cx - rl, 0f, cx - rl, notchDepth, cx, notchDepth)
            cubicTo(cx + rr, notchDepth, cx + rr, 0f, cx + half * kRight, 0f)
        }
        lineTo(w - right, 0f)
        if (right > 0f) arcTo(Rect(w - 2 * right, 0f, w, 2 * right), 270f, 90f, false)
        lineTo(w, h - bc)
        if (bc > 0f) arcTo(Rect(w - 2 * bc, h - 2 * bc, w, h), 0f, 90f, false)
        lineTo(bc, h)
        if (bc > 0f) arcTo(Rect(0f, h - 2 * bc, 2 * bc, h), 90f, 90f, false)
        close()
    }
}
