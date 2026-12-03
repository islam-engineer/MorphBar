package com.morphbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.floor

/**
 * A bottom navigation bar whose look comes entirely from [style].
 *
 * @param centerAction content shown in the shape's center gap (e.g. a FAB), only used
 * when [BarShape.centerGap] is greater than zero.
 */
@Composable
fun MorphBar(
    items: List<BarItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: BarStyle = BarStyle(),
    centerAction: (@Composable () -> Unit)? = null,
) {
    require(items.isNotEmpty()) { "MorphBar needs at least one item" }
    val animatedIndex = animateFloatAsState(
        targetValue = selectedIndex.coerceIn(0, items.lastIndex).toFloat(),
        animationSpec = style.animationSpec,
        label = "MorphBarIndex",
    )
    val density = LocalDensity.current
    val gapPx = with(density) { style.shape.centerGap.toPx() }
    val insetPx = with(density) { style.shape.horizontalInset.toPx() }
    val labelShiftPx = with(density) {
        val labelUnderIcon = style.itemDisplay == ItemDisplay.Icon && style.labelMode != LabelMode.Never
        if (labelUnderIcon) {
            // Half of (label line + spacing): the icon sits this far above center.
            val fontSize = style.labelStyle.fontSize.takeIf { it.isSp } ?: DefaultLabelStyle.fontSize
            fontSize.toPx() * 1.3f / 2f + style.labelSpacing.toPx() / 2f
        } else 0f
    }
    val count = items.size
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    // Per-item indicator colors fade into each other when the selection moves.
    val indicatorColor = animateColorAsState(
        targetValue = items[safeIndex].indicatorColor ?: style.colors.indicator,
        label = "MorphBarIndicatorColor",
    )

    Box(
        modifier
            .padding(
                start = style.horizontalMargin,
                end = style.horizontalMargin,
                bottom = style.bottomMargin,
            )
            .fillMaxWidth()
            .height(style.height)
            // Static shapes: the container (with its blurs and shadows) is drawn here, outside the
            // animated layer below, so it is recorded once and not repainted on every animation frame.
            .drawWithCache {
                val staticPath = if (style.shape.followsSelection) null
                else style.shape.createPath(size, size.width / 2f, count, this)
                onDrawBehind {
                    if (staticPath != null) with(style.material) { drawContainer(staticPath, style.colors) }
                }
            }
            // Separate layer: animation reads below only invalidate this layer.
            .graphicsLayer()
            .drawBehind {
                val ltrX = insetPx + slotCenterX(animatedIndex.value, count, size.width - 2 * insetPx, gapPx)
                // Row places item 0 on the right in RTL, so mirror the anchor too.
                val anchorX = if (layoutDirection == LayoutDirection.Rtl) size.width - ltrX else ltrX
                if (style.shape.followsSelection) {
                    // Moving shapes (notch, bump, wave) are rebuilt every frame.
                    val path = style.shape.createPath(size, anchorX, count, this)
                    with(style.material) { drawContainer(path, style.colors) }
                }
                val colors = indicatorColor.value.let {
                    if (it == style.colors.indicator) style.colors else style.colors.copy(indicator = it)
                }
                with(style.indicator) {
                    drawIndicator(Offset(anchorX, size.height / 2f - labelShiftPx), colors, labelShiftPx)
                }
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = style.shape.horizontalInset)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                if (gapPx > 0f && index == count / 2) {
                    Spacer(Modifier.width(style.shape.centerGap))
                }
                MorphBarSlot(
                    item = item,
                    index = index,
                    selected = index == selectedIndex,
                    animatedIndex = animatedIndex,
                    style = style,
                    onClick = { onItemSelected(index) },
                )
            }
        }
        if (centerAction != null && gapPx > 0f) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = style.shape.centerActionOffset),
            ) { centerAction() }
        }
    }
}

@Composable
private fun RowScope.MorphBarSlot(
    item: BarItem,
    index: Int,
    selected: Boolean,
    animatedIndex: State<Float>,
    style: BarStyle,
    onClick: () -> Unit,
) {
    val colors = style.colors
    val tint by animateColorAsState(
        targetValue = if (selected) item.selectedColor ?: colors.selectedContent else colors.unselectedContent,
        label = "MorphBarTint",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) {
            item.selectedColor ?: colors.selectedLabel ?: colors.selectedContent
        } else {
            colors.unselectedLabel ?: colors.unselectedContent
        },
        label = "MorphBarLabelColor",
    )
    val labelStyle = (if (selected) style.selectedLabelStyle ?: style.labelStyle else style.labelStyle)
        .merge(TextStyle(color = labelColor))
    val showLabel = when (style.labelMode) {
        LabelMode.Always -> true
        LabelMode.SelectedOnly -> selected
        LabelMode.Never -> false
    }
    val liftPx = with(LocalDensity.current) { style.indicator.selectedIconLift.toPx() }

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (style.itemDisplay) {
            ItemDisplay.Icon -> {
                val iconSize by animateDpAsState(
                    targetValue = if (selected) style.selectedIconSize ?: style.iconSize else style.iconSize,
                    label = "MorphBarIconSize",
                )
                val painter = itemPainter(item, selected)
                // Fixed-size slot (the largest icon size) so labels line up while sizes animate.
                val slot = maxOf(style.iconSize, style.selectedIconSize ?: style.iconSize)
                Box(Modifier.size(slot), contentAlignment = Alignment.Center) {
                    if (painter != null) {
                        Image(
                            painter = painter,
                            contentDescription = if (showLabel) null else item.label,
                            colorFilter = if (item.tintIcon) ColorFilter.tint(tint) else null,
                            modifier = Modifier
                                .size(iconSize)
                                .graphicsLayer {
                                    // Read in the layer block: animating the lift never recomposes.
                                    val fraction = (1f - abs(animatedIndex.value - index)).coerceIn(0f, 1f)
                                    translationY = -liftPx * fraction
                                },
                        )
                    }
                }
                AnimatedVisibility(visible = showLabel) {
                    BasicText(
                        text = item.label,
                        style = labelStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = style.labelSpacing),
                    )
                }
            }
            ItemDisplay.Dot -> {
                val dot by animateDpAsState(
                    targetValue = if (selected) style.selectedDotSize else style.dotSize,
                    label = "MorphBarDot",
                )
                Box(
                    Modifier
                        .size(dot)
                        .background(tint, CircleShape)
                        .semantics { contentDescription = item.label },
                )
            }
            ItemDisplay.Text -> BasicText(
                text = item.label,
                style = labelStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The item's painter for its state: [BarItem.painter] wins over [BarItem.icon]; null when it has neither. */
@Composable
internal fun itemPainter(item: BarItem, selected: Boolean): Painter? {
    val painterFactory = if (selected) item.selectedPainter ?: item.painter else item.painter
    if (painterFactory != null) return painterFactory()
    val vector = (if (selected) item.selectedIcon else null) ?: item.icon ?: return null
    return rememberVectorPainter(vector)
}

/** Center x of the slot at a (possibly fractional, mid-animation) [index]. */
internal fun slotCenterX(index: Float, count: Int, width: Float, gap: Float): Float {
    val slot = (width - gap) / count
    fun center(i: Int): Float = slot * (i + 0.5f) + if (gap > 0f && i >= count / 2) gap else 0f
    val lower = floor(index).toInt().coerceIn(0, count - 1)
    val upper = (lower + 1).coerceAtMost(count - 1)
    val fraction = index - lower
    return center(lower) + (center(upper) - center(lower)) * fraction
}
