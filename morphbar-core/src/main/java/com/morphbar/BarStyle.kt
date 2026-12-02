package com.morphbar

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * One destination in the bar.
 *
 * Give it an [icon] (ImageVector, e.g. `Icons.Rounded.Home`) or a [painter]
 * (e.g. `{ painterResource(R.drawable.ic_home) }`). The `selected*` variants are shown while selected.
 *
 * @param tintIcon false keeps the icon's own colors (multicolor drawables, logos, avatars).
 * @param selectedColor this item's icon and label color when selected, instead of [BarColors.selectedContent].
 * @param indicatorColor indicator color while this item is selected, instead of [BarColors.indicator].
 */
@Immutable
data class BarItem(
    val label: String,
    val icon: ImageVector? = null,
    val selectedIcon: ImageVector? = icon,
    val painter: (@Composable () -> Painter)? = null,
    val selectedPainter: (@Composable () -> Painter)? = painter,
    val tintIcon: Boolean = true,
    val selectedColor: Color? = null,
    val indicatorColor: Color? = null,
)

/** When item labels are shown under the icons. */
enum class LabelMode { Always, SelectedOnly, Never }

/** What each item shows: its icon (plus label per [LabelMode]), only a dot, or only its label text. */
enum class ItemDisplay { Icon, Dot, Text }

/**
 * Colors the bar parts read. Materials and indicators decide how to use them:
 * a neon material draws its border with [accent] → [accentSecondary], for example.
 *
 * [selectedLabel] / [unselectedLabel] default to the icon colors; set them to color labels differently.
 */
@Immutable
data class BarColors(
    val container: Color,
    val selectedContent: Color,
    val unselectedContent: Color,
    val indicator: Color,
    val accent: Color = indicator,
    val accentSecondary: Color = accent,
    val selectedLabel: Color? = null,
    val unselectedLabel: Color? = null,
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

/** Default label text: 11sp, medium weight. Color is always taken from [BarColors]. */
val DefaultLabelStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)

/**
 * The full look of a bar: three independent parts ([shape], [material], [indicator])
 * plus colors, text and sizing. Mix any shape with any material and indicator.
 *
 * @param iconSize size of unselected icons.
 * @param selectedIconSize size of the selected icon (animates); null = same as [iconSize].
 * @param labelStyle text style of labels and of [ItemDisplay.Text] items: size, weight, font, letter spacing.
 * @param selectedLabelStyle style for the selected item's label; null = [labelStyle].
 * @param labelSpacing space between an icon and its label.
 * @param dotSize / [selectedDotSize] sizes used by [ItemDisplay.Dot].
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
    val selectedIconSize: Dp? = null,
    val labelStyle: TextStyle = DefaultLabelStyle,
    val selectedLabelStyle: TextStyle? = null,
    val labelSpacing: Dp = 2.dp,
    val dotSize: Dp = 6.dp,
    val selectedDotSize: Dp = 14.dp,
    val animationSpec: AnimationSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow,
    ),
)
