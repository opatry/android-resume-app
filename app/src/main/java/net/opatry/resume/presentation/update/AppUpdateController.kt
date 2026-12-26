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

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.model.AppUpdateKind
import net.opatry.resume.model.AppUpdateReport
import net.opatry.resume.model.appUpdateKindFor

/** What the app shows about an update right now. */
sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState

    /** An update to start with Play's flow. The UI starts it, then calls [AppUpdateController.offerTaken]. */
    data class Offer(val kind: AppUpdateKind, val versionCode: Int) : AppUpdateUiState

    /** A flexible update downloaded in the background, waiting for the user to restart. */
    data object Downloaded : AppUpdateUiState
}

/** Asks Play for the update of this install. The Play edge implements it; tests pass a fake. */
fun interface AppUpdateCheck {
    suspend fun check(): AppUpdateReport
}

/**
 * Turns Play's report into what the app shows. A failed check is logged and leaves the state as it was: an update that
 * could not be checked never interrupts the resume.
 */
class AppUpdateController(private val check: AppUpdateCheck, private val logger: AppLogger) {
    private val _state = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

    // Versions already offered in this process. Play reports an update until it is installed, so every resume would
    // offer it again: an offer, or a dismissal, is kept for the process instead.
    private val handledVersions = mutableSetOf<Int>()

    suspend fun checkForUpdate() {
        val report = try {
            check.check()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            logger.nonFatal(error, "app_update.check")
            return
        }
        _state.value = updateStateFor(report, handled = report.versionCode in handledVersions)
    }

    /** The UI has started the offer: it is no longer pending, and it is not offered again for this version. */
    fun offerTaken() {
        _state.update {
            if (it is AppUpdateUiState.Offer) {
                handledVersions += it.versionCode
                AppUpdateUiState.Idle
            } else {
                it
            }
        }
    }

    fun onDownloaded() {
        _state.value = AppUpdateUiState.Downloaded
    }
}

internal fun updateStateFor(report: AppUpdateReport, handled: Boolean): AppUpdateUiState = when {
    report.isDownloaded -> AppUpdateUiState.Downloaded
    !report.isAvailable || handled -> AppUpdateUiState.Idle
    else -> when (val kind = appUpdateKindFor(report.priority)) {
        AppUpdateKind.None -> AppUpdateUiState.Idle
        AppUpdateKind.Flexible, AppUpdateKind.Immediate -> AppUpdateUiState.Offer(kind, report.versionCode)
    }
}
