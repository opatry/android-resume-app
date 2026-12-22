package net.opatry.resume.diagnostics

import android.util.Log

/** Debug builds: everything goes to Logcat, the same stream the release build reports. */
internal class LogcatAppLogger : AppLogger {
    override fun event(name: String, attributes: Map<String, String>) {
        Log.i(TAG, formatEvent(name, attributes))
    }

    override fun screen(name: String) {
        Log.i(TAG, "screen $name")
    }

    override fun nonFatal(error: Throwable, where: String) {
        Log.w(TAG, "non-fatal at $where", error)
    }

    private companion object {
        const val TAG = "MyResume"
    }
}

fun buildAppLogger(): AppLogger = LogcatAppLogger()
