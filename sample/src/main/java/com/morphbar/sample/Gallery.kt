package com.morphbar.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.morphbar.AiPromptIsland
import com.morphbar.BarItem
import com.morphbar.MediaPlayerIsland
import com.morphbar.MorphBar
import com.morphbar.MorphIsland
import com.morphbar.RadialFabMenu
import com.morphbar.RadialMenuColors
import com.morphbar.VoiceWaveformIsland
import com.morphbar.presets.BarPresets
import com.morphbar.presets.CenterActionStyle
import com.morphbar.presets.NamedPreset

internal val demoItems = listOf(
    BarItem("Home", Icons.Rounded.Home),
    BarItem("Search", Icons.Rounded.Search),
    BarItem("Saved", Icons.Rounded.Favorite),
    BarItem("Alerts", Icons.Rounded.Notifications),
    BarItem("Profile", Icons.Rounded.Person),
)

private val radialActions = listOf(
    BarItem("Call", Icons.Rounded.Call),
    BarItem("Write", Icons.Rounded.Create),
    BarItem("Mail", Icons.Rounded.Email),
    BarItem("Share", Icons.Rounded.Share),
)

/** Presets with a center action get four items, two on each side of it. */
internal fun itemsFor(preset: NamedPreset): List<BarItem> =
    if (preset.centerAction != CenterActionStyle.None) demoItems.filterIndexed { i, _ -> i != 2 } else demoItems

internal fun centerActionFor(preset: NamedPreset): (@Composable () -> Unit)? = when (preset.centerAction) {
    CenterActionStyle.None -> null
    CenterActionStyle.Fab -> {
        { DemoFab(preset.style.colors.accent) }
    }
    CenterActionStyle.RadialMenu -> {
        {
            var expanded by remember { mutableStateOf(false) }
            val accent = preset.style.colors.accent
            RadialFabMenu(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                actions = radialActions,
                onActionClick = { },
                colors = RadialMenuColors(
                    fab = accent,
                    fabContent = contentOn(accent),
                    action = preset.style.colors.container.copy(alpha = 1f),
                    actionContent = preset.style.colors.selectedContent,
                ),
            )
        }
    }
}

private fun contentOn(color: Color) = if (color.luminance() > 0.5f) Color(0xFF111827) else Color.White

@Composable
fun GalleryScreen() {
    var activeName by rememberSaveable { mutableStateOf(BarPresets.all.first().name) }
    var activeIndex by rememberSaveable { mutableIntStateOf(0) }
    val active = BarPresets.named(activeName) ?: BarPresets.all.first()
    val activeItems = itemsFor(active)

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF111628), Color(0xFF05070D)))),
    ) {
        LazyColumn(
            modifier = Modifier.statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 160.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(Modifier.padding(bottom = 6.dp)) {
                    Text("MorphBar", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(
                        "${BarPresets.all.size} presets · tap a card title to use it as the real bottom bar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.6f),
                    )
                }
            }
            item { FamilyHeader("Playground") }
            item { PlaygroundCard() }
            item { FamilyHeader("Island modes") }
            item { IslandShowcase() }
            BarPresets.byFamily.forEach { (family, presets) ->
                item(key = "header-$family") { FamilyHeader(family) }
                items(presets, key = { it.name }) { preset ->
                    PresetCard(
                        preset = preset,
                        isActive = preset.name == activeName,
                        onUse = {
                            activeName = preset.name
                            activeIndex = 0
                        },
                    )
                }
            }
        }

        MorphBar(
            items = activeItems,
            selectedIndex = activeIndex.coerceAtMost(activeItems.lastIndex),
            onItemSelected = { activeIndex = it },
            style = active.style,
            centerAction = centerActionFor(active),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun FamilyHeader(title: String) {
    Text(
        title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = Color.White.copy(alpha = 0.5f),
        modifier = Modifier.padding(top = 10.dp),
    )
}

@Composable
fun PresetCard(preset: NamedPreset, isActive: Boolean = false, onUse: () -> Unit = {}) {
    var selected by remember { mutableIntStateOf(0) }
    val shape = RoundedCornerShape(22.dp)
    val radial = preset.centerAction == CenterActionStyle.RadialMenu

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(preset.previewBackground)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) Color(0xFF4C8DFF) else Color.White.copy(alpha = 0.08f),
                shape = shape,
            ),
    ) {
        val label = contentOn(preset.previewBackground)
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onUse)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(preset.name, color = label, fontWeight = FontWeight.SemiBold)
            Text(
                if (isActive) "In use" else "Use",
                color = label.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelMedium,
            )
        }
        // Top padding leaves room for raised circles, bumps, FABs and the radial fan.
        MorphBar(
            items = itemsFor(preset),
            selectedIndex = selected,
            onItemSelected = { selected = it },
            style = preset.style,
            centerAction = centerActionFor(preset),
            modifier = Modifier.padding(top = if (radial) 130.dp else 34.dp, bottom = 8.dp),
        )
    }
}

private enum class IslandDemo { Nav, Media, Voice, Ai }

@Composable
fun IslandShowcase() {
    var mode by remember { mutableStateOf(IslandDemo.Media) }
    var selected by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    var listening by remember { mutableStateOf(true) }
    var prompt by remember { mutableStateOf("") }
    val shape = RoundedCornerShape(22.dp)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0B0E1A))
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(top = 12.dp, bottom = 8.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IslandDemo.entries.forEach { m ->
                val on = m == mode
                Text(
                    m.name,
                    color = if (on) Color(0xFF111827) else Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (on) Color.White else Color.White.copy(alpha = 0.1f))
                        .clickable { mode = m }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }
        MorphIsland(
            expanded = mode != IslandDemo.Nav,
            modifier = Modifier.padding(top = 12.dp),
            island = {
                when (mode) {
                    IslandDemo.Media -> MediaPlayerIsland(
                        title = "Artwork",
                        subtitle = "Midnight Drive · Synthwave",
                        isPlaying = playing,
                        onPlayPause = { playing = !playing },
                        onPrevious = { },
                        onNext = { },
                        onClose = { mode = IslandDemo.Nav },
                    )
                    IslandDemo.Voice -> VoiceWaveformIsland(
                        listening = listening,
                        onMicClick = { listening = !listening },
                        onClose = { mode = IslandDemo.Nav },
                    )
                    IslandDemo.Ai -> AiPromptIsland(
                        value = prompt,
                        onValueChange = { prompt = it },
                        suggestions = listOf("Summarize my day", "Plan a trip", "Write a caption"),
                        onSuggestionClick = { prompt = it },
                        onMicClick = { mode = IslandDemo.Voice },
                        onSend = { prompt = "" },
                    )
                    IslandDemo.Nav -> Unit
                }
            },
            bar = {
                MorphBar(
                    items = demoItems,
                    selectedIndex = selected,
                    onItemSelected = { selected = it },
                    style = BarPresets.FloatingPill,
                    modifier = Modifier.padding(top = 12.dp),
                )
            },
        )
    }
}

@Composable
private fun DemoFab(color: Color) {
    Box(
        Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(color)
            .clickable { },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Add, contentDescription = "Create", tint = contentOn(color))
    }
}
