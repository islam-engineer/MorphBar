package com.morphbar

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** One destination in the bar. */
@Immutable
data class BarItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/** When item labels are shown under the icons. */
enum class LabelMode { Always, SelectedOnly, Never }

/** What each item shows: its icon (plus label per [LabelMode]), only a dot, or only its label text. */
enum class ItemDisplay { Icon, Dot, Text }

/**
 * Colors the bar parts read. Materials and indicators decide how to use them:
 * a neon material draws its border with [accent] → [accentSecondary], for example.
 */
@Immutable
data class BarColors(
    val container: Color,
    val selectedContent: Color,
    val unselectedContent: Color,
    val indicator: Color,
    val accent: Color = indicator,
    val accentSecondary: Color = accent,
) {
    companion object {
        val Dark = BarColors(
            container = Color(0xFF1C2030),
            selectedContent = Color.White,
            unselectedContent = Color.White.copy(alpha = 0.55f),
            indicator = Color.White.copy(alpha = 0.12f),
            accent = Color(0xFF4C8DFF),
        )
        val Light = BarColors(
            container = Color.White,
            selectedContent = Color(0xFF111827),
            unselectedContent = Color(0xFF111827).copy(alpha = 0.45f),
            indicator = Color(0xFF111827).copy(alpha = 0.08f),
            accent = Color(0xFF2563EB),
        )
    }
}

/**
 * The full look of a bar: three independent parts ([shape], [material], [indicator])
 * plus colors and sizing. Mix any shape with any material and indicator.
 */
@Immutable
data class BarStyle(
    val shape: BarShape = PillBarShape(),
    val material: BarMaterial = SolidMaterial,
    val indicator: BarIndicator = PillIndicator(),
    val colors: BarColors = BarColors.Dark,
    val height: Dp = 64.dp,
    val horizontalMargin: Dp = 16.dp,
    val bottomMargin: Dp = 12.dp,
    val labelMode: LabelMode = LabelMode.Never,
    val itemDisplay: ItemDisplay = ItemDisplay.Icon,
    val iconSize: Dp = 24.dp,
    val animationSpec: AnimationSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow,
    ),
)
