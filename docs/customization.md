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
    selectedIconSize = 28.dp,                     // null = same as iconSize
    labelStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
    selectedLabelStyle = null,                    // null = same as labelStyle
    labelSpacing = 2.dp,
    dotSize = 6.dp, selectedDotSize = 14.dp,      // for ItemDisplay.Dot
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
)
```

> Try every option live: the sample app's **Playground** card (and the "Playground" `@Preview` in
> `sample/.../Previews.kt`) has sliders for icon and text size, label modes, colors and fonts.
>
> ![Playground](images/custom/playground.png)

## Text, icons and colors

### Icon size

```kotlin
style = BarPresets.FloatingPill.copy(
    iconSize = 22.dp,          // unselected icons
    selectedIconSize = 32.dp,  // selected icon grows (animated)
)
```

### Label text: size, weight, font

`labelStyle` is a normal Compose `TextStyle`, so anything works: size, weight, font family, letter spacing.
The color always comes from `BarColors` (below).

```kotlin
style = BarPresets.FloatingPill.copy(
    labelMode = LabelMode.Always,
    labelStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = myFont),
    selectedLabelStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = myFont),
    labelSpacing = 4.dp,
)
```

![Bigger icons and labels](images/custom/sizes.png)

![Serif labels](images/custom/serif-labels.png)

Keep labels on one line: long labels are cut with "…". If you use large text, raise `height` too.

### Colors

```kotlin
style = BarPresets.named("Floating Pill Light")!!.style.let {
    it.copy(colors = it.colors.copy(
        selectedContent = Color(0xFFF472B6),          // selected icon (and label)
        indicator = Color(0xFFF472B6).copy(alpha = 0.22f),
    ))
}
```

![Selected color](images/custom/selected-color.png)

Labels use the icon colors by default. To color them differently, set `selectedLabel` / `unselectedLabel`
in `BarColors`.

### A different color per tab

Give each `BarItem` its own `selectedColor` and `indicatorColor`. The indicator fades between colors as it slides.

```kotlin
val items = listOf(
    BarItem("Home", Icons.Rounded.Home, selectedColor = Blue, indicatorColor = Blue.copy(alpha = 0.22f)),
    BarItem("Search", Icons.Rounded.Search, selectedColor = Violet, indicatorColor = Violet.copy(alpha = 0.22f)),
    BarItem("Saved", Icons.Rounded.Favorite, selectedColor = Pink, indicatorColor = Pink.copy(alpha = 0.22f)),
    // ...
)
```

![Colorful tabs](images/custom/colorful-tabs.png)

### Your own icons (drawables, resources)

Use `painter` instead of `icon` for drawable resources or any `Painter`. Set `tintIcon = false` for multicolor
icons, logos or avatars so they keep their own colors.

```kotlin
BarItem(
    label = "Home",
    painter = { painterResource(R.drawable.ic_home_outline) },
    selectedPainter = { painterResource(R.drawable.ic_home_filled) },
)

BarItem(
    label = "Me",
    painter = { rememberAsyncImagePainter(user.avatarUrl) }, // e.g. with Coil
    tintIcon = false,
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
