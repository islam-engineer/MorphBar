# Performance on a low-end phone

All 64 presets were measured on a low-end phone, in a release-like build (R8, not debuggable).

| | |
|---|---|
| Phone | Oppo A5s (CPH1909), MediaTek Helio P35 (MT6765), 3 GB RAM |
| Android | 8.1 |
| Screen | 720 × 1520, 60 Hz (a frame has 16.7 ms) |

## What was measured

For each preset the bar is shown, given 0.8 s to settle, and then the selected tab changes 8 times, 0.6 s apart.
During those 8 switches:

- **Recomposing frames per switch**: in how many frames any composable inside the bar ran again. Ideal is 1:
  the frame where the selection changes. The rest of the animation should be drawing only.
- **Composables run per switch**: how many composables ran again (MorphBar's own and Compose's below it,
  the number Layout Inspector's recomposition counts add up to).
- **Slow frames**: frames that took longer than 16.7 ms, out of about 182 recorded per preset.
- **p90 and max frame time**: from `FrameMetrics.TOTAL_DURATION`.

## Results

"Before" is 0.2.1. "After" is the current code, where the animated tint, icon size, lift, dot and label reveal
are read only while drawing or laying out, never while composing.

| | 0.2.1 | now |
|---|---|---|
| Recomposing frames per tab switch (average) | 10.5 | **1.0** |
| Composables run per tab switch (average) | 587 | **71** |
| MorphBar's own composables run per tab switch | 43.9 | **4.9** |
| Slow frames (over 16.7 ms), all presets | 419 of 11,697 (3.6%) | **324 of 11,683 (2.8%)** |
| p90 frame time (average of presets) | 14.5 ms | **13.5 ms** |
| Slowest frame in the whole run | 56.2 ms | **40.0 ms** |

Every preset now recomposes in exactly one frame per tab switch; the animation that follows runs in the draw
phase only.

What is left is drawing. The median frame takes about 11 ms on this phone with or without the change,
and most presets sit at about 13–15 ms at p90, under the 16.7 ms budget but close to it. Slow frames per
preset vary from run to run by a few frames either way, so compare the totals rather than single rows.

## Every preset

Before → **after**.

| Preset | Family | Recomposing frames / switch | Composables run / switch | Slow frames | p90 ms | Max ms |
|---|---|---|---|---|---|---|
| Floating Pill | Pill | 9.9 → **1.0** | 549.3 → **70.0** | 11 → **2** | 15.0 → **9.5** | 35.8 → **23.1** |
| Floating Pill Light | Pill | 11.0 → **1.0** | 610.0 → **70.0** | 0 → **7** | 11.2 → **9.0** | 15.8 → **22.1** |
| Floating Pill + Inline FAB | Pill | 11.0 → **1.0** | 613.0 → **73.0** | 2 → **2** | 12.9 → **8.7** | 19.1 → **19.1** |
| Raised FAB Dock | Pill | 11.0 → **1.0** | 613.0 → **73.0** | 0 → **0** | 9.8 → **8.8** | 15.2 → **15.9** |
| Orbit FAB Outline | Pill | 10.0 → **1.0** | 559.0 → **73.0** | 0 → **0** | 9.5 → **8.5** | 14.4 → **16.3** |
| Split Dock | Pill | 10.0 → **1.0** | 558.0 → **72.0** | 0 → **0** | 9.2 → **8.8** | 13.9 → **15.3** |
| Split Dock Light | Pill | 11.0 → **1.0** | 612.0 → **72.0** | 8 → **7** | 14.0 → **13.1** | 20.0 → **22.2** |
| Sport Dock | Pill | 11.0 → **1.0** | 610.0 → **70.0** | 4 → **8** | 13.9 → **13.8** | 19.4 → **26.1** |
| Inline Circle Select | Pill | 11.0 → **1.0** | 610.0 → **70.0** | 7 → **10** | 14.0 → **13.2** | 19.4 → **22.0** |
| Midnight Dock | Pill | 10.0 → **1.0** | 556.0 → **70.0** | 9 → **7** | 13.8 → **13.2** | 20.2 → **20.7** |
| Docked Solid | Pill | 10.0 → **1.0** | 630.0 → **82.0** | 13 → **8** | 15.9 → **13.5** | 25.3 → **23.0** |
| Center Notch + FAB | Notch | 11.0 → **1.0** | 613.0 → **73.0** | 4 → **5** | 14.5 → **13.3** | 17.7 → **21.6** |
| Center Notch Dark | Notch | 10.0 → **1.0** | 559.0 → **73.0** | 13 → **6** | 14.8 → **13.7** | 20.4 → **18.6** |
| Holographic Notch | Notch | 11.0 → **1.0** | 613.0 → **73.0** | 2 → **6** | 14.5 → **13.3** | 19.7 → **19.0** |
| Water-drop Dock | Notch | 11.0 → **1.0** | 610.0 → **70.0** | 13 → **5** | 16.1 → **14.7** | 22.1 → **17.4** |
| Water-drop Dark | Notch | 10.0 → **1.0** | 556.0 → **70.0** | 10 → **14** | 15.4 → **15.1** | 19.4 → **22.3** |
| Frosted Glass | Glass | 10.0 → **1.0** | 556.0 → **70.0** | 2 → **12** | 14.2 → **13.5** | 18.6 → **21.5** |
| Liquid Glass | Glass | 10.0 → **1.0** | 556.0 → **70.0** | 8 → **7** | 15.6 → **14.6** | 19.8 → **19.3** |
| Water-drop Lens | Glass | 10.0 → **1.0** | 556.0 → **70.0** | 9 → **4** | 14.9 → **14.3** | 19.5 → **19.5** |
| Holographic Glass | Glass | 11.0 → **1.0** | 610.0 → **70.0** | 0 → **9** | 14.6 → **14.9** | 16.4 → **20.1** |
| Holographic Lens | Glass | 11.0 → **1.0** | 610.0 → **70.0** | 6 → **4** | 14.8 → **14.2** | 20.3 → **17.1** |
| Segmented Glass Tabs | Glass | 13.0 → **1.0** | 773.0 → **88.0** | 33 → **16** | 19.7 → **16.2** | 43.1 → **25.5** |
| Segmented Glass Glow | Glass | 10.0 → **1.0** | 556.0 → **70.0** | 9 → **0** | 14.9 → **13.6** | 19.2 → **16.2** |
| Segmented Glass Underline | Glass | 10.0 → **1.0** | 556.0 → **70.0** | 13 → **11** | 15.3 → **14.9** | 19.5 → **18.8** |
| Dual-tone Neon | Neon | 10.0 → **1.0** | 556.0 → **70.0** | 1 → **0** | 14.5 → **13.4** | 16.8 → **16.4** |
| Neon Violet | Neon | 10.0 → **1.0** | 556.0 → **70.0** | 11 → **11** | 15.8 → **14.9** | 21.9 → **19.4** |
| Neon Rose | Neon | 10.0 → **1.0** | 556.0 → **70.0** | 2 → **0** | 14.6 → **12.6** | 17.7 → **16.1** |
| Neon Cyan | Neon | 10.0 → **1.0** | 556.0 → **70.0** | 2 → **0** | 14.5 → **11.4** | 17.8 → **13.4** |
| Neon Borders | Neon | 10.0 → **1.0** | 556.0 → **70.0** | 3 → **0** | 14.5 → **11.4** | 18.0 → **14.1** |
| Neon Lime | Neon | 10.0 → **1.0** | 556.0 → **70.0** | 11 → **6** | 14.9 → **13.6** | 19.5 → **18.7** |
| Glowing Outlines | Outline | 10.0 → **1.0** | 556.0 → **70.0** | 11 → **8** | 15.2 → **13.9** | 20.1 → **19.0** |
| Thin Outline Mint | Outline | 10.0 → **1.0** | 556.0 → **70.0** | 1 → **1** | 14.2 → **14.0** | 17.1 → **18.6** |
| Brutalist Outlines | Outline | 11.0 → **1.0** | 610.0 → **70.0** | 10 → **9** | 15.2 → **14.1** | 21.8 → **21.5** |
| Brutalist Pink | Outline | 11.0 → **1.0** | 610.0 → **70.0** | 8 → **3** | 14.2 → **13.9** | 18.5 → **19.0** |
| Brutalist Dark | Outline | 11.0 → **1.0** | 610.0 → **70.0** | 0 → **6** | 14.0 → **13.7** | 16.7 → **19.5** |
| Double Frame | Outline | 11.0 → **1.0** | 610.0 → **70.0** | 1 → **7** | 14.5 → **13.2** | 16.8 → **19.2** |
| Neumorphic Extruded | Neumorphic | 11.0 → **1.0** | 610.0 → **70.0** | 0 → **8** | 12.4 → **14.1** | 15.1 → **20.1** |
| Neumorphic Dock | Neumorphic | 11.0 → **1.0** | 610.0 → **70.0** | 0 → **0** | 12.6 → **13.4** | 16.0 → **15.9** |
| Neumorphic Waves | Neumorphic | 11.0 → **1.0** | 610.0 → **70.0** | 1 → **0** | 14.1 → **14.6** | 17.7 → **16.4** |
| Well Morphic | Neumorphic | 11.0 → **1.0** | 610.0 → **70.0** | 0 → **0** | 14.0 → **13.6** | 16.4 → **16.6** |
| Neumorphic Square Dark | Neumorphic | 10.0 → **1.0** | 556.0 → **70.0** | 14 → **0** | 14.6 → **13.1** | 20.3 → **16.4** |
| Neumorphic Orb Label | Neumorphic | 13.0 → **1.0** | 773.0 → **88.0** | 25 → **20** | 17.6 → **17.0** | 33.9 → **24.4** |
| Wave Bump | Wave | 11.0 → **1.0** | 610.0 → **70.0** | 3 → **1** | 14.9 → **14.8** | 19.7 → **17.1** |
| Waterdrops Dock | Wave | 11.0 → **1.0** | 610.0 → **70.0** | 4 → **15** | 15.2 → **15.6** | 18.4 → **22.6** |
| Ocean Wave Dark | Wave | 10.0 → **1.0** | 556.0 → **70.0** | 3 → **1** | 15.0 → **14.6** | 19.3 → **17.9** |
| Hexagonal Dock | Hexagon | 10.0 → **1.0** | 556.0 → **70.0** | 5 → **14** | 15.2 → **15.5** | 18.4 → **20.2** |
| Hexagonal Violet | Hexagon | 10.0 → **1.0** | 556.0 → **70.0** | 11 → **2** | 15.5 → **14.3** | 20.5 → **17.4** |
| Hexagonal Light | Hexagon | 11.0 → **1.0** | 610.0 → **70.0** | 4 → **3** | 14.9 → **14.5** | 18.7 → **18.6** |
| Hexagonal Glow | Hexagon | 10.0 → **1.0** | 556.0 → **70.0** | 9 → **2** | 15.2 → **14.3** | 19.8 → **18.0** |
| Diamond Dock Red | Diamond | 10.0 → **1.0** | 556.0 → **70.0** | 5 → **4** | 14.7 → **14.7** | 18.4 → **17.2** |
| Diamond Dock Blue | Diamond | 10.0 → **1.0** | 556.0 → **70.0** | 7 → **0** | 15.4 → **14.5** | 52.4 → **16.6** |
| Diamond Dock Gray | Diamond | 10.0 → **1.0** | 556.0 → **70.0** | 1 → **2** | 14.4 → **14.2** | 16.7 → **24.7** |
| Radial Fan Dark | Radial | 10.0 → **1.0** | 559.0 → **73.0** | 3 → **8** | 14.5 → **14.0** | 22.0 → **40.0** |
| Radial Fan Light | Radial | 11.0 → **1.0** | 613.0 → **73.0** | 18 → **4** | 16.2 → **13.7** | 29.0 → **18.5** |
| Radial Fan Notch | Radial | 10.0 → **1.0** | 559.0 → **73.0** | 14 → **0** | 14.3 → **13.6** | 20.6 → **16.3** |
| Targeted Glow | Glow | 10.0 → **1.0** | 556.0 → **70.0** | 2 → **12** | 14.1 → **14.9** | 18.3 → **19.9** |
| Targeted Glow Pink | Glow | 10.0 → **1.0** | 556.0 → **70.0** | 2 → **2** | 14.4 → **13.6** | 16.8 → **16.9** |
| Targeted Segment | Glow | 10.0 → **1.0** | 556.0 → **70.0** | 19 → **1** | 16.8 → **13.7** | 56.2 → **17.4** |
| Minimal Dots | Minimal | 11.0 → **1.0** | 610.0 → **70.0** | 0 → **1** | 14.2 → **13.8** | 16.1 → **17.2** |
| Magnetic Orb | Minimal | 12.0 → **1.0** | 664.0 → **70.0** | 1 → **14** | 14.5 → **14.7** | 17.0 → **20.4** |
| Magnetic Dots | Minimal | 11.0 → **1.0** | 522.0 → **66.0** | 0 → **2** | 13.7 → **12.9** | 16.4 → **17.1** |
| Minimal Typography | Minimal | 11.0 → **1.0** | 692.0 → **82.0** | 5 → **0** | 14.6 → **14.1** | 18.4 → **16.6** |
| Typography Only | Minimal | 10.0 → **1.0** | 380.0 → **56.0** | 10 → **7** | 14.3 → **13.0** | 22.7 → **20.4** |
| Labeled Light Dock | Minimal | 11.0 → **1.0** | 692.0 → **82.0** | 16 → **0** | 15.1 → **14.4** | 19.9 → **16.3** |

## Run it yourself

```
./gradlew :sample:installBenchmark
adb shell am start -n com.morphbar.sample/.BenchmarkActivity
```

The run takes about 6 minutes; keep the phone on its charger. Each preset's row is printed to Logcat
(tag `MorphBarBench`) and the whole table is saved on the phone:

```
adb pull /sdcard/Android/data/com.morphbar.sample/files/bench.csv
```

The code is in [`BenchmarkActivity.kt`](../sample/src/main/java/com/morphbar/sample/BenchmarkActivity.kt).
