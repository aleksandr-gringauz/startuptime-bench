package com.example.startuptime

import android.app.Application
import androidx.tracing.trace
import com.datadog.android.Datadog
import com.datadog.android.DatadogSite
import com.datadog.android.core.configuration.Configuration
import com.datadog.android.log.Logs
import com.datadog.android.log.LogsConfiguration
import com.datadog.android.okhttp.DatadogInterceptor
import com.datadog.android.privacy.TrackingConsent
import com.datadog.android.rum.Rum
import com.datadog.android.rum.RumConfiguration
import com.datadog.android.rum.tracking.ActivityViewTrackingStrategy
import com.datadog.android.trace.Trace
import com.datadog.android.trace.TraceConfiguration
import okhttp3.OkHttpClient

/**
 * Initializes the Datadog SDK on the startup path, mirroring the module set
 * reported in RUMS-6040 (RUM + Logs + Trace + OkHttp). Used to compare cold
 * startup cost across SDK versions via Macrobenchmark.
 */
class StartupApp : Application() {

    lateinit var okHttpClient: OkHttpClient
        private set

    override fun onCreate() {
        super.onCreate()
        initializeDatadog()
    }

    private fun initializeDatadog() = trace("DD.init.total") {
        val configuration = Configuration.Builder(
            clientToken = CLIENT_TOKEN,
            env = "benchmark",
            variant = "benchmark"
        )
            .useSite(DatadogSite.US1)
            .build()

        trace("DD.Datadog.initialize") {
            Datadog.initialize(this, configuration, TrackingConsent.GRANTED)
        }

        trace("DD.Rum.enable") {
            Rum.enable(
                RumConfiguration.Builder(RUM_APPLICATION_ID)
                    .useViewTrackingStrategy(ActivityViewTrackingStrategy(true))
                    .trackUserInteractions()
                    .trackLongTasks(LONG_TASK_THRESHOLD_MS)
                    .build()
            )
        }

        trace("DD.Logs.enable") {
            Logs.enable(LogsConfiguration.Builder().build())
        }

        trace("DD.Trace.enable") {
            Trace.enable(TraceConfiguration.Builder().build())
        }

        // Represents the OkHttp module being on the startup path, like the customer's app.
        trace("DD.OkHttp.setup") {
            okHttpClient = OkHttpClient.Builder()
                .addInterceptor(DatadogInterceptor.Builder(emptyMap()).build())
                .build()
        }
    }

    companion object {
        private const val CLIENT_TOKEN = "TODO"
        private const val RUM_APPLICATION_ID = "TODO"
        private const val LONG_TASK_THRESHOLD_MS = 100L
    }
}
