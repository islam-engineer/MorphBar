package com.morphbar.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.captureRoboImage
import com.morphbar.MorphBar
import com.morphbar.presets.BarPresets
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageTypeSpecifier
import javax.imageio.metadata.IIOMetadataNode

/**
 * Marketing images: the GitHub social preview (1280×640) and the README demo GIF.
 * Regenerate with ./gradlew :sample:recordRoborazziDebug
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PromoAssets {

    @get:Rule
    val compose = createComposeRule()

    private val tag = "shot"
    private val heroNames = listOf("Liquid Glass", "Dual-tone Neon", "Water-drop Dock", "Hexagonal Dock")

    private fun settle(ms: Long) {
        Snapshot.sendApplyNotifications()
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    /** 640×320dp at xhdpi (2x) = exactly 1280×640px, GitHub's social preview size. */
    @Test
    @Config(sdk = [35], qualifiers = "w700dp-h400dp-xhdpi")
    fun socialPreview() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Row(
                    Modifier
                        .testTag(tag)
                        .size(640.dp, 320.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF151A33), Color(0xFF05070D))))
                        .padding(horizontal = 32.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.width(250.dp)) {
                        Text("MorphBar", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Animated bottom navigation for Jetpack Compose",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "64 styles · glass · neon · neumorphic · notch · radial menu",
                            color = Color(0xFF8FB4FF),
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.width(310.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        listOf("Liquid Glass", "Dual-tone Neon", "Water-drop Dock").forEachIndexed { i, name ->
                            val preset = BarPresets.named(name)!!
                            Box(Modifier.padding(top = if (i == 2) 24.dp else 0.dp)) {
                                MorphBar(
                                    items = demoItems,
                                    selectedIndex = i + 1,
                                    onItemSelected = {},
                                    style = preset.style.copy(horizontalMargin = 0.dp, bottomMargin = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        settle(1_500)
        compose.onNodeWithTag(tag).captureRoboImage("../docs/images/social-preview.png")
    }

    /** Four bars switching tabs together, recorded frame by frame into docs/images/demo.gif. */
    @Test
    @Config(sdk = [35], qualifiers = "w700dp-h1400dp-hdpi")
    fun demoGif() {
        // Frames are only written to disk when recording (./gradlew :sample:recordRoborazziDebug).
        assumeTrue(System.getProperty("roborazzi.test.record") == "true")
        var selected by mutableIntStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Column(
                    Modifier
                        .testTag(tag)
                        .width(400.dp)
                        .background(Color(0xFF05070D))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    heroNames.forEach { name ->
                        val preset = BarPresets.named(name)!!
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(preset.previewBackground)
                                .padding(top = 34.dp, bottom = 6.dp),
                        ) {
                            MorphBar(
                                items = demoItems,
                                selectedIndex = selected,
                                onItemSelected = {},
                                style = preset.style,
                            )
                        }
                    }
                }
            }
        }
        settle(1_000)

        val frameDir = File("build/gif-frames").apply { deleteRecursively(); mkdirs() }
        val frames = mutableListOf<File>()
        val frameMs = 40L
        // Visit every tab and come back to the start, holding each one briefly.
        listOf(1, 2, 3, 4, 2, 0).forEach { target ->
            selected = target
            Snapshot.sendApplyNotifications()
            repeat(16) {
                compose.mainClock.advanceTimeBy(frameMs)
                compose.waitForIdle()
                val file = File(frameDir, "f_%03d.png".format(frames.size))
                compose.onNodeWithTag(tag).captureRoboImage(file.path)
                frames += file
            }
        }
        writeGif(frames, File("../docs/images/demo.gif"), frameMs.toInt())
    }

    private fun writeGif(frames: List<File>, out: File, delayMs: Int) {
        val writer = ImageIO.getImageWritersByFormatName("gif").next()
        out.delete()
        ImageIO.createImageOutputStream(out).use { stream ->
            writer.output = stream
            writer.prepareWriteSequence(null)
            frames.forEachIndexed { index, file ->
                val source = ImageIO.read(file)
                val image = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_RGB).apply {
                    createGraphics().apply { drawImage(source, 0, 0, null); dispose() }
                }
                val param = writer.defaultWriteParam
                val meta = writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(image), param)
                val format = meta.nativeMetadataFormatName
                val root = meta.getAsTree(format) as IIOMetadataNode
                root.child("GraphicControlExtension").apply {
                    setAttribute("disposalMethod", "none")
                    setAttribute("userInputFlag", "FALSE")
                    setAttribute("transparentColorFlag", "FALSE")
                    setAttribute("delayTime", (delayMs / 10).toString())
                    setAttribute("transparentColorIndex", "0")
                }
                if (index == 0) {
                    // NETSCAPE2.0 extension = loop forever.
                    root.child("ApplicationExtensions").appendChild(
                        IIOMetadataNode("ApplicationExtension").apply {
                            setAttribute("applicationID", "NETSCAPE")
                            setAttribute("authenticationCode", "2.0")
                            userObject = byteArrayOf(1, 0, 0)
                        },
                    )
                }
                meta.setFromTree(format, root)
                writer.writeToSequence(IIOImage(image, null, meta), param)
            }
            writer.endWriteSequence()
        }
        writer.dispose()
    }

    private fun IIOMetadataNode.child(name: String): IIOMetadataNode {
        for (i in 0 until length) {
            val node = item(i)
            if (node.nodeName == name) return node as IIOMetadataNode
        }
        return IIOMetadataNode(name).also { appendChild(it) }
    }
}
