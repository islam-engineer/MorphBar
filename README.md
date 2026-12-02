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
    implementation("com.github.islam-engineer.MorphBar:morphbar-presets:0.1.0") // everything
    // or pick parts:
    // implementation("com.github.islam-engineer.MorphBar:morphbar-core:0.1.0")    // API + shapes + indicators
    // implementation("com.github.islam-engineer.MorphBar:morphbar-effects:0.1.0") // glow / glass / neon materials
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

## Documentation

| Guide | |
|---|---|
| [Getting started](docs/getting-started.md) | install, first bar, center FAB, labels |
| [Preset gallery](docs/presets.md) | all 64 presets with pictures |
| [Customization](docs/customization.md) | mix parts, colors, sizes, write your own shape / material / indicator |
| [Islands & radial menu](docs/islands-and-radial.md) | media player, voice, AI prompt, radial fan |
| [Publishing](docs/publishing.md) | how this library is released to Maven Central |

## Project layout

```
morphbar-core     pure Compose: MorphBar, shapes, indicators, islands, radial menu
morphbar-effects  materials that need platform drawing (blur glows, neumorphic shadows)
morphbar-presets  BarPresets: 64 named styles
sample            gallery app + @Preview file + screenshot tests that render docs/images
```

## Roadmap

- **0.2** real backdrop blur (RenderEffect, API 31+), liquid-lens refraction (AGSL, API 33+), animated holographic, rounded polygon corners
- **0.3** badges, haptics, long-press, more island modes
- **1.0** XML View wrapper, stable API
- **1.x** Compose Multiplatform (Android + iOS + Desktop)

## License

Apache License 2.0 — see [LICENSE](LICENSE).
