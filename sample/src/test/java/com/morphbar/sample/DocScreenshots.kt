package com.morphbar.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.morphbar.AiPromptIsland
import com.morphbar.MediaPlayerIsland
import com.morphbar.MorphBar
import com.morphbar.RadialFabMenu
import com.morphbar.RadialMenuColors
import com.morphbar.VoiceWaveformIsland
import com.morphbar.presets.BarPresets
import com.morphbar.presets.NamedPreset
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the documentation images into docs/images.
 *
 * Regenerate them with:  ./gradlew :sample:recordRoborazziDebug
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w900dp-h2000dp-xhdpi")
class DocScreenshots {

    @get:Rule
    val compose = createComposeRule()

    private val out = "../docs/images"
    private val tag = "shot"

    private fun slug(name: String) = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

    /** Sets [content] once, then lets [shots] change state and capture repeatedly. */
    private fun shoot(content: @Composable () -> Unit, shots: () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Box(Modifier.testTag(tag).background(Color(0xFF05070D)).padding(12.dp)) { content() }
            }
        }
        shots()
    }

    private fun capture(path: String) {
        // Apply the state change, then run frames so the new content and its animations settle.
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        compose.onNodeWithTag(tag).captureRoboImage("$out/$path")
    }

    @Test
    fun everyPreset() {
        var current by mutableStateOf(BarPresets.all.first())
        shoot({
            Box(Modifier.width(400.dp)) { key(current.name) { PresetCard(current) } }
        }) {
            BarPresets.all.forEach { preset ->
                current = preset
                capture("presets/${slug(preset.name)}.png")
            }
        }
    }

    @Test
    fun familySheets() {
        var family by mutableStateOf(BarPresets.byFamily.keys.first())
        shoot({ FamilySheet(family, BarPresets.byFamily.getValue(family)) }) {
            BarPresets.byFamily.keys.forEach {
                family = it
                capture("families/${slug(it)}.png")
            }
        }
    }

    @Test
    fun hero() {
        val picks = listOf(
            "Liquid Glass", "Dual-tone Neon", "Water-drop Dock", "Center Notch + FAB",
            "Hexagonal Dock", "Brutalist Outlines", "Neumorphic Waves", "Targeted Glow",
        ).mapNotNull { BarPresets.named(it) }
        shoot({ FamilySheet(null, picks) }) { capture("hero.png") }
    }

    @Test
    fun islands() {
        var which by mutableStateOf(0)
        shoot({
            Box(Modifier.width(400.dp)) {
                when (which) {
                    0 -> MediaPlayerIsland(
                        title = "Artwork",
                        subtitle = "Midnight Drive · Synthwave",
                        isPlaying = true,
                        onPlayPause = {}, onPrevious = {}, onNext = {}, onClose = {},
                    )
                    1 -> VoiceWaveformIsland(
                        listening = true,
                        onMicClick = {},
                        onClose = {},
                        amplitudes = List(32) { i -> 0.2f + 0.8f * ((i * 37) % 11) / 10f },
                    )
                    else -> AiPromptIsland(
                        value = "",
                        onValueChange = {},
                        suggestions = listOf("Summarize my day", "Plan a trip", "Write a caption"),
                        onSuggestionClick = {}, onMicClick = {}, onSend = {},
                    )
                }
            }
        }) {
            listOf("media-player", "voice-waveform", "ai-prompt").forEachIndexed { i, name ->
                which = i
                capture("islands/$name.png")
            }
        }
    }

    @Test
    fun radialOpen() {
        val preset = BarPresets.named("Radial Fan Dark")!!
        shoot({
            Box(Modifier.width(400.dp).padding(top = 130.dp)) {
                MorphBar(
                    items = itemsFor(preset),
                    selectedIndex = 0,
                    onItemSelected = {},
                    style = preset.style,
                    centerAction = {
                        RadialFabMenu(
                            expanded = true,
                            onExpandedChange = {},
                            actions = demoItems.take(4),
                            onActionClick = {},
                            colors = RadialMenuColors(
                                fab = preset.style.colors.accent,
                                fabContent = Color.White,
                                action = preset.style.colors.container,
                                actionContent = Color.White,
                            ),
                        )
                    },
                )
            }
        }) { capture("radial-fan-open.png") }
    }
}

/** Two-column grid of preset cards, with an optional family title. */
@Composable
private fun FamilySheet(title: String?, presets: List<NamedPreset>) {
    Column(Modifier.width(820.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (title != null) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge)
        }
        presets.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { p -> Box(Modifier.width(404.dp)) { key(p.name) { PresetCard(p) } } }
            }
        }
    }
}
