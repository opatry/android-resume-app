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
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.suspendCancellableCoroutine
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.model.AppUpdateKind
import net.opatry.resume.model.AppUpdateReport
import net.opatry.resume.model.AppUpdateStatus
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Reduces the values Play reports about an install to where the update stands. */
internal fun appUpdateStatus(availability: Int, installStatus: Int): AppUpdateStatus = when {
    installStatus == InstallStatus.DOWNLOADED -> AppUpdateStatus.Downloaded
    availability == UpdateAvailability.UPDATE_AVAILABLE -> AppUpdateStatus.Available
    availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> AppUpdateStatus.InProgress
    else -> AppUpdateStatus.None
}

/** The Play edge of the in-app update. Only this class talks to the Play update API. */
class PlayAppUpdates(private val manager: AppUpdateManager, private val logger: AppLogger) : AppUpdates {
    private var latest: AppUpdateInfo? = null

    override suspend fun check(): AppUpdateReport {
        val info = manager.appUpdateInfo.awaitResult()
        latest = info
        return AppUpdateReport(
            status = appUpdateStatus(info.updateAvailability(), info.installStatus()),
            priority = info.updatePriority(),
            versionCode = info.availableVersionCode(),
            allowedKinds = buildSet {
                if (info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) add(AppUpdateKind.Flexible)
                if (info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) add(AppUpdateKind.Immediate)
            },
        )
    }

    /** Starts Play's own flow for [kind], its result is delivered to [launcher]. A refused start is logged. */
    override fun start(kind: AppUpdateKind, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val info = checkNotNull(latest) { "The update flow starts only after a check" }
        val type = when (kind) {
            AppUpdateKind.None -> error("Only an update that is offered can be started")
            AppUpdateKind.Flexible -> AppUpdateType.FLEXIBLE
            AppUpdateKind.Immediate -> AppUpdateType.IMMEDIATE
        }
        val started = manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.defaultOptions(type))
        if (!started) {
            logger.event("app_update_refused", mapOf("kind" to kind.name))
        }
    }

    /** Restarts into the downloaded update. A refused restart is logged: the user is otherwise left with nothing. */
    override fun complete() {
        manager.completeUpdate().addOnFailureListener { logger.nonFatal(it, "app_update.complete") }
    }

    override fun listenForDownloads(onDownloaded: () -> Unit): () -> Unit {
        val listener = InstallStateUpdatedListener { state ->
            if (state.installStatus() == InstallStatus.DOWNLOADED) onDownloaded()
        }
        manager.registerListener(listener)
        return { manager.unregisterListener(listener) }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { continuation.resume(it) }
    addOnFailureListener { continuation.resumeWithException(it) }
}
