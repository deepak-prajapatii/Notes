package com.notes.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Measures frame timing (jank) while scrolling the notes [LazyColumn][androidx.compose.foundation.lazy.LazyColumn].
 *
 * Scroll performance is one of the most user-visible performance characteristics.
 * This benchmark uses [FrameTimingMetric] to capture per-frame durations during
 * fling gestures on the main note list. Frames that exceed the 16.6 ms budget
 * (60 fps) are counted as "janky" in the benchmark output.
 *
 * ### How it works
 * 1. **Setup**: Launches the app and waits for the `note_list` test tag to appear.
 * 2. **Measure**: Finds the `note_list` element via UI Automator, then performs
 *    a fling down followed by a fling up. [FrameTimingMetric] records every frame
 *    duration during the measure block.
 * 3. **Report**: Outputs P50, P90, P95, P99 frame durations and total janky frame count.
 *
 * ### Compose stability impact
 * If domain model classes are not marked as stable (via `@Immutable` or the stability
 * config file), each `NoteCard` composable will recompose on every frame during scroll,
 * causing severe jank. The stability configuration in `presentation/stability-config.txt`
 * ensures that `Note`, `NoteCategory`, and other domain types are treated as stable,
 * allowing Compose to skip recomposition for cards whose data hasn't changed.
 *
 * @see StartupBenchmark for startup latency
 * @see NavigationBenchmark for transition frame timing
 */
@RunWith(AndroidJUnit4::class)
class ScrollBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    /**
     * Scrolls the note list down and back up, measuring frame timing throughout.
     *
     * Uses [StartupMode.WARM] so the process is alive and the list is populated.
     * The gesture margin is set to 1/5 of the display width to avoid triggering
     * edge gestures (system back navigation).
     */
    @Test
    fun scrollNoteList() =
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(FrameTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.WARM,
            compilationMode = CompilationMode.DEFAULT,
            setupBlock = {
                pressHome()
                startActivityAndWait()
                // Wait for the note list to be visible
                device.wait(Until.hasObject(By.res("note_list")), 5_000)
            },
        ) {
            val noteList = device.findObject(By.res("note_list"))
            noteList?.let {
                // Scroll down then back up to measure frame timing
                it.setGestureMargin(device.displayWidth / 5)
                it.fling(Direction.DOWN)
                device.waitForIdle()
                it.fling(Direction.UP)
                device.waitForIdle()
            }
        }

    companion object {
        private const val PACKAGE_NAME = "com.notes.app"
    }
}
