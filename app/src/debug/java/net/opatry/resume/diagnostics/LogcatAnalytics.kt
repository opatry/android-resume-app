package net.opatry.resume.diagnostics

import android.content.Context

/** Debug builds: no analytics SDK. Every event is logged with its parameters, as the release build would send them. */
internal class LogcatAnalytics(private val logger: AppLogger) : Analytics {
    override fun track(event: AnalyticsEvent) {
        logger.event(event.name, event.parameters)
    }
}

fun buildAnalytics(@Suppress("UNUSED_PARAMETER") context: Context, logger: AppLogger): Analytics =
    LogcatAnalytics(logger)
