package net.opatry.resume.testing

import net.opatry.resume.diagnostics.Analytics
import net.opatry.resume.diagnostics.AnalyticsEvent

/** Keeps the events the app sent, in order, so a test can assert what was measured. */
class RecordingAnalytics : Analytics {
    val events = mutableListOf<AnalyticsEvent>()

    override fun track(event: AnalyticsEvent) {
        events += event
    }
}
