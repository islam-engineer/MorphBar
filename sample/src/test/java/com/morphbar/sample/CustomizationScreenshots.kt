package com.morphbar.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.morphbar.LabelMode
import com.morphbar.MorphBar
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Images for docs/customization.md. Regenerate with ./gradlew :sample:recordRoborazziDebug */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w900dp-h2000dp-xhdpi")
class CustomizationScreenshots {

    @get:Rule
    val compose = createComposeRule()

    private val tag = "shot"

    private fun capture(path: String) {
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        compose.onNodeWithTag(tag).captureRoboImage("../docs/images/custom/$path")
    }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        MaterialTheme(colorScheme = darkColorScheme()) {
            Box(Modifier.testTag(tag).background(Color(0xFF05070D)).padding(12.dp)) { content() }
        }
    }

    @Test
    fun examples() {
        var example by mutableIntStateOf(0)
        val examples = listOf(
            "default" to PlaygroundState(labelMode = LabelMode.Never, selectedIconSize = 24f),
            "sizes" to PlaygroundState(iconSize = 22f, selectedIconSize = 32f, textSize = 13f),
            "colorful-tabs" to PlaygroundState(presetName = "Midnight Dock", colorfulTabs = true, labelMode = LabelMode.SelectedOnly),
            "selected-color" to PlaygroundState(presetName = "Floating Pill Light", selectedColor = Color(0xFFF472B6)),
            "serif-labels" to PlaygroundState(presetName = "Brutalist Outlines", serifFont = true, textSize = 12f),
        )
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Frame {
                val state = examples[example].second
                key(example) {
                    Box(Modifier.width(400.dp).background(state.preset().previewBackground).padding(top = 28.dp)) {
                        MorphBar(
                            items = state.items(),
                            selectedIndex = if (state.colorfulTabs) 2 else 0,
                            onItemSelected = {},
                            style = state.toStyle(),
                        )
                    }
                }
            }
        }
        examples.forEachIndexed { i, (name, _) ->
            example = i
            capture("$name.png")
        }
    }

    @Test
    fun playground() {
        compose.mainClock.autoAdvance = false
        compose.setContent { Frame { Box(Modifier.width(400.dp)) { PlaygroundCard() } } }
        capture("playground.png")
    }
}
