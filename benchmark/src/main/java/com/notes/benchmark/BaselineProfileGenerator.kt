package com.notes.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates Baseline Profiles for the Notes app.
 *
 * Baseline Profiles improve startup and runtime performance by pre-compiling
 * critical user paths (hot code) with AOT compilation.
 *
 * The generated profile is placed in `app/src/main/baseline-prof.txt`.
 *
 * Run with: ./gradlew :benchmark:pixel6Api33BenchmarkAndroidTest
 *           -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=BaselineProfile
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generateBaselineProfile() =
        baselineProfileRule.collect(
            packageName = PACKAGE_NAME,
            stableIterations = 2,
            maxIterations = 8,
        ) {
            // --- Critical Journey 1: App startup ---
            pressHome()
            startActivityAndWait()

            // --- Critical Journey 2: Scroll through notes ---
            device.wait(Until.hasObject(By.res("note_list")), 5_000)
            val noteList = device.findObject(By.res("note_list"))
            noteList?.let {
                it.setGestureMargin(device.displayWidth / 5)
                it.fling(Direction.DOWN)
                device.waitForIdle()
                it.fling(Direction.UP)
                device.waitForIdle()
            }

            // --- Critical Journey 3: Navigate to Add/Edit Note ---
            val fab = device.findObject(By.desc("Add note"))
            fab?.click()
            device.waitForIdle()
            device.wait(Until.hasObject(By.desc("Save note")), 3_000)

            // Navigate back
            val backButton = device.findObject(By.desc("Back"))
            backButton?.click()
            device.waitForIdle()
            device.wait(Until.hasObject(By.desc("Add note")), 3_000)

            // --- Critical Journey 4: Open filter and sort sections ---
            val filterButton = device.findObject(By.desc("Filter notes"))
            filterButton?.click()
            device.waitForIdle()

            val sortButton = device.findObject(By.desc("Sort notes"))
            sortButton?.click()
            device.waitForIdle()

            // --- Critical Journey 5: Navigate to Trash ---
            val trashButton = device.findObject(By.desc("Trash"))
            trashButton?.click()
            device.waitForIdle()
            device.wait(Until.hasObject(By.text("Trash")), 3_000)

            // Navigate back to home
            val trashBack = device.findObject(By.desc("Back"))
            trashBack?.click()
            device.waitForIdle()
        }

    companion object {
        private const val PACKAGE_NAME = "com.notes.app"
    }
}
