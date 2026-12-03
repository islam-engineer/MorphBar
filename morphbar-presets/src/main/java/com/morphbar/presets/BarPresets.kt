package com.morphbar.presets

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morphbar.BarColors
import com.morphbar.BarIndicator
import com.morphbar.BarShape
import com.morphbar.BarStyle
import com.morphbar.BumpBarShape
import com.morphbar.CenterNotchBarShape
import com.morphbar.CombinedIndicator
import com.morphbar.DotIndicator
import com.morphbar.FollowNotchBarShape
import com.morphbar.GlowIndicator
import com.morphbar.ItemDisplay
import com.morphbar.LabelMode
import com.morphbar.LensIndicator
import com.morphbar.NoIndicator
import com.morphbar.OrbIndicator
import com.morphbar.PillBarShape
import com.morphbar.PillIndicator
import com.morphbar.PolygonIndicator
import com.morphbar.RaisedCircleIndicator
import com.morphbar.RoundedBarShape
import com.morphbar.SplitDockBarShape
import com.morphbar.UnderlineIndicator
import com.morphbar.WaveBarShape
import com.morphbar.effects.BrutalistMaterial
import com.morphbar.effects.DoubleBorderMaterial
import com.morphbar.effects.FrostedGlassMaterial
import com.morphbar.effects.HolographicMaterial
import com.morphbar.effects.LiquidGlassMaterial
import com.morphbar.effects.NeonMaterial
import com.morphbar.effects.NeumorphicMaterial
import com.morphbar.effects.OutlineMaterial

/** What a gallery should put in the shape's center gap. */
enum class CenterActionStyle { None, Fab, RadialMenu }

/** A ready-made style with a display name, a family, and the backdrop it looks best on. */
@Immutable
data class NamedPreset(
    val name: String,
    val family: String,
    val style: BarStyle,
    val previewBackground: Color = Color(0xFF0E1220),
    val centerAction: CenterActionStyle =
        if (style.shape.centerGap > 0.dp) CenterActionStyle.Fab else CenterActionStyle.None,
)

/** Curated combinations of shape × material × indicator. */
object BarPresets {
    private val ink = Color(0xFF111827)
    private val softGray = Color(0xFFE6E9EF)
    private val lightBackdrop = Color(0xFFDDE3EC)
    private val glassBackdrop = Color(0xFF2B3350)

    private val dark = BarColors.Dark
    private val light = BarColors.Light

    /** Pill with room for a 56dp action: inline ([raised] false) or half above the bar. */
    private fun pillWithAction(raised: Boolean = false): BarShape =
        PillBarShape(centerGap = 76.dp, centerActionOffset = if (raised) (-26).dp else 4.dp)

    private fun neon(from: Color, to: Color, indicator: BarIndicator = GlowIndicator(), shape: BarShape = PillBarShape()) =
        BarStyle(
            shape = shape,
            material = NeonMaterial(),
            indicator = indicator,
            colors = dark.copy(
                container = Color(0xFF0B0D17),
                selectedContent = to,
                indicator = to,
                accent = from,
                accentSecondary = to,
            ),
        )

    private fun polygon(
        sides: Int,
        container: Color,
        accent: Color,
        outlined: Boolean,
        glow: Boolean = false,
        selected: Color = Color.White,
        unselected: Color = Color.White.copy(alpha = 0.55f),
        size: Dp = 52.dp,
    ) = BarStyle(
        shape = PillBarShape(),
        indicator = PolygonIndicator(sides = sides, diameter = size, outlined = outlined, glow = glow),
        colors = BarColors(
            container = container,
            selectedContent = selected,
            unselectedContent = unselected,
            indicator = accent,
            accent = accent,
        ),
    )

    private fun glowDock(color: Color) = BarStyle(
        shape = PillBarShape(),
        indicator = GlowIndicator(beam = true),
        colors = dark.copy(container = Color(0xFF151A26), selectedContent = color, indicator = color),
    )

    private val pills = listOf(
        NamedPreset("Floating Pill", "Pill", BarStyle(colors = dark.copy(container = Color(0xFF242938)))),
        NamedPreset(
            "Floating Pill Light", "Pill",
            BarStyle(colors = light),
            lightBackdrop,
        ),
        NamedPreset(
            "Floating Pill + Inline FAB", "Pill",
            BarStyle(shape = pillWithAction(), indicator = DotIndicator(), colors = light.copy(indicator = Color(0xFF2563EB))),
            lightBackdrop,
        ),
        NamedPreset(
            "Raised FAB Dock", "Pill",
            BarStyle(
                shape = pillWithAction(raised = true),
                colors = light.copy(container = Color(0xFFB8BEC8), indicator = Color.White.copy(alpha = 0.5f), accent = Color.White),
            ),
            Color(0xFF3A4152),
        ),
        NamedPreset(
            "Orbit FAB Outline", "Pill",
            BarStyle(
                shape = PillBarShape(centerGap = 76.dp, centerActionOffset = (-30).dp),
                material = OutlineMaterial(glow = 6.dp),
                indicator = DotIndicator(),
                colors = dark.copy(container = Color(0xFF12101C), indicator = Color(0xFFA78BFA), accent = Color(0xFF8B5CF6)),
            ),
        ),
        NamedPreset(
            "Split Dock", "Pill",
            BarStyle(shape = SplitDockBarShape(), colors = dark.copy(container = Color(0xFF242938))),
            centerAction = CenterActionStyle.None,
        ),
        NamedPreset(
            "Split Dock Light", "Pill",
            BarStyle(shape = SplitDockBarShape(), colors = light),
            lightBackdrop,
            centerAction = CenterActionStyle.None,
        ),
        NamedPreset(
            "Sport Dock", "Pill",
            BarStyle(
                indicator = PillIndicator(width = 46.dp, height = 46.dp),
                colors = light.copy(container = Color(0xFFE5E7EB), indicator = Color.White),
            ),
            Color(0xFF9CA3AF),
        ),
        NamedPreset(
            "Inline Circle Select", "Pill",
            BarStyle(
                indicator = PillIndicator(width = 48.dp, height = 48.dp),
                colors = light.copy(selectedContent = Color.White, indicator = Color(0xFF2563EB)),
            ),
            lightBackdrop,
        ),
        NamedPreset(
            "Midnight Dock", "Pill",
            BarStyle(
                indicator = PillIndicator(width = 48.dp, height = 48.dp),
                colors = dark.copy(container = Color.Black, indicator = Color(0xFF2A2D36)),
            ),
            Color(0xFF1A1D26),
        ),
        NamedPreset(
            "Docked Solid", "Pill",
            BarStyle(
                shape = RoundedBarShape(topCorner = 24.dp, bottomCorner = 0.dp),
                labelMode = LabelMode.Always,
                horizontalMargin = 0.dp,
                bottomMargin = 0.dp,
                height = 72.dp,
                colors = dark.copy(indicator = Color(0xFF4C8DFF).copy(alpha = 0.25f)),
            ),
        ),
    )

    private val notches = listOf(
        NamedPreset(
            "Center Notch + FAB", "Notch",
            BarStyle(
                shape = CenterNotchBarShape(),
                indicator = DotIndicator(),
                colors = light.copy(indicator = Color(0xFF2563EB), accent = ink),
            ),
            lightBackdrop,
        ),
        NamedPreset(
            "Center Notch Dark", "Notch",
            BarStyle(
                shape = CenterNotchBarShape(),
                indicator = DotIndicator(),
                colors = dark.copy(indicator = Color(0xFF4C8DFF)),
            ),
        ),
        NamedPreset(
            "Holographic Notch", "Notch",
            BarStyle(
                shape = CenterNotchBarShape(),
                material = HolographicMaterial(),
                colors = light.copy(indicator = Color.White.copy(alpha = 0.7f), accent = Color(0xFF8B5CF6)),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Water-drop Dock", "Notch",
            BarStyle(
                shape = FollowNotchBarShape(),
                indicator = RaisedCircleIndicator(),
                colors = light.copy(selectedContent = Color.White, indicator = Color(0xFF3B82F6)),
            ),
            lightBackdrop,
        ),
        NamedPreset(
            "Water-drop Dark", "Notch",
            BarStyle(
                shape = FollowNotchBarShape(),
                indicator = RaisedCircleIndicator(),
                colors = dark.copy(container = Color(0xFF1E2233), indicator = Color(0xFFF472B6)),
            ),
        ),
    )

    private val glass = listOf(
        NamedPreset(
            "Frosted Glass", "Glass",
            BarStyle(
                material = FrostedGlassMaterial(),
                colors = dark.copy(container = Color(0xFF8A94B8), indicator = Color.White.copy(alpha = 0.22f)),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Liquid Glass", "Glass",
            BarStyle(
                material = LiquidGlassMaterial(),
                indicator = LensIndicator(),
                colors = dark.copy(container = Color(0xFF9AA5C4), indicator = Color.White),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Water-drop Lens", "Glass",
            BarStyle(
                material = FrostedGlassMaterial(opacity = 0.45f),
                indicator = LensIndicator(diameter = 48.dp, lift = 8.dp),
                colors = dark.copy(container = Color(0xFF6B7591), indicator = Color.White),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Holographic Glass", "Glass",
            BarStyle(
                material = HolographicMaterial(),
                colors = light.copy(indicator = Color.White.copy(alpha = 0.7f)),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Holographic Lens", "Glass",
            BarStyle(
                material = HolographicMaterial(),
                indicator = LensIndicator(diameter = 44.dp, lift = 12.dp),
                colors = light.copy(indicator = Color.White),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Segmented Glass Tabs", "Glass",
            BarStyle(
                shape = RoundedBarShape(topCorner = 16.dp, bottomCorner = 16.dp),
                material = FrostedGlassMaterial(opacity = 0.4f),
                indicator = PillIndicator(width = 58.dp, height = 48.dp, cornerRadius = 12.dp),
                labelMode = LabelMode.SelectedOnly,
                colors = dark.copy(container = Color(0xFF64748B), indicator = Color.White.copy(alpha = 0.16f)),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Segmented Glass Glow", "Glass",
            BarStyle(
                shape = RoundedBarShape(topCorner = 16.dp, bottomCorner = 16.dp),
                material = FrostedGlassMaterial(opacity = 0.4f),
                indicator = GlowIndicator(beam = true),
                colors = dark.copy(container = Color(0xFF475569), selectedContent = Color(0xFF5EEAD4), indicator = Color(0xFF2DD4BF)),
            ),
            glassBackdrop,
        ),
        NamedPreset(
            "Segmented Glass Underline", "Glass",
            BarStyle(
                shape = RoundedBarShape(topCorner = 16.dp, bottomCorner = 16.dp),
                material = FrostedGlassMaterial(opacity = 0.4f),
                indicator = UnderlineIndicator(width = 28.dp),
                colors = dark.copy(container = Color(0xFF475569), selectedContent = Color(0xFFF9A8D4), indicator = Color(0xFFEC4899)),
            ),
            glassBackdrop,
        ),
    )

    private val neons = listOf(
        NamedPreset("Dual-tone Neon", "Neon", neon(Color(0xFF22D3EE), Color(0xFFD946EF))),
        NamedPreset("Neon Violet", "Neon", neon(Color(0xFF6366F1), Color(0xFFC084FC), DotIndicator())),
        NamedPreset("Neon Rose", "Neon", neon(Color(0xFFFB7185), Color(0xFFF43F5E))),
        NamedPreset(
            "Neon Cyan", "Neon",
            neon(Color(0xFF38BDF8), Color(0xFF22D3EE), UnderlineIndicator(), RoundedBarShape(16.dp, 16.dp)),
        ),
        NamedPreset(
            "Neon Borders", "Neon",
            neon(Color(0xFFE879F9), Color(0xFFA855F7), PillIndicator()).let {
                it.copy(colors = it.colors.copy(indicator = Color(0xFFA855F7).copy(alpha = 0.25f)))
            },
        ),
        NamedPreset("Neon Lime", "Neon", neon(Color(0xFFA3E635), Color(0xFF10B981))),
    )

    private val outlines = listOf(
        NamedPreset(
            "Glowing Outlines", "Outline",
            BarStyle(
                shape = RoundedBarShape(topCorner = 20.dp, bottomCorner = 20.dp),
                material = OutlineMaterial(glow = 8.dp),
                indicator = UnderlineIndicator(),
                colors = dark.copy(
                    container = Color(0xFF0F1A16),
                    selectedContent = Color(0xFF6EE7B7),
                    indicator = Color(0xFF34D399),
                    accent = Color(0xFF34D399),
                ),
            ),
        ),
        NamedPreset(
            "Thin Outline Mint", "Outline",
            BarStyle(
                material = OutlineMaterial(width = 1.dp),
                indicator = DotIndicator(),
                colors = dark.copy(container = Color(0xFF111820), indicator = Color(0xFF6EE7B7), accent = Color(0xFF6EE7B7)),
            ),
        ),
        NamedPreset(
            "Brutalist Outlines", "Outline",
            BarStyle(
                shape = RoundedBarShape(topCorner = 14.dp, bottomCorner = 14.dp),
                material = BrutalistMaterial(),
                indicator = PillIndicator(width = 52.dp, height = 40.dp, cornerRadius = 10.dp),
                colors = light.copy(container = Color(0xFFFFF8E7), indicator = Color(0xFFFFD43B), accent = ink),
            ),
            Color(0xFFF4E9D0),
        ),
        NamedPreset(
            "Brutalist Pink", "Outline",
            BarStyle(
                shape = RoundedBarShape(topCorner = 14.dp, bottomCorner = 14.dp),
                material = BrutalistMaterial(),
                indicator = PillIndicator(width = 52.dp, height = 40.dp, cornerRadius = 10.dp),
                colors = light.copy(container = Color(0xFFFFE4F1), indicator = Color(0xFFFF5CA8), accent = ink),
            ),
            Color(0xFFFBCFE8),
        ),
        NamedPreset(
            "Brutalist Dark", "Outline",
            BarStyle(
                shape = RoundedBarShape(topCorner = 14.dp, bottomCorner = 14.dp),
                material = BrutalistMaterial(),
                indicator = PillIndicator(width = 52.dp, height = 40.dp, cornerRadius = 10.dp),
                colors = BarColors(
                    container = Color(0xFF111111),
                    selectedContent = ink,
                    unselectedContent = Color.White.copy(alpha = 0.6f),
                    indicator = Color(0xFFFACC15),
                    accent = Color.White,
                ),
            ),
            Color(0xFF3F3F46),
        ),
        NamedPreset(
            "Double Frame", "Outline",
            BarStyle(
                shape = RoundedBarShape(topCorner = 18.dp, bottomCorner = 18.dp),
                material = DoubleBorderMaterial(),
                indicator = PillIndicator(width = 50.dp, height = 38.dp, cornerRadius = 10.dp),
                colors = light.copy(accent = Color(0xFF6B7280)),
            ),
            lightBackdrop,
        ),
    )

    private val neumorphic = listOf(
        NamedPreset(
            "Neumorphic Extruded", "Neumorphic",
            BarStyle(material = NeumorphicMaterial(), colors = light.copy(container = softGray, indicator = ink.copy(alpha = 0.07f))),
            softGray,
        ),
        NamedPreset(
            "Neumorphic Dock", "Neumorphic",
            BarStyle(
                shape = RoundedBarShape(topCorner = 22.dp, bottomCorner = 22.dp),
                material = NeumorphicMaterial(distance = 4.dp),
                indicator = DotIndicator(),
                colors = light.copy(container = softGray, indicator = Color(0xFF6366F1)),
            ),
            softGray,
        ),
        NamedPreset(
            "Neumorphic Waves", "Neumorphic",
            BarStyle(
                shape = BumpBarShape(),
                material = NeumorphicMaterial(distance = 4.dp),
                indicator = RaisedCircleIndicator(diameter = 44.dp, lift = 22.dp),
                colors = light.copy(container = softGray, indicator = Color.White),
            ),
            softGray,
        ),
        NamedPreset(
            "Well Morphic", "Neumorphic",
            BarStyle(
                material = NeumorphicMaterial(distance = 3.dp, blur = 8.dp),
                indicator = PillIndicator(width = 44.dp, height = 44.dp, cornerRadius = 14.dp),
                colors = light.copy(selectedContent = Color.White, indicator = ink),
            ),
            softGray,
        ),
        NamedPreset(
            "Neumorphic Square Dark", "Neumorphic",
            BarStyle(
                indicator = PillIndicator(width = 44.dp, height = 44.dp, cornerRadius = 12.dp),
                colors = dark.copy(container = Color(0xFF2A2E39), indicator = Color(0xFF3A3F4C)),
            ),
            Color(0xFF20232C),
        ),
        NamedPreset(
            "Neumorphic Orb Label", "Neumorphic",
            BarStyle(
                indicator = RaisedCircleIndicator(diameter = 42.dp, lift = 16.dp),
                labelMode = LabelMode.SelectedOnly,
                colors = dark.copy(container = Color(0xFF2A2E39), indicator = Color(0xFF4B5263)),
            ),
            Color(0xFF20232C),
        ),
    )

    private val waves = listOf(
        NamedPreset(
            "Wave Bump", "Wave",
            BarStyle(
                shape = BumpBarShape(),
                indicator = DotIndicator(offsetY = 17.dp),
                colors = light.copy(container = Color(0xFFE0F2FE), selectedContent = Color(0xFF0369A1), indicator = Color(0xFF0284C7)),
            ),
            Color(0xFF0C4A6E),
        ),
        NamedPreset(
            "Waterdrops Dock", "Wave",
            BarStyle(
                shape = WaveBarShape(),
                indicator = RaisedCircleIndicator(diameter = 44.dp, lift = 20.dp),
                colors = light.copy(container = Color(0xFFBFE3FF), selectedContent = Color.White, indicator = Color(0xFF2563EB)),
            ),
            Color(0xFF0C4A6E),
        ),
        NamedPreset(
            "Ocean Wave Dark", "Wave",
            BarStyle(
                shape = WaveBarShape(amplitude = 5.dp),
                indicator = GlowIndicator(),
                colors = dark.copy(container = Color(0xFF0F2742), selectedContent = Color(0xFF7DD3FC), indicator = Color(0xFF38BDF8)),
            ),
            Color(0xFF020617),
        ),
    )

    private val polygons = listOf(
        NamedPreset("Hexagonal Dock", "Hexagon", polygon(6, Color(0xFF1F2433), Color(0xFF2DD4BF), outlined = true, glow = true)),
        NamedPreset("Hexagonal Violet", "Hexagon", polygon(6, Color(0xFF2A2340), Color(0xFFA78BFA), outlined = true)),
        NamedPreset(
            "Hexagonal Light", "Hexagon",
            polygon(6, Color.White, Color(0xFF9CA3AF), outlined = true, selected = ink, unselected = ink.copy(alpha = 0.45f)),
            lightBackdrop,
        ),
        NamedPreset("Hexagonal Glow", "Hexagon", polygon(6, Color(0xFF1F2433), Color(0xFF14B8A6), outlined = false, glow = true)),
        NamedPreset("Diamond Dock Red", "Diamond", polygon(4, Color(0xFF1F2433), Color(0xFFF87171), outlined = true, size = 50.dp)),
        NamedPreset("Diamond Dock Blue", "Diamond", polygon(4, Color(0xFF1F2433), Color(0xFF3B82F6), outlined = false, glow = true, size = 50.dp)),
        NamedPreset("Diamond Dock Gray", "Diamond", polygon(4, Color(0xFF2A2E39), Color(0xFF6B7280), outlined = false, size = 50.dp)),
    )

    private val radial = listOf(
        NamedPreset(
            "Radial Fan Dark", "Radial",
            BarStyle(shape = pillWithAction(), indicator = DotIndicator(), colors = dark.copy(indicator = Color(0xFF4C8DFF))),
            centerAction = CenterActionStyle.RadialMenu,
        ),
        NamedPreset(
            "Radial Fan Light", "Radial",
            BarStyle(shape = pillWithAction(), indicator = DotIndicator(), colors = light.copy(indicator = ink, accent = ink)),
            lightBackdrop,
            centerAction = CenterActionStyle.RadialMenu,
        ),
        NamedPreset(
            "Radial Fan Notch", "Radial",
            BarStyle(
                shape = CenterNotchBarShape(),
                indicator = DotIndicator(),
                colors = dark.copy(indicator = Color(0xFFA78BFA), accent = Color(0xFF8B5CF6)),
            ),
            centerAction = CenterActionStyle.RadialMenu,
        ),
    )

    private val glows = listOf(
        NamedPreset("Targeted Glow", "Glow", glowDock(Color(0xFF22C55E))),
        NamedPreset("Targeted Glow Pink", "Glow", glowDock(Color(0xFFE879F9))),
        NamedPreset(
            "Targeted Segment", "Glow",
            glowDock(Color(0xFF2DD4BF)).copy(
                indicator = CombinedIndicator(
                    PillIndicator(width = 50.dp, height = 44.dp, cornerRadius = 12.dp),
                    GlowIndicator(beam = true),
                ),
            ).let { it.copy(colors = it.colors.copy(indicator = Color(0xFF2DD4BF).copy(alpha = 0.6f))) },
        ),
    )

    private val minimal = listOf(
        NamedPreset(
            "Minimal Dots", "Minimal",
            BarStyle(
                indicator = DotIndicator(),
                colors = dark.copy(container = Color.Transparent, unselectedContent = Color.White.copy(alpha = 0.4f), indicator = Color.White),
            ),
        ),
        NamedPreset(
            "Magnetic Orb", "Minimal",
            BarStyle(
                indicator = OrbIndicator(),
                colors = dark.copy(container = Color(0xFF1A1F2B), selectedContent = Color.Transparent, indicator = Color(0xFF4ADE80)),
            ),
        ),
        NamedPreset(
            "Magnetic Dots", "Minimal",
            BarStyle(
                indicator = NoIndicator,
                itemDisplay = ItemDisplay.Dot,
                colors = dark.copy(container = Color.Transparent, unselectedContent = Color.White.copy(alpha = 0.35f)),
            ),
        ),
        NamedPreset(
            "Minimal Typography", "Minimal",
            BarStyle(
                shape = RoundedBarShape(topCorner = 18.dp, bottomCorner = 18.dp),
                indicator = UnderlineIndicator(width = 18.dp, edgePadding = 4.dp),
                labelMode = LabelMode.Always,
                height = 68.dp,
                colors = light.copy(indicator = ink),
            ),
            lightBackdrop,
        ),
        NamedPreset(
            "Typography Only", "Minimal",
            BarStyle(
                indicator = UnderlineIndicator(width = 16.dp),
                itemDisplay = ItemDisplay.Text,
                labelStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                selectedLabelStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                colors = dark.copy(container = Color(0xFF1A1F2B), indicator = Color.White),
            ),
        ),
        NamedPreset(
            "Labeled Light Dock", "Minimal",
            BarStyle(
                shape = RoundedBarShape(topCorner = 18.dp, bottomCorner = 18.dp),
                indicator = NoIndicator,
                labelMode = LabelMode.Always,
                height = 68.dp,
                colors = light.copy(unselectedContent = ink.copy(alpha = 0.4f)),
            ),
            lightBackdrop,
        ),
    )

    /** Every preset, in gallery order. */
    val all: List<NamedPreset> =
        pills + notches + glass + neons + outlines + neumorphic + waves + polygons + radial + glows + minimal

    /** Presets grouped by family, in gallery order. */
    val byFamily: Map<String, List<NamedPreset>> = all.groupBy { it.family }

    /** Look up a preset by its display name. */
    fun named(name: String): NamedPreset? = all.firstOrNull { it.name == name }

    /** Shortcuts for the most common looks. */
    val FloatingPill: BarStyle get() = all.first().style
    val DualToneNeon: BarStyle get() = named("Dual-tone Neon")!!.style
    val LiquidGlass: BarStyle get() = named("Liquid Glass")!!.style
}
