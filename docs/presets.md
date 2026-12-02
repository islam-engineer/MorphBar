# Preset gallery

64 presets in 12 families. Use any of them by name:

```kotlin
style = BarPresets.named("Liquid Glass")!!.style
```

Or loop over them, e.g. to build a style picker:

```kotlin
BarPresets.all.forEach { preset -> println("${preset.family} / ${preset.name}") }
BarPresets.byFamily["Neon"]   // presets of one family
```

Each picture is rendered from the real code by the screenshot tests in `sample/src/test`.
Single-preset images are in [`images/presets`](images/presets).

## Pill

11 presets: `Floating Pill`, `Floating Pill Light`, `Floating Pill + Inline FAB`, `Raised FAB Dock`, `Orbit FAB Outline`, `Split Dock`, `Split Dock Light`, `Sport Dock`, `Inline Circle Select`, `Midnight Dock`, `Docked Solid`

![Pill presets](images/families/pill.png)

## Notch

5 presets: `Center Notch + FAB`, `Center Notch Dark`, `Holographic Notch`, `Water-drop Dock`, `Water-drop Dark`

![Notch presets](images/families/notch.png)

## Glass

8 presets: `Frosted Glass`, `Liquid Glass`, `Water-drop Lens`, `Holographic Glass`, `Holographic Lens`, `Segmented Glass Tabs`, `Segmented Glass Glow`, `Segmented Glass Underline`

![Glass presets](images/families/glass.png)

## Neon

6 presets: `Dual-tone Neon`, `Neon Violet`, `Neon Rose`, `Neon Cyan`, `Neon Borders`, `Neon Lime`

![Neon presets](images/families/neon.png)

## Outline

6 presets: `Glowing Outlines`, `Thin Outline Mint`, `Brutalist Outlines`, `Brutalist Pink`, `Brutalist Dark`, `Double Frame`

![Outline presets](images/families/outline.png)

## Neumorphic

6 presets: `Neumorphic Extruded`, `Neumorphic Dock`, `Neumorphic Waves`, `Well Morphic`, `Neumorphic Square Dark`, `Neumorphic Orb Label`

![Neumorphic presets](images/families/neumorphic.png)

## Wave

3 presets: `Wave Bump`, `Waterdrops Dock`, `Ocean Wave Dark`

![Wave presets](images/families/wave.png)

## Hexagon

4 presets: `Hexagonal Dock`, `Hexagonal Violet`, `Hexagonal Light`, `Hexagonal Glow`

![Hexagon presets](images/families/hexagon.png)

## Diamond

3 presets: `Diamond Dock Red`, `Diamond Dock Blue`, `Diamond Dock Gray`

![Diamond presets](images/families/diamond.png)

## Radial

3 presets: `Radial Fan Dark`, `Radial Fan Light`, `Radial Fan Notch`

![Radial presets](images/families/radial.png)

## Glow

3 presets: `Targeted Glow`, `Targeted Glow Pink`, `Targeted Segment`

![Glow presets](images/families/glow.png)

## Minimal

6 presets: `Minimal Dots`, `Magnetic Orb`, `Magnetic Dots`, `Minimal Typography`, `Typography Only`, `Labeled Light Dock`

![Minimal presets](images/families/minimal.png)

## Notes

- Presets with a center action (`NamedPreset.centerAction`) expect **4 items** and a `centerAction` composable;
  `CenterActionStyle.RadialMenu` presets are meant for [`RadialFabMenu`](islands-and-radial.md#radial-fan-menu).
- `NamedPreset.previewBackground` is the backdrop the preset was designed on. Neumorphic presets in particular
  only look right on a background of the same tone as the bar.
