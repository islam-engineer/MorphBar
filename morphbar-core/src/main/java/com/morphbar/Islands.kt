package com.morphbar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Immutable
data class IslandColors(
    val container: Color,
    val content: Color,
    val secondaryContent: Color,
    val accent: Color,
    val accentSecondary: Color = accent,
) {
    companion object {
        val Dark = IslandColors(
            container = Color(0xFF15182A),
            content = Color.White,
            secondaryContent = Color.White.copy(alpha = 0.55f),
            accent = Color(0xFF8B5CF6),
            accentSecondary = Color(0xFF3B82F6),
        )
    }
}

/**
 * Morphs between the normal [bar] and an [island] (media player, voice input, AI prompt...).
 * The size change animates, so a pill bar smoothly grows into the island and back.
 */
@Composable
fun MorphIsland(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    island: @Composable () -> Unit,
    bar: @Composable () -> Unit,
) {
    AnimatedContent(
        targetState = expanded,
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter,
        transitionSpec = {
            (fadeIn(tween(220, delayMillis = 90)) + scaleIn(tween(320), initialScale = 0.9f))
                .togetherWith(fadeOut(tween(90)))
                .using(SizeTransform(clip = false))
        },
        label = "MorphIsland",
    ) { showIsland -> if (showIsland) island() else bar() }
}

/** Shared island container: a floating rounded surface. */
@Composable
private fun IslandSurface(
    colors: IslandColors,
    modifier: Modifier = Modifier,
    corner: Dp = 30.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(corner))
            .background(colors.container),
        content = content,
    )
}

@Composable
private fun RoundGlyphButton(
    glyph: Glyph,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    background: Brush? = null,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .then(if (background != null) Modifier.background(background) else Modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { GlyphIcon(glyph, tint, size = size * 0.5f) }
}

/** Now-playing island: artwork, title, transport controls and a close button. */
@Composable
fun MediaPlayerIsland(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    colors: IslandColors = IslandColors.Dark,
    artwork: @Composable BoxScope.() -> Unit = {
        Box(
            Modifier
                .matchParentSize()
                .background(Brush.linearGradient(listOf(colors.accent, colors.accentSecondary))),
        )
    },
) {
    IslandSurface(colors, modifier, corner = 28.dp) {
        Row(
            Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(14.dp)),
                content = artwork,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                BasicText(
                    title,
                    style = TextStyle(colors.content, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                )
                BasicText(
                    subtitle,
                    style = TextStyle(colors.secondaryContent, fontSize = 12.sp),
                    maxLines = 1,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundGlyphButton(Glyph.Previous, "Previous", colors.content, onPrevious)
                    RoundGlyphButton(
                        if (isPlaying) Glyph.Pause else Glyph.Play,
                        if (isPlaying) "Pause" else "Play",
                        colors.content,
                        onPlayPause,
                        size = 40.dp,
                    )
                    RoundGlyphButton(Glyph.Next, "Next", colors.content, onNext)
                    Spacer(Modifier.weight(1f))
                    GlyphIcon(Glyph.Repeat, colors.secondaryContent, size = 18.dp)
                }
            }
            RoundGlyphButton(
                Glyph.Close,
                "Close player",
                colors.secondaryContent,
                onClose,
                modifier = Modifier.align(Alignment.Top),
                size = 30.dp,
            )
        }
    }
}

/**
 * Voice input island with a mic button and a live waveform.
 * Pass [amplitudes] (0..1) from your recorder; null shows an animated idle wave.
 */
@Composable
fun VoiceWaveformIsland(
    listening: Boolean,
    onMicClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    colors: IslandColors = IslandColors.Dark,
    amplitudes: List<Float>? = null,
    barCount: Int = 32,
) {
    val transition = rememberInfiniteTransition(label = "VoiceWave")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "VoicePhase",
    )
    IslandSurface(colors, modifier) {
        Row(
            Modifier
                .padding(8.dp)
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundGlyphButton(
                Glyph.Mic,
                if (listening) "Stop listening" else "Start listening",
                Color.White,
                onMicClick,
                size = 46.dp,
                background = Brush.linearGradient(listOf(colors.accent, colors.accentSecondary)),
            )
            Canvas(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .padding(horizontal = 12.dp),
            ) {
                val step = size.width / barCount
                val w = step * 0.45f
                for (i in 0 until barCount) {
                    val level = amplitudes?.getOrNull(i * (amplitudes.size) / barCount)
                        ?: if (listening) {
                            0.25f + 0.75f * abs(sin(phase.value + i * 0.55f)) * (0.4f + 0.6f * abs(sin(i * 1.7f)))
                        } else 0.12f
                    val h = (size.height * level.coerceIn(0.06f, 1f))
                    drawRoundRect(
                        color = colors.content.copy(alpha = 0.85f),
                        topLeft = Offset(i * step + (step - w) / 2f, (size.height - h) / 2f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(w / 2f),
                    )
                }
            }
            RoundGlyphButton(Glyph.Close, "Close voice input", colors.secondaryContent, onClose)
        }
    }
}

/** AI prompt island: suggestion pills above a text field with a mic / send button. */
@Composable
fun AiPromptIsland(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    onMicClick: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    colors: IslandColors = IslandColors.Dark,
    placeholder: String = "Ask anything…",
) {
    IslandSurface(colors, modifier, corner = 26.dp) {
        Column(Modifier.padding(10.dp)) {
            if (suggestions.isNotEmpty() && value.isEmpty()) {
                Row(
                    Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestions.forEach { s ->
                        BasicText(
                            s,
                            style = TextStyle(colors.content, fontSize = 12.sp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.content.copy(alpha = 0.1f))
                                .clickable(role = Role.Button) { onSuggestionClick(s) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    "AI",
                    style = TextStyle(colors.content, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(colors.accent, colors.accentSecondary)))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        BasicText(placeholder, style = TextStyle(colors.secondaryContent, fontSize = 14.sp))
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(colors.content, fontSize = 14.sp),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (value.isEmpty()) {
                    RoundGlyphButton(Glyph.Mic, "Voice input", colors.content, onMicClick)
                } else {
                    RoundGlyphButton(
                        Glyph.Send,
                        "Send",
                        Color.White,
                        onSend,
                        background = Brush.linearGradient(listOf(colors.accent, colors.accentSecondary)),
                    )
                }
            }
        }
    }
}
