package com.notes.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Measures frame timing during screen navigation transitions.
 *
 * Navigation transitions involve animated content changes (slide/fade) that are
 * particularly sensitive to frame drops. This benchmark captures [FrameTimingMetric]
 * during two critical navigation flows:
 *
 * 1. **NoteList → AddEditNote → Back**: Tests the primary creation flow. The transition
 *    involves composing the AddEditNote screen with color picker, category picker,
 *    formatting toolbar, and multiple text fields.
 *
 * 2. **NoteList → Trash → Back**: Tests the trash management flow. The Trash screen
 *    loads a separate list of deleted notes with swipe-to-delete animations.
 *
 * Both tests use UI Automator to find elements by content description (accessibility
 * labels) and simulate real user taps. The [FrameTimingMetric] records frame durations
 * during the entire measure block, including the animated transitions.
 *
 * @see StartupBenchmark for startup latency
 * @see ScrollBenchmark for scroll frame timing
 */
@RunWith(AndroidJUnit4::class)
class NavigationBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    /**
     * Measures frame timing for NoteList → AddEditNote → back navigation.
     *
     * Taps the floating action button ("Add note"), waits for the AddEditNote screen
     * to appear (identified by the "Save note" content description), then navigates
     * back and waits for the note list to reappear.
     */
    @Test
    fun navigateToAddNote() =
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(FrameTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.WARM,
            compilationMode = CompilationMode.DEFAULT,
            setupBlock = {
                pressHome()
                startActivityAndWait()
            },
        ) {
            // Click the FAB to navigate to AddEditNote screen
            val fab = device.findObject(By.desc("Add note"))
            fab?.click()
            device.waitForIdle()

            // Wait for the AddEditNote screen to appear
            device.wait(Until.hasObject(By.desc("Save note")), 3_000)

            // Navigate back
            val backButton = device.findObject(By.desc("Back"))
            backButton?.click()
            device.waitForIdle()

            // Wait for note list screen to reappear
            device.wait(Until.hasObject(By.desc("Add note")), 3_000)
        }

    /**
     * Measures frame timing for NoteList → Trash → back navigation.
     *
     * Taps the "Trash" icon in the top bar, waits for the Trash screen to load
     * (identified by the "Trash" text), then navigates back to the note list.
     */
    @Test
    fun navigateToTrash() =
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(FrameTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.WARM,
            compilationMode = CompilationMode.DEFAULT,
            setupBlock = {
                pressHome()
                startActivityAndWait()
            },
        ) {
            // Click the Trash icon in the top bar
            val trashButton = device.findObject(By.desc("Trash"))
            trashButton?.click()
            device.waitForIdle()

            // Wait for the Trash screen to appear
            device.wait(Until.hasObject(By.text("Trash")), 3_000)

            // Navigate back
            val backButton = device.findObject(By.desc("Back"))
            backButton?.click()
            device.waitForIdle()

            // Wait for note list screen to reappear
            device.wait(Until.hasObject(By.desc("Add note")), 3_000)
        }

    companion object {
        private const val PACKAGE_NAME = "com.notes.app"
    }
}
