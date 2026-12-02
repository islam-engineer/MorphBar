package com.morphbar.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.morphbar.AiPromptIsland
import com.morphbar.MediaPlayerIsland
import com.morphbar.VoiceWaveformIsland
import com.morphbar.presets.BarPresets
import com.morphbar.presets.CenterActionStyle
import com.morphbar.presets.NamedPreset

/*
 * Open this file and switch the editor to "Split" or "Design" (top-right of the editor).
 * - "Every preset" renders one preview per preset (64 of them).
 * - Click the "Start Interactive Mode" icon on a preview to tap the items and see the animations.
 */

private class PresetProvider : PreviewParameterProvider<NamedPreset> {
    override val values = BarPresets.all.asSequence()
    override fun getDisplayName(index: Int): String = BarPresets.all[index].name
}

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(
            Modifier
                .background(Color(0xFF05070D))
                .padding(12.dp),
        ) { content() }
    }
}

@Preview(name = "Every preset", widthDp = 400, heightDp = 230)
@Composable
private fun PresetPreview(@PreviewParameter(PresetProvider::class) preset: NamedPreset) {
    PreviewFrame { PresetCard(preset) }
}

@Preview(name = "Radial fan (tap + in interactive mode)", widthDp = 400, heightDp = 260)
@Composable
private fun RadialPreview() {
    val preset = BarPresets.all.first { it.centerAction == CenterActionStyle.RadialMenu }
    PreviewFrame { PresetCard(preset) }
}

@Preview(name = "Island · Media player", widthDp = 400)
@Composable
private fun MediaIslandPreview() {
    PreviewFrame {
        MediaPlayerIsland(
            title = "Artwork",
            subtitle = "Midnight Drive · Synthwave",
            isPlaying = true,
            onPlayPause = {},
            onPrevious = {},
            onNext = {},
            onClose = {},
        )
    }
}

@Preview(name = "Island · Voice waveform", widthDp = 400)
@Composable
private fun VoiceIslandPreview() {
    PreviewFrame {
        VoiceWaveformIsland(
            listening = true,
            onMicClick = {},
            onClose = {},
            amplitudes = List(32) { i -> 0.2f + 0.8f * ((i * 37) % 11) / 10f },
        )
    }
}

@Preview(name = "Island · AI prompt", widthDp = 400)
@Composable
private fun AiIslandPreview() {
    PreviewFrame {
        AiPromptIsland(
            value = "",
            onValueChange = {},
            suggestions = listOf("Summarize my day", "Plan a trip", "Write a caption"),
            onSuggestionClick = {},
            onMicClick = {},
            onSend = {},
        )
    }
}

@Preview(name = "Island showcase (interactive)", widthDp = 400, heightDp = 260)
@Composable
private fun IslandShowcasePreview() {
    PreviewFrame { IslandShowcase() }
}

@Preview(name = "Full gallery", widthDp = 400, heightDp = 900)
@Composable
private fun GalleryPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) { GalleryScreen() }
}

@Preview(name = "Playground (interactive)", widthDp = 400, heightDp = 640)
@Composable
private fun PlaygroundPreview() {
    PreviewFrame { PlaygroundCard() }
}
