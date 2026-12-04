# Getting started

## 1. Add the dependency

Add the JitPack repository to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the library:

```kotlin
dependencies {
    implementation("com.github.islam-engineer.MorphBar:morphbar-presets:0.2.2")
}
```

| Artifact | Use it when |
|---|---|
| `morphbar-presets` | you want the 64 ready-made styles (pulls in the other two) |
| `morphbar-effects` | you build your own styles but want neon / glass / neumorphic materials |
| `morphbar-core` | you only need the composable, shapes and indicators (smallest) |

Minimum SDK is 24. Glows and soft shadows appear on Android 9 (API 28) and newer; on older devices
the bar draws without them.

## 2. Show a bar

```kotlin
val items = listOf(
    BarItem("Home", Icons.Rounded.Home),
    BarItem("Search", Icons.Rounded.Search),
    BarItem("Saved", Icons.Rounded.Favorite),
    BarItem("Alerts", Icons.Rounded.Notifications),
    BarItem("Profile", Icons.Rounded.Person),
)
var selected by rememberSaveable { mutableIntStateOf(0) }

MorphBar(
    items = items,
    selectedIndex = selected,
    onItemSelected = { selected = it },
    style = BarPresets.FloatingPill,
    modifier = Modifier.navigationBarsPadding(),
)
```

![Floating Pill](images/presets/floating-pill.png)

`MorphBar` does not navigate by itself — call your navigation in `onItemSelected`:

```kotlin
onItemSelected = { index ->
    selected = index
    navController.navigate(routes[index]) { launchSingleTop = true }
}
```

## 3. Pick a preset

Use any preset by name ([see them all](presets.md)):

```kotlin
style = BarPresets.named("Hexagonal Dock")!!.style
```

![Hexagonal Dock](images/presets/hexagonal-dock.png)

## 4. Add a center button

Shapes with a center gap (Center Notch, pill with `centerGap`) show whatever you pass as `centerAction`.
Use an **even** number of items so they split evenly around it.

```kotlin
MorphBar(
    items = items.take(4),
    selectedIndex = selected,
    onItemSelected = { selected = it },
    style = BarPresets.named("Center Notch + FAB")!!.style,
    centerAction = {
        FloatingActionButton(onClick = { /* create */ }, shape = CircleShape) {
            Icon(Icons.Rounded.Add, contentDescription = "Create")
        }
    },
)
```

![Center Notch + FAB](images/presets/center-notch-fab.png)

## 5. Labels

```kotlin
style = BarPresets.FloatingPill.copy(labelMode = LabelMode.Always)        // always
style = BarPresets.FloatingPill.copy(labelMode = LabelMode.SelectedOnly)  // only the selected item
```

Or show only text, or only dots, with `itemDisplay = ItemDisplay.Text` / `ItemDisplay.Dot`.

![Labeled](images/presets/minimal-typography.png)

## 6. Edge-to-edge

Floating presets keep a margin from the screen edges. Add `Modifier.navigationBarsPadding()` so the
bar sits above the gesture bar. For a bar glued to the bottom edge use the **Docked Solid** preset
(`horizontalMargin = 0.dp`, `bottomMargin = 0.dp`, square bottom corners).

## Next

- [Customization](customization.md) — build your own look
- [Islands & radial menu](islands-and-radial.md)
