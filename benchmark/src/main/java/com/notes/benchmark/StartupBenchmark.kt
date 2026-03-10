package com.notes.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Measures app startup latency across three [StartupMode]s using [StartupTimingMetric].
 *
 * The Android runtime has three distinct startup modes, each representing a different
 * level of process/activity reuse:
 *
 * - **Cold**: The OS kills the app process before each iteration, simulating a first launch
 *   or a launch after the system reclaims memory. This is the slowest path because it includes
 *   process fork, class loading, `Application.onCreate()`, and `Activity.onCreate()`.
 *
 * - **Warm**: The activity is destroyed but the process stays alive. The ART VM, static
 *   singletons, and Hilt component are already initialized, so only `Activity.onCreate()`
 *   runs again. This simulates returning to the app after the OS reclaimed the activity.
 *
 * - **Hot**: The activity is merely paused/resumed (`onPause` → `onResume`). No object
 *   creation occurs — this simulates a quick app-switch and is the fastest path.
 *
 * Each test runs 5 iterations with [CompilationMode.DEFAULT] (Baseline Profile + JIT).
 * Results are written to `build/outputs/connected_android_test_additional_output/` as JSON.
 *
 * ### How to run
 * ```bash
 * ./gradlew :benchmark:connectedBenchmarkAndroidTest
 * ```
 * Requires a physical device or emulator running API 29+.
 *
 * @see ScrollBenchmark for frame-timing benchmarks
 * @see NavigationBenchmark for transition benchmarks
 * @see BaselineProfileGenerator for profile generation
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    /**
     * Measures cold startup latency.
     *
     * The app process is killed before each iteration. This captures the full startup
     * cost including process creation, Hilt DI graph construction, Room database
     * initialization, and initial Compose layout/measure/draw.
     */
    @Test
    fun startupCold() =
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(StartupTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.COLD,
            compilationMode = CompilationMode.DEFAULT,
        ) {
            pressHome()
            startActivityAndWait()
        }

    /**
     * Measures warm startup latency.
     *
     * The activity is finished but the process remains alive. ART, Hilt singletons,
     * and cached objects are reused, so this measures only `Activity.onCreate()` and
     * the Compose recomposition from scratch.
     */
    @Test
    fun startupWarm() =
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(StartupTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.WARM,
            compilationMode = CompilationMode.DEFAULT,
        ) {
            pressHome()
            startActivityAndWait()
        }

    /**
     * Measures hot startup latency.
     *
     * The activity is only paused and resumed (`onPause` → `onResume`). No objects
     * are recreated. This represents the fastest possible app-switch path and
     * should show minimal latency.
     */
    @Test
    fun startupHot() =
        benchmarkRule.measureRepeated(
            packageName = PACKAGE_NAME,
            metrics = listOf(StartupTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.HOT,
            compilationMode = CompilationMode.DEFAULT,
        ) {
            pressHome()
            startActivityAndWait()
        }

    companion object {
        private const val PACKAGE_NAME = "com.notes.app"
    }
}
