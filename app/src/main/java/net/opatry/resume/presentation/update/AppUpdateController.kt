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

package net.opatry.resume.presentation.update

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import net.opatry.resume.data.AppUpdates
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.model.AppUpdateKind
import net.opatry.resume.model.AppUpdateReport
import net.opatry.resume.model.AppUpdateStatus
import net.opatry.resume.model.appUpdateKindFor

/** What the app shows about an update right now. */
sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState

    /** An update to start with Play's flow. The UI starts it with [AppUpdateController.startOffer]. */
    data class Offer(val kind: AppUpdateKind, val versionCode: Int) : AppUpdateUiState

    /** A flexible update downloaded in the background, waiting for the user to restart. */
    data object Downloaded : AppUpdateUiState
}

/**
 * Turns Play's report into what the app shows. A failed check is logged and leaves the state as it was: an update that
 * could not be checked never interrupts the resume.
 */
class AppUpdateController(private val updates: AppUpdates, private val logger: AppLogger) {
    private val _state = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

    // Versions already offered in this process. Play reports an update until it is installed, so every resume would
    // offer it again: an offer, or a dismissal, is kept for the process instead.
    private val handledVersions = mutableSetOf<Int>()

    // Play does not say which kind of update is in progress, and only an immediate one has a flow to go back to.
    private var startedKind = AppUpdateKind.None

    private var isCheckFailureReported = false

    suspend fun checkForUpdate() {
        val report = try {
            updates.check()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            logFailedCheck(error)
            return
        }
        _state.value = updateStateFor(report, handled = report.versionCode in handledVersions, startedKind = startedKind)
    }

    /** Starts the pending offer, which is then not made again for this version. Does nothing without an offer. */
    fun startOffer(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val offer = _state.value as? AppUpdateUiState.Offer ?: return
        handledVersions += offer.versionCode
        startedKind = offer.kind
        _state.value = AppUpdateUiState.Idle
        updates.start(offer.kind, launcher)
    }

    /** Follows the download of a flexible update. Returns the call that stops it. */
    fun listenForDownloads(): () -> Unit = updates.listenForDownloads { _state.value = AppUpdateUiState.Downloaded }

    fun restartToUpdate() {
        updates.complete()
    }

    // An install that Play does not own, or a device offline, fails at every resume: one error report is enough.
    private fun logFailedCheck(error: Exception) {
        if (isCheckFailureReported) {
            logger.event("app_update_check_failed", mapOf("error" to error::class.java.simpleName))
        } else {
            isCheckFailureReported = true
            logger.nonFatal(error, "app_update.check")
        }
    }
}

internal fun updateStateFor(
    report: AppUpdateReport,
    handled: Boolean,
    startedKind: AppUpdateKind,
): AppUpdateUiState = when (report.status) {
    AppUpdateStatus.None -> AppUpdateUiState.Idle
    AppUpdateStatus.Downloaded -> AppUpdateUiState.Downloaded
    AppUpdateStatus.Available -> when (val kind = appUpdateKindFor(report.priority, report.allowedKinds)) {
        AppUpdateKind.None -> AppUpdateUiState.Idle
        AppUpdateKind.Flexible, AppUpdateKind.Immediate ->
            if (handled) AppUpdateUiState.Idle else AppUpdateUiState.Offer(kind, report.versionCode)
    }
    // The user accepted this update, then left it before the end: Play expects the app to go back to its flow.
    AppUpdateStatus.InProgress -> when (startedKind) {
        AppUpdateKind.None, AppUpdateKind.Flexible -> AppUpdateUiState.Idle
        AppUpdateKind.Immediate -> AppUpdateUiState.Offer(startedKind, report.versionCode)
    }
}
