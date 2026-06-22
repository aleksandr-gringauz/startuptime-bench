package com.example.startuptime.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.TraceSectionMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Cold-start benchmark for the Datadog sample app.
 *
 * Compare SDK versions by assembling the app against different versions, e.g.:
 *   ./gradlew :app:assembleBenchmark -PdatadogSdkVersion=3.6.0
 *   ./gradlew :app:assembleBenchmark -PdatadogSdkVersion=3.8.0
 * then running this benchmark against each installed build.
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @OptIn(ExperimentalMetricApi::class)
    @Test
    fun startupCold() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(
            StartupTimingMetric(),
            // Custom androidx.tracing spans emitted from StartupApp.initializeDatadog().
            TraceSectionMetric("DD.init.total", mode = TraceSectionMetric.Mode.Sum),
            TraceSectionMetric("DD.Datadog.initialize", mode = TraceSectionMetric.Mode.Sum),
            TraceSectionMetric("DD.Rum.enable", mode = TraceSectionMetric.Mode.Sum),
            TraceSectionMetric("DD.Logs.enable", mode = TraceSectionMetric.Mode.Sum),
            TraceSectionMetric("DD.Trace.enable", mode = TraceSectionMetric.Mode.Sum),
            TraceSectionMetric("DD.OkHttp.setup", mode = TraceSectionMetric.Mode.Sum)
        ),
        // None avoids the app's (older) profileinstaller, which doesn't support API 36.
        compilationMode = CompilationMode.Full(),
        iterations = ITERATIONS,
        startupMode = StartupMode.COLD
    ) {
        pressHome()
        startActivityAndWait()
    }

    private companion object {
        const val TARGET_PACKAGE = "com.example.startuptime"
        const val ITERATIONS = 10
    }
}
