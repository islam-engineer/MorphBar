# Changelog

## 0.2.2 — 2026-12-04

Faster tab switches on low-end phones. No API changes.

- Tab switches recompose the bar once: the animated tint, icon size, lift, dot and label reveal are read while
  drawing or laying out, not while composing. On a low-end phone this cuts composables run per switch from 587 to
  71 and slow frames from 3.6% to 2.8% (see [Performance](docs/performance.md))
- Sample: `BenchmarkActivity` and a `benchmark` build type to measure every preset on your own phone

## 0.2.1 — 2026-12-03

Polish and performance. No breaking changes.

> Upgrade note: `LensIndicator` is smaller by default (52dp → 44dp). For the old look use `LensIndicator(diameter = 52.dp)`.

- Follow-notch and bump shapes keep a full rounded corner when the first or last tab is selected, instead of a thin sliver next to the curve
- Pill indicator grows to cover the label when labels are shown (Docked Solid, Segmented Glass Tabs and any style with `LabelMode.Always`)
- Faster animation: the bar background and its glows are drawn in a separate layer and no longer repainted on every frame (except shapes that follow the selection); blur filters are reused
- `BarIndicator.drawIndicator(anchor, colors, labelShift)` overload for custom indicators that want to cover labels
- Smaller lens bubble in the Liquid Glass, Water-drop Lens and Holographic Lens styles (`LensIndicator` default 52dp → 44dp), so it no longer touches the bar edges; the highlight moved to the rim, clear of the icon

## 0.2.0 — 2026-12-02

- Text: `labelStyle` and `selectedLabelStyle` (any `TextStyle`: size, weight, font), `labelSpacing`
- Icons: `selectedIconSize` (animated), `BarItem.painter` / `selectedPainter` for drawables and any `Painter`,
  `BarItem.tintIcon = false` for multicolor icons
- Colors: per-item `selectedColor` and `indicatorColor` (indicator color fades between tabs),
  separate `BarColors.selectedLabel` / `unselectedLabel`
- `dotSize` / `selectedDotSize` for `ItemDisplay.Dot`
- Long labels end with "…" instead of being clipped
- Sample app: Playground card with live controls
- `BarItem.icon` is now optional (nullable) so items can use a `painter` instead

## 0.1.0 — 2026-12-02

- `MorphBar` composable with interchangeable shapes, materials and indicators
- Shapes: Pill, Rounded, Split Dock, Center Notch, Follow Notch, Bump, Wave
- Materials: Solid, Outline, Neon, Neumorphic, Brutalist, Double Border, Frosted Glass, Liquid Glass, Holographic
- Indicators: Pill, Dot, Underline, Glow, Raised Circle, Lens, Polygon, Orb, Combined
- 64 presets in 12 families (`BarPresets`)
- `RadialFabMenu`, `MorphIsland`, `MediaPlayerIsland`, `VoiceWaveformIsland`, `AiPromptIsland`
- Right-to-left support
