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
 * Tests the critical user flow: NoteList → AddEditNote → back to NoteList.
 * Captures frame timing metrics for the animated transitions.
 */
@RunWith(AndroidJUnit4::class)
class NavigationBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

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
