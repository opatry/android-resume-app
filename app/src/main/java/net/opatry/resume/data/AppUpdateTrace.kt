/*
 Copyright 2026 Olivier Patry

 Permission is hereby granted, free of charge, to any person obtaining
 a copy of this software and associated documentation files (the "Software"),
 to deal in the Software without restriction, including without limitation
 the rights to use, copy, modify, merge, publish, distribute, sublicense,
 and/or sell copies of the Software, and to permit persons to whom the Software
 is furnished to do so, subject to the following conditions:

 The above copyright notice and this permission notice shall be included in
 all copies or substantial portions of the Software.

 THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY
 CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
 TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE
 OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package net.opatry.resume.data

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val MAX_LINES = 12

/** What Play answered since the app started, latest first, to read it on a phone without Logcat. */
class AppUpdateTrace(private val now: () -> String) {
    private val _lines = MutableStateFlow<List<String>>(emptyList())
    val lines: StateFlow<List<String>> = _lines.asStateFlow()

    fun add(line: String) {
        val timedLine = "${now()} $line"
        _lines.update { (listOf(timedLine) + it).take(MAX_LINES) }
    }
}

/** Records the raw answers of [manager] in [trace], and changes none of them. */
class TracedAppUpdateManager(
    private val manager: AppUpdateManager,
    private val trace: AppUpdateTrace,
) : AppUpdateManager by manager {
    override fun getAppUpdateInfo(): Task<AppUpdateInfo> = manager.appUpdateInfo.also { task ->
        task.addOnSuccessListener { trace.add(describe(it)) }
        task.addOnFailureListener { trace.add("check failed: $it") }
    }

    override fun startUpdateFlowForResult(
        info: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        options: AppUpdateOptions,
    ): Boolean = manager.startUpdateFlowForResult(info, launcher, options).also { started ->
        trace.add("start ${typeName(options.appUpdateType())}: ${if (started) "accepted" else "refused"}")
    }
}

private fun describe(info: AppUpdateInfo): String = listOf(
    "check: ${availabilityName(info.updateAvailability())}",
    "code ${info.availableVersionCode()}",
    "priority ${info.updatePriority()}",
    "install status ${info.installStatus()}",
    describeType(info, AppUpdateType.IMMEDIATE),
    describeType(info, AppUpdateType.FLEXIBLE),
).joinToString()

private fun describeType(info: AppUpdateInfo, type: Int): String {
    val options = AppUpdateOptions.defaultOptions(type)
    return if (info.isUpdateTypeAllowed(options)) {
        "${typeName(type)} allowed"
    } else {
        "${typeName(type)} not allowed ${info.getFailedUpdatePreconditions(options)}"
    }
}

private fun typeName(type: Int): String = if (type == AppUpdateType.IMMEDIATE) "immediate" else "flexible"

private fun availabilityName(availability: Int): String = when (availability) {
    UpdateAvailability.UPDATE_AVAILABLE -> "available"
    UpdateAvailability.UPDATE_NOT_AVAILABLE -> "not available"
    UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> "in progress"
    else -> "unknown ($availability)"
}
