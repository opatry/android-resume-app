package net.opatry.resume.diagnostics

import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Store builds: events and screens become breadcrumbs attached to the next crash report, the screen also
 * sets a custom key, and caught errors are recorded as non-fatal issues.
 */
internal class CrashlyticsAppLogger(private val crashlytics: FirebaseCrashlytics) : AppLogger {
    override fun event(name: String, attributes: Map<String, String>) {
        crashlytics.log(formatEvent(name, attributes))
    }

    override fun screen(name: String) {
        crashlytics.setCustomKey(KEY_SCREEN, name)
        crashlytics.log("screen $name")
    }

    override fun nonFatal(error: Throwable, where: String) {
        crashlytics.log("non-fatal at $where")
        crashlytics.recordException(error)
    }

    private companion object {
        const val KEY_SCREEN = "screen"
    }
}

fun buildAppLogger(): AppLogger = CrashlyticsAppLogger(FirebaseCrashlytics.getInstance())
