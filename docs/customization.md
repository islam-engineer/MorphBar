# Customization

A `BarStyle` is three independent parts plus colors and sizes:

```kotlin
BarStyle(
    shape = FollowNotchBarShape(),         // outline
    material = NeonMaterial(),             // how it's painted (from morphbar-effects)
    indicator = RaisedCircleIndicator(),   // how the selected item is marked
    colors = BarColors.Dark,
    height = 64.dp,
    horizontalMargin = 16.dp,
    bottomMargin = 12.dp,
    labelMode = LabelMode.Never,
    itemDisplay = ItemDisplay.Icon,
    iconSize = 24.dp,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
)
```

Start from a preset and change one part with `copy`:

```kotlin
val myStyle = BarPresets.DualToneNeon.copy(
    shape = FollowNotchBarShape(),
    indicator = RaisedCircleIndicator(),
)
```

## Shapes

| Shape | Notes |
|---|---|
| `PillBarShape(cornerRadius, centerGap, centerActionOffset)` | capsule; `centerGap` makes room for an inline (`offset = 4.dp`) or raised (`offset = -26.dp`) action |
| `RoundedBarShape(topCorner, bottomCorner)` | `bottomCorner = 0.dp` docks to the screen edge |
| `SplitDockBarShape(gap)` | two capsules; first half of the items on the left |
| `CenterNotchBarShape(fabSize, notchMargin)` | fixed notch for a center FAB |
| `FollowNotchBarShape(notchRadius, notchDepth)` | notch slides to the selected item |
| `BumpBarShape(bumpRadius, bumpHeight)` | bump rises over the selected item |
| `WaveBarShape(amplitude, wavelength)` | rolling wave, crest follows the selection |

## Materials

`SolidMaterial` is in core. The rest are in `morphbar-effects`:

| Material | Colors used |
|---|---|
| `OutlineMaterial(width, glow)` | `container`, border = `accent` |
| `NeonMaterial(width, glow)` | gradient `accent` → `accentSecondary` |
| `NeumorphicMaterial(distance, blur)` | `container`; use on a background of the same tone |
| `BrutalistMaterial(borderWidth, shadowOffset)` | border and hard shadow = `accent` |
| `DoubleBorderMaterial(outer, gap, inner)` | frame = `accent` |
| `FrostedGlassMaterial(opacity)` | translucent `container` |
| `LiquidGlassMaterial(opacity)` | translucent `container` + sheen |
| `HolographicMaterial(spectrum)` | its own pastel gradient |

> Glass materials are visual approximations in 0.1 — they don't blur what's behind the bar yet.

## Indicators

| Indicator | Look |
|---|---|
| `PillIndicator(width, height, cornerRadius)` | background behind the icon (square-ish with `cornerRadius`) |
| `DotIndicator`, `UnderlineIndicator(atTop)` | small marks |
| `GlowIndicator(radius, beam)` | soft glow, optional bright line on the top edge |
| `RaisedCircleIndicator(diameter, lift)` | circle above the bar; the icon lifts into it |
| `LensIndicator(diameter, lift)` | glassy water-drop bubble |
| `PolygonIndicator(sides, outlined, glow)` | hexagon (6) or diamond (4), raised |
| `OrbIndicator` | glowing filled dot (set `selectedContent` to transparent) |
| `CombinedIndicator(a, b)` | stack several |
| `NoIndicator` | nothing |

## Colors

```kotlin
BarColors(
    container = Color(0xFF1C2030),       // bar fill
    selectedContent = Color.White,       // selected icon / label
    unselectedContent = Color.White.copy(alpha = 0.55f),
    indicator = Color(0xFF4C8DFF),       // indicator fill
    accent = Color(0xFF22D3EE),          // borders, neon start, FAB color in the sample
    accentSecondary = Color(0xFFD946EF), // neon end
)
```

`BarColors.Dark` and `BarColors.Light` are good starting points. To follow your Material theme:

```kotlin
val colors = BarColors(
    container = MaterialTheme.colorScheme.surfaceContainer,
    selectedContent = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedContent = MaterialTheme.colorScheme.onSurfaceVariant,
    indicator = MaterialTheme.colorScheme.secondaryContainer,
    accent = MaterialTheme.colorScheme.primary,
)
```

## Write your own

All three parts are plain interfaces.

**Shape**: return a `Path`. `anchorX` is the selected item's center; set `followsSelection = true`
if your path uses it (it is then rebuilt every animation frame).

```kotlin
class TicketShape : BarShape {
    override fun createPath(size: Size, anchorX: Float, itemCount: Int, density: Density) = Path().apply {
        val r = size.height / 4
        addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(r)))
    }
}
```

**Material**: paint the path.

```kotlin
object GradientMaterial : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        drawPath(path, Brush.horizontalGradient(listOf(colors.accent, colors.accentSecondary)))
    }
}
```

**Indicator**: draw around `anchor` (the selected icon's center; it slides while animating).

```kotlin
object RingIndicator : BarIndicator {
    override fun DrawScope.drawIndicator(anchor: Offset, colors: BarColors) {
        drawCircle(colors.indicator, radius = 22.dp.toPx(), center = anchor, style = Stroke(2.dp.toPx()))
    }
}
```

## Performance notes

- The slide animation is read during **drawing**, so moving the indicator never recomposes the bar.
- Static shapes build their path once per size; only `followsSelection` shapes rebuild per frame.
- Keep custom `BarStyle`s in a `remember` or a top-level `val` so they aren't recreated each recomposition.

## Right-to-left

The bar follows the layout direction: in Arabic or Urdu, item 0 is on the right and the indicator follows it.
Known gap in 0.1: `SplitDockBarShape` with an odd item count isn't mirrored yet.
