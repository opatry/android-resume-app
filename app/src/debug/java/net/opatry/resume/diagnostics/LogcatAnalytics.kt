package net.opatry.resume.diagnostics

import android.content.Context

/** Debug builds: no analytics SDK. Events only go to Logcat, through the logger. */
fun buildAnalytics(@Suppress("UNUSED_PARAMETER") context: Context, logger: AppLogger): Analytics =
    AppLoggerAnalytics(logger)
