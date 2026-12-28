package net.opatry.resume.diagnostics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/** Store builds: events go to Google Analytics, and to the crash reports as breadcrumbs through [breadcrumbs]. */
internal class FirebaseAnalyticsSink(
    private val firebase: FirebaseAnalytics,
    private val breadcrumbs: Analytics,
) : Analytics {
    override fun track(event: AnalyticsEvent) {
        breadcrumbs.track(event)
        val bundle = Bundle().apply { event.parameters.forEach { (key, value) -> putString(key, value) } }
        firebase.logEvent(event.name, bundle)
    }
}

fun buildAnalytics(context: Context, logger: AppLogger): Analytics = FirebaseAnalyticsSink(
    firebase = FirebaseAnalytics.getInstance(context),
    breadcrumbs = AppLoggerAnalytics(logger),
)
