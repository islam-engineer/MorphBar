package com.morphbar

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
data class RadialMenuColors(
    val fab: Color,
    val fabContent: Color,
    val action: Color,
    val actionContent: Color,
)

/**
 * Center button that fans its [actions] out along an arc above it.
 * Use it as MorphBar's `centerAction` with a shape that has a center gap.
 */
@Composable
fun RadialFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    actions: List<BarItem>,
    onActionClick: (Int) -> Unit,
    colors: RadialMenuColors,
    modifier: Modifier = Modifier,
    fabSize: Dp = 56.dp,
    actionSize: Dp = 46.dp,
    radius: Dp = 110.dp,
    // Narrow enough that the outermost actions still clear the top of the bar.
    arcDegrees: Float = 100f,
) {
    val progress = animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "RadialFabProgress",
    )
    val radiusPx = with(LocalDensity.current) { radius.toPx() }

    Box(modifier.size(fabSize), contentAlignment = Alignment.Center) {
        actions.forEachIndexed { index, action ->
            // Spread evenly over the arc, centered straight up.
            val angle = if (actions.size == 1) -PI / 2
            else -PI / 2 - arcDegrees / 2 * PI / 180 + arcDegrees * PI / 180 * index / (actions.size - 1)
            Box(
                Modifier
                    .offset {
                        val p = progress.value
                        IntOffset(
                            (cos(angle) * radiusPx * p).roundToInt(),
                            (sin(angle) * radiusPx * p).roundToInt(),
                        )
                    }
                    .graphicsLayer {
                        val p = progress.value.coerceIn(0f, 1f)
                        alpha = p
                        scaleX = 0.4f + 0.6f * p
                        scaleY = 0.4f + 0.6f * p
                    }
                    .size(actionSize)
                    .clip(CircleShape)
                    .background(colors.action)
                    .clickable(enabled = expanded, role = Role.Button) {
                        onActionClick(index)
                        onExpandedChange(false)
                    }
                    .semantics { contentDescription = action.label },
                contentAlignment = Alignment.Center,
            ) {
                itemPainter(action, selected = false)?.let { painter ->
                    Image(
                        painter = painter,
                        contentDescription = null,
                        colorFilter = if (action.tintIcon) ColorFilter.tint(colors.actionContent) else null,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        Box(
            Modifier
                .size(fabSize)
                .clip(CircleShape)
                .background(colors.fab)
                .clickable(role = Role.Button) { onExpandedChange(!expanded) }
                .semantics { contentDescription = if (expanded) "Close menu" else "Open menu" },
        ) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .padding(fabSize / 4)
                    .graphicsLayer { rotationZ = 45f * progress.value },
            ) { drawGlyph(Glyph.Plus, colors.fabContent) }
        }
    }
}
