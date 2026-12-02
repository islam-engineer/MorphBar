# Islands & radial menu

## Island modes

An island is a bigger surface the bar **morphs into**, like a media player while music plays.
`MorphIsland` animates the size change between your bar and the island:

```kotlin
var mode by remember { mutableStateOf<String?>(null) } // null = normal bar

MorphIsland(
    expanded = mode != null,
    modifier = Modifier.navigationBarsPadding(),
    island = {
        when (mode) {
            "media" -> MediaPlayerIsland(/* ... */)
            "voice" -> VoiceWaveformIsland(/* ... */)
            "ai" -> AiPromptIsland(/* ... */)
        }
    },
    bar = {
        MorphBar(items, selected, { selected = it }, style = BarPresets.FloatingPill)
    },
)
```

All islands take `colors = IslandColors(container, content, secondaryContent, accent, accentSecondary)`.

### Media player

```kotlin
MediaPlayerIsland(
    title = track.title,
    subtitle = track.artist,
    isPlaying = player.isPlaying,
    onPlayPause = { player.toggle() },
    onPrevious = { player.previous() },
    onNext = { player.next() },
    onClose = { mode = null },
    artwork = { AsyncImage(track.artUrl, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop) },
)
```

![Media player island](images/islands/media-player.png)

### Voice waveform

Pass live levels (0..1) from your recorder, or leave `amplitudes = null` for an animated idle wave.

```kotlin
VoiceWaveformIsland(
    listening = recorder.isRecording,
    onMicClick = { recorder.toggle() },
    onClose = { mode = null },
    amplitudes = recorder.levels, // List<Float>, optional
)
```

![Voice waveform island](images/islands/voice-waveform.png)

### AI prompt

Suggestion pills show while the field is empty; the mic button turns into send once there is text.

```kotlin
var prompt by remember { mutableStateOf("") }
AiPromptIsland(
    value = prompt,
    onValueChange = { prompt = it },
    suggestions = listOf("Summarize my day", "Plan a trip", "Write a caption"),
    onSuggestionClick = { prompt = it },
    onMicClick = { mode = "voice" },
    onSend = { viewModel.ask(prompt); prompt = "" },
)
```

![AI prompt island](images/islands/ai-prompt.png)

## Radial fan menu

A center button that fans actions out in an arc. Use it as `centerAction` of a shape with a center gap,
with 4 bar items:

```kotlin
var open by remember { mutableStateOf(false) }

MorphBar(
    items = items.take(4),
    selectedIndex = selected,
    onItemSelected = { selected = it },
    style = BarPresets.named("Radial Fan Dark")!!.style,
    centerAction = {
        RadialFabMenu(
            expanded = open,
            onExpandedChange = { open = it },
            actions = listOf(
                BarItem("Call", Icons.Rounded.Call),
                BarItem("Write", Icons.Rounded.Create),
                BarItem("Mail", Icons.Rounded.Email),
                BarItem("Share", Icons.Rounded.Share),
            ),
            onActionClick = { index -> /* handle */ },
            colors = RadialMenuColors(
                fab = Color(0xFF4C8DFF),
                fabContent = Color.White,
                action = Color(0xFF1C2030),
                actionContent = Color.White,
            ),
        )
    },
)
```

![Radial fan open](images/radial-fan-open.png)

Tune it with `radius` (distance of the actions), `arcDegrees` (spread) and `actionSize`.
Leave about 130dp of free space above the bar for the open fan.

## Built-in glyphs

The islands draw their icons with `GlyphIcon(Glyph.Play / Pause / Next / Previous / Close / Mic / Plus / Send / Repeat)`,
so they need no icon library. You can use them too:

```kotlin
GlyphIcon(Glyph.Mic, tint = Color.White, size = 20.dp)
```
