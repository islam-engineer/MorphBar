# MorphBar — Animated Bottom Navigation Bar for Jetpack Compose

[![JitPack](https://jitpack.io/v/islam-engineer/MorphBar.svg)](https://jitpack.io/#islam-engineer/MorphBar)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
![minSdk](https://img.shields.io/badge/minSdk-24-green.svg)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-ready-4285F4.svg)

**MorphBar is an Android bottom navigation bar library for Jetpack Compose with 64 animated styles** —
glassmorphism, neon, neumorphism, brutalist, curved notch with FAB, waves, hexagons, a radial FAB menu
and morphing "Dynamic Island" style modes (media player, voice input, AI prompt).
Drop-in replacement for `NavigationBar` / `BottomNavigationView`, written in 100% Kotlin.

<p align="center">
  <img src="docs/images/demo.gif" alt="MorphBar animated bottom navigation bar demo for Jetpack Compose" width="420">
</p>

**Why MorphBar**

- 🎨 **64 ready-made styles**, or mix shape × material × indicator to make your own
- ✨ **Smooth animations**: sliding indicator, moving notch, raised circle, glow — no recomposition per frame
- 🔘 **Center FAB, curved notch and radial fan menu** built in
- 🏝️ **Island modes**: the bar morphs into a media player, voice waveform or AI prompt
- 🔤 **Fully customizable**: text style, icon size, per-tab colors, drawable icons, RTL
- 🪶 Pure Compose, no XML, minSdk 24

![MorphBar presets](docs/images/hero.png)

Every bar is built from three parts you can mix freely:

| Part | What it controls | Built in |
|---|---|---|
| **Shape** | the outline | Pill, Rounded, Split Dock, Center Notch, Follow Notch, Bump, Wave |
| **Material** | how it is painted | Solid, Outline, Neon, Neumorphic, Brutalist, Double Border, Frosted Glass, Liquid Glass, Holographic |
| **Indicator** | how the selected item is marked | Pill, Dot, Underline, Glow, Raised Circle, Lens, Hexagon/Diamond, Orb, Combined |

## Install

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.islam-engineer.MorphBar:morphbar-presets:0.2.2") // everything
    // or pick parts:
    // implementation("com.github.islam-engineer.MorphBar:morphbar-core:0.2.2")    // API + shapes + indicators
    // implementation("com.github.islam-engineer.MorphBar:morphbar-effects:0.2.2") // glow / glass / neon materials
}
```

Requires **minSdk 24** and Jetpack Compose.

## Quick start

```kotlin
val items = listOf(
    BarItem("Home", Icons.Rounded.Home),
    BarItem("Search", Icons.Rounded.Search),
    BarItem("Saved", Icons.Rounded.Favorite),
    BarItem("Profile", Icons.Rounded.Person),
)
var selected by rememberSaveable { mutableIntStateOf(0) }

Scaffold(
    bottomBar = {
        MorphBar(
            items = items,
            selectedIndex = selected,
            onItemSelected = { selected = it },
            style = BarPresets.DualToneNeon,
            modifier = Modifier.navigationBarsPadding(),
        )
    },
) { padding -> /* screen content */ }
```

## Customization

Every option below has a default, so set only what you want to change.

### Start from a preset

```kotlin
style = BarPresets.DualToneNeon                          // a ready-made style
style = BarPresets.named("Water-drop Dock")!!.style      // any of the 64 by name (see the gallery)
style = BarPresets.LiquidGlass.copy(                     // a preset with your changes
    shape = FollowNotchBarShape(),
    iconSize = 26.dp,
    labelMode = LabelMode.Always,
)
BarPresets.all          // List<NamedPreset> (name, family, style, previewBackground, centerAction)
BarPresets.byFamily     // grouped by family: "Pill", "Notch", "Glass", "Neon", ...
```

Or build one from scratch with `BarStyle(...)`.

### `MorphBar` parameters

| Parameter | Type | Description |
|---|---|---|
| `items` | `List<BarItem>` | the tabs (at least one) |
| `selectedIndex` | `Int` | selected tab |
| `onItemSelected` | `(Int) -> Unit` | called when a tab is tapped |
| `modifier` | `Modifier` | e.g. `Modifier.navigationBarsPadding()` |
| `style` | `BarStyle` | look and behavior (below) |
| `centerAction` | `@Composable (() -> Unit)?` | content in the center gap: a FAB, `RadialFabMenu`, anything |

### `BarStyle`: layout, sizes, text, animation

| Option | Default | Description |
|---|---|---|
| `shape` | `PillBarShape()` | outline of the bar ([shapes](#shapes)) |
| `material` | `SolidMaterial` | how the bar is painted ([materials](#materials)) |
| `indicator` | `PillIndicator()` | how the selected tab is marked ([indicators](#indicators)) |
| `colors` | `BarColors.Dark` | all colors ([colors](#barcolors)) |
| `height` | `64.dp` | bar height |
| `horizontalMargin` | `16.dp` | space to the screen sides (`0.dp` = full width) |
| `bottomMargin` | `12.dp` | space to the screen bottom (`0.dp` = docked) |
| `labelMode` | `LabelMode.Never` | `Always`, `SelectedOnly` or `Never` |
| `itemDisplay` | `ItemDisplay.Icon` | `Icon`, `Dot` (dots instead of icons) or `Text` (labels only) |
| `iconSize` | `24.dp` | icon size |
| `selectedIconSize` | `null` (= `iconSize`) | size of the selected icon, animated |
| `labelStyle` | 11sp Medium | any `TextStyle`: size, weight, font family, letter spacing |
| `selectedLabelStyle` | `null` (= `labelStyle`) | text style of the selected label |
| `labelSpacing` | `2.dp` | gap between icon and label |
| `dotSize` / `selectedDotSize` | `6.dp` / `14.dp` | dot sizes for `ItemDisplay.Dot` |
| `animationSpec` | spring (0.72, MediumLow) | any `AnimationSpec<Float>`, e.g. `tween(250)` for no bounce |

```kotlin
style = BarPresets.FloatingPill.copy(
    height = 72.dp,
    iconSize = 22.dp,
    selectedIconSize = 30.dp,
    labelMode = LabelMode.SelectedOnly,
    labelStyle = TextStyle(fontSize = 12.sp, fontFamily = myFont),
    selectedLabelStyle = TextStyle(fontSize = 12.sp, fontFamily = myFont, fontWeight = FontWeight.Bold),
    animationSpec = tween(300),
)
```

<p align="center">
  <img src="docs/images/custom/sizes.png" alt="Bigger icons and labels" width="380">
  <img src="docs/images/custom/serif-labels.png" alt="Custom font labels" width="380">
</p>

### `BarItem`: per-tab options

| Option | Default | Description |
|---|---|---|
| `label` | — | text, also used for accessibility |
| `icon` | `null` | `ImageVector` (e.g. `Icons.Rounded.Home`) |
| `selectedIcon` | `icon` | different icon when selected (outlined → filled) |
| `painter` | `null` | any `Painter`: `{ painterResource(R.drawable.ic_home) }`, Coil images |
| `selectedPainter` | `painter` | painter when selected |
| `tintIcon` | `true` | `false` keeps multicolor icons, logos, avatars as they are |
| `selectedColor` | `null` | this tab's selected icon/label color |
| `indicatorColor` | `null` | this tab's indicator color (fades between tabs) |

```kotlin
BarItem("Home", Icons.Outlined.Home, selectedIcon = Icons.Filled.Home)
BarItem("Saved", Icons.Rounded.Favorite, selectedColor = Pink, indicatorColor = Pink.copy(alpha = 0.2f))
BarItem("Me", painter = { rememberAsyncImagePainter(avatarUrl) }, tintIcon = false)
```

![A different color per tab](docs/images/custom/colorful-tabs.png)

### `BarColors`

| Color | Default | Used for |
|---|---|---|
| `container` | — | bar fill |
| `selectedContent` | — | selected icon (and label) |
| `unselectedContent` | — | other icons (and labels) |
| `indicator` | — | indicator fill |
| `accent` | `indicator` | borders, neon start color, glows |
| `accentSecondary` | `accent` | neon end color, gradients |
| `selectedLabel` | `null` (= `selectedContent`) | selected label only |
| `unselectedLabel` | `null` (= `unselectedContent`) | other labels only |

`BarColors.Dark` and `BarColors.Light` are ready to use. To follow your Material theme:

```kotlin
colors = BarColors(
    container = MaterialTheme.colorScheme.surfaceContainer,
    selectedContent = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedContent = MaterialTheme.colorScheme.onSurfaceVariant,
    indicator = MaterialTheme.colorScheme.secondaryContainer,
    accent = MaterialTheme.colorScheme.primary,
)
```

### Shapes

| Shape | Options (defaults) |
|---|---|
| `PillBarShape` | `cornerRadius` (full), `centerGap` (0), `centerActionOffset` (0) |
| `RoundedBarShape` | `topCorner` (24), `bottomCorner` (24), `centerGap`, `centerActionOffset` |
| `SplitDockBarShape` | `gap` (12) |
| `CenterNotchBarShape` | `fabSize` (56), `notchMargin` (6), `cornerRadius` (24) |
| `FollowNotchBarShape` | `notchRadius` (34), `notchDepth` (34), `cornerRadius` (24) |
| `BumpBarShape` | `bumpRadius` (36), `bumpHeight` (14), `cornerRadius` (24) |
| `WaveBarShape` | `amplitude` (6), `wavelength` (88), `bottomCorner` (24) |

All sizes are in `dp`. `centerGap` leaves room for `centerAction`; a negative `centerActionOffset` raises it.

### Materials

| Material | Options (defaults) | Module |
|---|---|---|
| `SolidMaterial` | — | core |
| `OutlineMaterial` | `width` (1.5dp), `glow` (0dp) | effects |
| `NeonMaterial` | `width` (1.5dp), `glow` (10dp) | effects |
| `NeumorphicMaterial` | `distance` (5dp), `blur` (10dp), `lightShadow`, `darkShadow` | effects |
| `BrutalistMaterial` | `borderWidth` (2.5dp), `shadowOffset` (5dp) | effects |
| `DoubleBorderMaterial` | `outer` (3dp), `gap` (3dp), `inner` (1.2dp) | effects |
| `FrostedGlassMaterial` | `opacity` (0.55), `highlight` | effects |
| `LiquidGlassMaterial` | `opacity` (0.35) | effects |
| `HolographicMaterial` | `spectrum` (list of colors) | effects |

### Indicators

| Indicator | Options (defaults) |
|---|---|
| `PillIndicator` | `width` (60dp), `height` (36dp), `cornerRadius` (full) |
| `DotIndicator` | `diameter` (5dp), `offsetY` (19dp) |
| `UnderlineIndicator` | `width` (22dp), `thickness` (3dp), `edgePadding` (7dp), `atTop` (false) |
| `GlowIndicator` | `radius` (30dp), `beam` (false) |
| `RaisedCircleIndicator` | `diameter` (52dp), `lift` (30dp) |
| `LensIndicator` | `diameter` (44dp), `lift` (0dp) |
| `PolygonIndicator` | `sides` (6), `diameter` (54dp), `lift` (26dp), `rotationDegrees`, `outlined`, `glow` |
| `OrbIndicator` | `diameter` (20dp), `glowRadius` (30dp) |
| `CombinedIndicator` | `indicators` (list, drawn in order) |
| `NoIndicator` | — |

### Center button and radial menu

```kotlin
MorphBar(
    items = items, selectedIndex = selected, onItemSelected = { selected = it },
    style = BarPresets.named("Radial Fan Notch")!!.style,
    centerAction = {
        RadialFabMenu(
            expanded = open,
            onExpandedChange = { open = it },
            actions = listOf(BarItem("Photo", Icons.Rounded.Image), BarItem("Note", Icons.Rounded.Edit)),
            onActionClick = { /* ... */ },
            colors = RadialMenuColors(fab = Blue, fabContent = White, action = Dark, actionContent = White),
            // fabSize = 56.dp, actionSize = 46.dp, radius = 110.dp, arcDegrees = 100f
        )
    },
)
```

### Island modes

`MorphIsland(expanded, island = { ... }, bar = { MorphBar(...) })` morphs the bar into any content.
Built-in islands: `MediaPlayerIsland`, `VoiceWaveformIsland`, `AiPromptIsland`, all with `IslandColors`.
See [Islands & radial menu](docs/islands-and-radial.md).

### Your own shape, material or indicator

Each part is a small interface (`BarShape`, `BarMaterial`, `BarIndicator`). See
[Customization → Write your own](docs/customization.md#write-your-own).

## Performance

Measured on a low-end phone (Oppo A5s, Helio P35, Android 8.1, 720p), all 64 presets, release build:

- A tab switch recomposes the bar in **1 frame**; the animation after it is drawing only (0.2.1: 10.5 frames)
- **71** composables run per tab switch (0.2.1: 587)
- **2.8%** of animation frames go over 16.7 ms (0.2.1: 3.6%); p90 frame time 13.5 ms

Every preset's numbers and how to run the benchmark yourself: [Performance](docs/performance.md).

## Documentation

| Guide | |
|---|---|
| [Getting started](docs/getting-started.md) | install, first bar, center FAB, labels |
| [Preset gallery](docs/presets.md) | all 64 presets with pictures |
| [Customization](docs/customization.md) | mix parts, colors, sizes, write your own shape / material / indicator |
| [Islands & radial menu](docs/islands-and-radial.md) | media player, voice, AI prompt, radial fan |
| [Performance](docs/performance.md) | low-end phone benchmark, all 64 presets |
| [Publishing](docs/publishing.md) | how this library is released to Maven Central |

## Project layout

```
morphbar-core     pure Compose: MorphBar, shapes, indicators, islands, radial menu
morphbar-effects  materials that need platform drawing (blur glows, neumorphic shadows)
morphbar-presets  BarPresets: 64 named styles
sample            gallery app + @Preview file + screenshot tests that render docs/images
```

## Roadmap

- **0.3** badges, haptics, long-press, real backdrop blur (RenderEffect, API 31+), liquid-lens refraction (AGSL, API 33+), animated holographic, rounded polygon corners, more island modes
- **1.0** XML View wrapper, stable API
- **1.x** Compose Multiplatform (Android + iOS + Desktop)

## License

Apache License 2.0 — see [LICENSE](LICENSE).
