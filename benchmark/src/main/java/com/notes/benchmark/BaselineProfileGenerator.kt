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
 * ### What are Baseline Profiles?
 * Baseline Profiles are a list of classes and methods that the ART runtime should
 * compile ahead-of-time (AOT) during app installation or first launch. Without them,
 * code is interpreted or JIT-compiled on first use, causing visible jank and slower
 * startup. With Baseline Profiles, critical code paths are pre-compiled to native
 * machine code, improving startup by 20-40% and eliminating first-run jank.
 *
 * ### How this generator works
 * The [BaselineProfileRule] instruments the app and records which classes and methods
 * are loaded during the test. It iterates until the profile stabilizes
 * ([stableIterations] = 2, [maxIterations] = 8). The generator walks through every
 * critical user journey so the profile captures all hot code paths:
 *
 * 1. **App startup** — Covers `Application.onCreate()`, Hilt DI graph construction,
 *    `Activity.onCreate()`, and initial Compose layout/measure/draw.
 * 2. **Scroll through notes** — Covers `LazyColumn` item composition, `NoteCard`
 *    rendering, and recycling behavior.
 * 3. **Navigate to Add/Edit Note** — Covers navigation transitions, `AddEditNoteScreen`
 *    composition with color picker, formatting toolbar, and text fields.
 * 4. **Open filter and sort sections** — Covers `FilterSection` and `OrderSection`
 *    composables with animated visibility.
 * 5. **Navigate to Trash** — Covers `TrashScreen` composition and swipe-to-delete
 *    item rendering.
 *
 * ### Output
 * The generated profile is placed at `app/src/main/baseline-prof.txt`. The
 * `profileinstaller` library (included in the `:app` module) ensures the profile
 * is applied on first app install or update.
 *
 * ### How to run
 * ```bash
 * ./gradlew :benchmark:pixel6Api33BenchmarkAndroidTest \
 *   -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=BaselineProfile
 * ```
 *
 * @see StartupBenchmark for measuring the impact of Baseline Profiles on startup
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    /**
     * Walks through all critical user journeys to generate a comprehensive profile.
     *
     * Each journey section is annotated with comments. The [BaselineProfileRule.collect]
     * method records all class/method accesses and outputs the profile when stable.
     */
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
