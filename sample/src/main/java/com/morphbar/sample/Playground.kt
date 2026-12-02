package com.morphbar.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morphbar.BarItem
import com.morphbar.BarStyle
import com.morphbar.LabelMode
import com.morphbar.MorphBar
import com.morphbar.presets.BarPresets
import com.morphbar.presets.NamedPreset

/** Live editor for the customization options: sizes, text, colors, per-item colors. */
@Immutable
data class PlaygroundState(
    val presetName: String = "Floating Pill",
    val iconSize: Float = 24f,
    val selectedIconSize: Float = 28f,
    val textSize: Float = 11f,
    val boldSelected: Boolean = true,
    val labelMode: LabelMode = LabelMode.Always,
    val selectedColor: Color? = null,
    val colorfulTabs: Boolean = false,
    val serifFont: Boolean = false,
)

private val playgroundPresets = listOf(
    "Floating Pill", "Floating Pill Light", "Dual-tone Neon", "Liquid Glass",
    "Water-drop Dock", "Brutalist Outlines", "Midnight Dock",
)

private val swatches = listOf(
    null, Color(0xFF4C8DFF), Color(0xFF22D3EE), Color(0xFF34D399),
    Color(0xFFFACC15), Color(0xFFF472B6), Color(0xFFF87171),
)

/** One color per tab for "colorful tabs". */
internal val tabColors = listOf(
    Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFFF472B6), Color(0xFFFBBF24), Color(0xFF34D399),
)

internal fun PlaygroundState.preset(): NamedPreset =
    BarPresets.named(presetName) ?: BarPresets.all.first()

/** Turns the playground settings into a real [BarStyle] — the same code an app would write. */
internal fun PlaygroundState.toStyle(): BarStyle {
    val base = preset().style
    val family = if (serifFont) FontFamily.Serif else FontFamily.Default
    return base.copy(
        iconSize = iconSize.dp,
        selectedIconSize = selectedIconSize.dp,
        labelMode = labelMode,
        labelStyle = TextStyle(fontSize = textSize.sp, fontWeight = FontWeight.Medium, fontFamily = family),
        selectedLabelStyle = TextStyle(
            fontSize = textSize.sp,
            fontWeight = if (boldSelected) FontWeight.Bold else FontWeight.Medium,
            fontFamily = family,
        ),
        // Taller bar when labels are big, so nothing gets clipped.
        height = maxOf(base.height.value, 36f + selectedIconSize + if (labelMode == LabelMode.Never) 0f else textSize * 1.3f).dp,
        colors = if (selectedColor != null) {
            base.colors.copy(selectedContent = selectedColor, indicator = selectedColor.copy(alpha = 0.22f))
        } else base.colors,
    )
}

internal fun PlaygroundState.items(): List<BarItem> =
    if (colorfulTabs) {
        demoItems.mapIndexed { i, item ->
            item.copy(selectedColor = tabColors[i], indicatorColor = tabColors[i].copy(alpha = 0.22f))
        }
    } else demoItems

@Composable
fun PlaygroundCard(initial: PlaygroundState = PlaygroundState()) {
    var state by remember { mutableStateOf(initial) }
    var selected by remember { mutableIntStateOf(0) }
    val preset = state.preset()
    val shape = RoundedCornerShape(22.dp)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0B0E1A))
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(preset.previewBackground)
                .padding(top = 40.dp, bottom = 4.dp),
        ) {
            MorphBar(
                items = state.items(),
                selectedIndex = selected,
                onItemSelected = { selected = it },
                style = state.toStyle(),
            )
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ChipRow(playgroundPresets, state.presetName) { state = state.copy(presetName = it) }

            LabeledSlider("Icon size", state.iconSize, 16f..36f) { state = state.copy(iconSize = it) }
            LabeledSlider("Selected icon size", state.selectedIconSize, 16f..40f) {
                state = state.copy(selectedIconSize = it)
            }
            LabeledSlider("Text size", state.textSize, 8f..18f) { state = state.copy(textSize = it) }

            ChipRow(LabelMode.entries.map { it.name }, state.labelMode.name) {
                state = state.copy(labelMode = LabelMode.valueOf(it))
            }

            Text("Selected color", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                swatches.forEach { c ->
                    val on = c == state.selectedColor
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(c ?: Color.Transparent)
                            .border(if (on) 3.dp else 1.dp, if (on) Color.White else Color.White.copy(alpha = 0.3f), CircleShape)
                            .clickable { state = state.copy(selectedColor = c) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (c == null) Text("A", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            SwitchRow("Colorful tabs (a color per item)", state.colorfulTabs) { state = state.copy(colorfulTabs = it) }
            SwitchRow("Bold selected label", state.boldSelected) { state = state.copy(boldSelected = it) }
            SwitchRow("Serif font", state.serifFont) { state = state.copy(serifFont = it) }
        }
    }
}

@Composable
private fun ChipRow(options: List<String>, current: String, onPick: (String) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val on = option == current
            Text(
                option,
                color = if (on) Color(0xFF111827) else Color.White,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (on) Color.White else Color.White.copy(alpha = 0.1f))
                    .clickable { onPick(option) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    var local by remember(value) { mutableFloatStateOf(value) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$label  ${local.toInt()}",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.width(150.dp),
        )
        Slider(
            value = local,
            onValueChange = {
                local = it
                onChange(it)
            },
            valueRange = range,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
