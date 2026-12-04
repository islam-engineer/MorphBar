package com.morphbar.sample

import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.Choreographer
import android.view.FrameMetrics
import android.view.Window
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composer
import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.morphbar.MorphBar
import com.morphbar.presets.BarPresets
import com.morphbar.presets.NamedPreset
import kotlinx.coroutines.delay
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

/**
 * Low-end device benchmark: shows every preset in turn, switches tabs [Switches] times, and records
 *  - how many MorphBar composables ran per tab switch, and in how many frames (ideal: once, at the switch),
 *  - every frame's total time while the selection animates.
 * Results go to Logcat (tag MorphBarBench) and to Android/data/com.morphbar.sample/files/bench.csv. Start it with
 * `adb shell am start -n com.morphbar.sample/.BenchmarkActivity`.
 */
class BenchmarkActivity : ComponentActivity() {

    private val frameDurationsNs = mutableListOf<Long>()
    private val metricsThread = HandlerThread("bench-metrics").apply { start() }
    @Volatile private var recordingFrames = false

    @OptIn(InternalComposeTracingApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A screen timeout mid-run stops frames and recomposition, which would read as "no work".
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        Composer.setTracer(RecompositionCounter)
        FrameCounter.start()
        window.addOnFrameMetricsAvailableListener(
            Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
                if (!recordingFrames) return@OnFrameMetricsAvailableListener
                if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 1L) return@OnFrameMetricsAvailableListener
                synchronized(frameDurationsNs) { frameDurationsNs += metrics.getMetric(FrameMetrics.TOTAL_DURATION) }
            },
            Handler(metricsThread.looper),
        )
        setContent { BenchmarkScreen(::runPreset, ::finishRun) }
    }

    private val rows = mutableListOf<String>()

    /** Called by the screen around each preset's tab switches. */
    private fun runPreset(preset: NamedPreset, phase: Phase) {
        when (phase) {
            Phase.Start -> {
                RecompositionCounter.reset()
                synchronized(frameDurationsNs) { frameDurationsNs.clear() }
                recordingFrames = true
            }
            Phase.End -> {
                recordingFrames = false
                val frames = synchronized(frameDurationsNs) { frameDurationsNs.sorted() }
                val ms = frames.map { it / 1_000_000.0 }
                fun pct(p: Double) = if (ms.isEmpty()) 0.0 else ms[((ms.size - 1) * p).toInt()]
                val slow = ms.count { it > 16.7 }
                val row = listOf(
                    preset.name, preset.family, ms.size,
                    "%.1f".format(pct(0.5)), "%.1f".format(pct(0.9)), "%.1f".format(pct(0.95)), "%.1f".format(ms.maxOrNull() ?: 0.0),
                    slow, "%.1f".format(RecompositionCounter.calls.get() / Switches.toDouble()),
                    "%.1f".format(RecompositionCounter.allCalls.get() / Switches.toDouble()),
                    "%.1f".format(RecompositionCounter.frames().toDouble() / Switches),
                ).joinToString(",")
                rows += row
                if (ms.isEmpty()) Log.w(Tag, "No frames recorded for ${preset.name}: was the screen on?")
                Log.i(Tag, row)
            }
        }
    }

    private fun finishRun() {
        val header = "preset,family,frames,p50_ms,p90_ms,p95_ms,max_ms,frames_over_16ms,morphbar_runs_per_switch,all_runs_per_switch,recomposing_frames_per_switch"
        // App-specific external storage: `adb pull` can read it without root or a debuggable build.
        val file = File(getExternalFilesDir(null) ?: filesDir, "bench.csv")
        file.writeText((listOf(header) + rows).joinToString("\n"))
        Log.i(Tag, "DONE ${rows.size} presets -> $file")
    }

    override fun onDestroy() {
        metricsThread.quitSafely()
        super.onDestroy()
    }

    enum class Phase { Start, End }

    companion object {
        const val Tag = "MorphBarBench"
        const val Switches = 8
    }
}

/** Counts executions of MorphBar's own composables (not the sample's) and the frames they happen in. */
@OptIn(InternalComposeTracingApi::class)
private object RecompositionCounter : CompositionTracer {
    /** MorphBar's own composables. */
    val calls = AtomicInteger()

    /** Every composable below the bar, Compose's own included (what Layout Inspector counts). */
    val allCalls = AtomicInteger()
    private val frameSet = HashSet<Long>()

    fun reset() {
        calls.set(0)
        allCalls.set(0)
        synchronized(frameSet) { frameSet.clear() }
    }

    fun frames() = synchronized(frameSet) { frameSet.size }

    override fun isTraceInProgress() = true

    override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) {
        // Only the bar changes while switching tabs, so everything except the sample's own screen code counts.
        // Skipped composables don't report here; only ones that actually run do.
        if (info.startsWith("com.morphbar.sample.")) return
        allCalls.incrementAndGet()
        synchronized(frameSet) { frameSet += FrameCounter.frame }
        if (info.startsWith("com.morphbar.")) calls.incrementAndGet()
    }

    override fun traceEventEnd() = Unit
}

/** Numbers each frame, so recompositions can be grouped by the frame they ran in. */
private object FrameCounter : Choreographer.FrameCallback {
    @Volatile var frame = 0L

    fun start() = Choreographer.getInstance().postFrameCallback(this)

    override fun doFrame(frameTimeNanos: Long) {
        frame++
        Choreographer.getInstance().postFrameCallback(this)
    }
}

@Composable
private fun BenchmarkScreen(onPhase: (NamedPreset, BenchmarkActivity.Phase) -> Unit, onDone: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Starting…") }
    val presets = BarPresets.all
    val preset = presets[index.coerceAtMost(presets.lastIndex)]

    LaunchedEffect(Unit) {
        delay(1_500) // let the app settle after launch
        for (i in presets.indices) {
            index = i
            selected = 0
            status = "${i + 1}/${presets.size}  ${presets[i].name}"
            delay(800) // first composition and any one-time work
            onPhase(presets[i], BenchmarkActivity.Phase.Start)
            val count = itemsFor(presets[i]).size
            repeat(BenchmarkActivity.Switches) {
                selected = (selected + 1) % count
                delay(600) // the selection animation finishes well within this
            }
            onPhase(presets[i], BenchmarkActivity.Phase.End)
        }
        status = "Done: ${presets.size} presets"
        onDone()
    }

    Box(Modifier.fillMaxSize().background(preset.previewBackground)) {
        Column(Modifier.statusBarsPadding().padding(16.dp)) {
            Text(status, color = Color.White)
        }
        key(preset.name) {
            // Remembered like a real screen would, so only the selection changes between switches.
            val items = remember(preset) { itemsFor(preset) }
            val center = remember(preset) { centerActionFor(preset) }
            MorphBar(
                items = items,
                selectedIndex = selected,
                onItemSelected = { selected = it },
                style = preset.style,
                centerAction = center,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
            )
        }
    }
}
