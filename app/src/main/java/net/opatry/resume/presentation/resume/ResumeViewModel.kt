/*
 Copyright 2024 Olivier Patry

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


package net.opatry.resume.presentation.resume

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.opatry.resume.data.ConnectionMonitor
import net.opatry.resume.data.EnglishNoticeRepository
import net.opatry.resume.data.ResumeRepository
import net.opatry.resume.diagnostics.Analytics
import net.opatry.resume.diagnostics.AnalyticsEvent
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.model.ResumeRefresh

class ResumeViewModel(
    private val repository: ResumeRepository,
    private val connection: ConnectionMonitor,
    private val notices: EnglishNoticeRepository,
    private val analytics: Analytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ResumeUiState>(ResumeUiState.Idle)
    val uiState: StateFlow<ResumeUiState> = _uiState.asStateFlow()

    private val _isEnglishNoticeShown = MutableStateFlow(false)

    /** True while the notice for English readers is on screen. */
    val isEnglishNoticeShown: StateFlow<Boolean> = _isEnglishNoticeShown.asStateFlow()

    /**
     * Shows the notice for English readers, once, a few seconds after the profile opens. The resume is in French
     * only, so a reader of another language never gets it, and nothing is saved for them.
     */
    fun loadEnglishNotice(isEnglish: Boolean) {
        if (!isEnglish) return
        viewModelScope.launch {
            if (!notices.isDue()) return@launch
            delay(ENGLISH_NOTICE_DELAY_MS)
            // A wait begun before an answer must not bring the notice back after it.
            if (notices.isDue()) _isEnglishNoticeShown.value = true
        }
    }

    /** Any answer, back and a tap outside included, counts as seen: it is saved and never shown again. */
    fun dismissEnglishNotice() {
        _isEnglishNoticeShown.value = false
        viewModelScope.launch { notices.markShown() }
    }

    /** True from the moment a refresh starts until it has settled, so a connection coming back waits for it. */
    private val isRefreshing = MutableStateFlow(false)

    /**
     * Shows the saved resume at once when there is one, and refreshes it. Without one, the screen shows loading
     * until the refresh answers. A failed load is retried; a resume already shown is left to the connection.
     */
    fun loadResume() {
        when (val current = _uiState.value) {
            ResumeUiState.Idle -> {
                _uiState.update { ResumeUiState.Loading }
                startRefresh(showSavedFirst = true)
            }

            is ResumeUiState.Error -> if (!current.isRetrying) {
                _uiState.update { current.copy(isRetrying = true) }
                startRefresh()
            }

            ResumeUiState.Loading, ResumeUiState.Empty, is ResumeUiState.Ready -> Unit
        }
    }

    /**
     * Refreshes again each time the connection comes back after a refresh that failed for want of one, and when a
     * saved resume is shown as not up to date. It suspends for as long as it watches the connection.
     */
    suspend fun retryWhenBackOnline() {
        var wasOffline = _uiState.value == Offline
        connection.isOnline().collectLatest { isOnline ->
            if (!isOnline) {
                wasOffline = true
            } else if (wasOffline) {
                wasOffline = false
                // A refresh begun without a connection may still be failing.
                isRefreshing.first { !it }
                val settled = _uiState.value
                if (settled == Offline) {
                    _uiState.update { Offline.copy(isRetrying = true) }
                    startRefresh()
                } else if (settled is ResumeUiState.Ready && settled.isStale) {
                    startRefresh()
                }
            }
        }
    }

    private fun startRefresh(showSavedFirst: Boolean = false) {
        isRefreshing.value = true
        viewModelScope.launch {
            try {
                if (showSavedFirst) {
                    repository.savedResume()?.let { saved -> _uiState.update { ResumeUiState.Ready(saved) } }
                }
                refresh()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    private suspend fun refresh() {
        val shown = _uiState.value
        val result = repository.refresh()
        val next = when (result) {
            is ResumeRefresh.Updated -> ResumeUiState.Ready(result.resume)
            // An answer without a resume is read as an unreadable one, for the saved copy's sake.
            ResumeRefresh.Empty -> keepingSavedOr(ResumeFailure.Unreadable, ResumeUiState.Empty)
            is ResumeRefresh.Failed -> keepingSavedOr(result.failure, ResumeUiState.Error(result.failure))
        }
        _uiState.update { next }
        analytics.track(result.loadEvent(isShowingSaved = shown is ResumeUiState.Ready))
    }

    /** A refresh that fails or answers nothing keeps the saved resume on screen, marked as not up to date and why. */
    private fun keepingSavedOr(failure: ResumeFailure, otherwise: ResumeUiState): ResumeUiState {
        val shown = _uiState.value
        return if (shown is ResumeUiState.Ready) shown.copy(staleFailure = failure) else otherwise
    }
}

private val Offline = ResumeUiState.Error(ResumeFailure.Network)

/** How a refresh that has just settled went, as the analytics plan reports it. */
private fun ResumeRefresh.loadEvent(isShowingSaved: Boolean): AnalyticsEvent.ResumeLoad = when (this) {
    is ResumeRefresh.Updated -> AnalyticsEvent.ResumeLoad(AnalyticsEvent.ResumeLoad.Result.Updated)
    ResumeRefresh.Empty -> if (isShowingSaved) {
        AnalyticsEvent.ResumeLoad(AnalyticsEvent.ResumeLoad.Result.Stale, AnalyticsEvent.ResumeLoad.Reason.Unreadable)
    } else {
        AnalyticsEvent.ResumeLoad(AnalyticsEvent.ResumeLoad.Result.Empty)
    }

    is ResumeRefresh.Failed -> if (isShowingSaved) {
        AnalyticsEvent.ResumeLoad(AnalyticsEvent.ResumeLoad.Result.Stale, failure.reason())
    } else {
        AnalyticsEvent.ResumeLoad(AnalyticsEvent.ResumeLoad.Result.Error, failure.reason())
    }
}

private fun ResumeFailure.reason(): AnalyticsEvent.ResumeLoad.Reason = when (this) {
    ResumeFailure.Network -> AnalyticsEvent.ResumeLoad.Reason.Network
    is ResumeFailure.Server -> AnalyticsEvent.ResumeLoad.Reason.Server
    ResumeFailure.Unreadable -> AnalyticsEvent.ResumeLoad.Reason.Unreadable
    ResumeFailure.Unexpected -> AnalyticsEvent.ResumeLoad.Reason.Unexpected
}

private const val ENGLISH_NOTICE_DELAY_MS = 1_500L
