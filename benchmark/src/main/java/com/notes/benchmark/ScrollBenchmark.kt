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
 * Measures frame timing while scrolling the notes LazyColumn.
 *
 * This benchmark targets the LazyColumn with testTag("note_list")
 * and measures jank (dropped frames) during vertical scrolling.
 *
 * Note: Requires existing notes in the app's database for meaningful results.
 * Consider pre-populating data in the setup block.
 */
@RunWith(AndroidJUnit4::class)
class ScrollBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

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
