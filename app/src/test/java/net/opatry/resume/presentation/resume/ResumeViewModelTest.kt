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

import androidx.lifecycle.viewModelScope
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import net.opatry.resume.data.ConnectionMonitor
import net.opatry.resume.data.EnglishNoticeRepository
import net.opatry.resume.data.ResumeCache
import net.opatry.resume.data.ResumeRepository
import net.opatry.resume.data.OwnProjectUrl
import net.opatry.resume.data.ResumeSourceUrl
import net.opatry.resume.diagnostics.AnalyticsEvent
import net.opatry.resume.diagnostics.AnalyticsEvent.ResumeLoad
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.testing.FakePreferencesDataStore
import net.opatry.resume.testing.RecordingAnalytics
import net.opatry.resume.testing.MainDispatcherRule
import net.opatry.resume.testing.RESUME_JSON
import net.opatry.resume.testing.RecordingAppLogger
import net.opatry.resume.testing.clientAnswering
import net.opatry.resume.testing.clientWith
import net.opatry.json.resume.JsonResumeClient
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.UnknownHostException

class ResumeViewModelTest {

    private companion object {
        const val SOURCE_URL = "https://jsonresume.org/@opatry.json"
        const val SHOWN_AT = 1_000L
    }


    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val isOnline = MutableStateFlow(true)
    private val connection = ConnectionMonitor { isOnline }
    private val notices = EnglishNoticeRepository(FakePreferencesDataStore(), now = { SHOWN_AT })
    private val analytics = RecordingAnalytics()
    private val viewModels = mutableListOf<ResumeViewModel>()

    /** Runs before the rule resets Main: a load still running would otherwise resume without it, in another test. */
    @After
    fun tearDown() = viewModels.forEach { it.viewModelScope.cancel() }

    @Test
    fun `given the resume is not loaded yet, when the screen asks for it, then it shows loading until the resume arrives`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering(RESUME_JSON)

        // When
        viewModel.loadResume()

        // Then
        assertEquals(ResumeUiState.Loading, viewModel.uiState.value)

        awaitOutcome(viewModel)
        assertEquals("Ada Lovelace", (viewModel.uiState.value as ResumeUiState.Ready).resume.profile?.name)
    }

    @Test
    fun `given the source has no connection, when loading the resume, then the screen shows the network error`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) { throw UnknownHostException("jsonresume.org") }, RecordingAppLogger()),
        )

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(ResumeUiState.Error(ResumeFailure.Network), viewModel.uiState.value)
    }

    @Test
    fun `given the last load failed, when the user retries once the network is back, then the resume is shown`() = runTest(mainDispatcher.dispatcher) {
        // Given
        var online = false
        val viewModel = viewModelOf(
            repositoryWith(
                clientWith(mainDispatcher.dispatcher) {
                    if (!online) throw UnknownHostException("jsonresume.org")
                    respond(RESUME_JSON, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain"))
                },
                RecordingAppLogger(),
            ),
        )
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // When
        online = true
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals("Ada Lovelace", (viewModel.uiState.value as ResumeUiState.Ready).resume.profile?.name)
    }

    @Test
    fun `given the source answers HTTP 503, when loading the resume, then the screen keeps the status code`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering("down", HttpStatusCode.ServiceUnavailable)

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(ResumeUiState.Error(ResumeFailure.Server(503)), viewModel.uiState.value)
    }

    @Test
    fun `given the source answers an empty document, when loading the resume, then the screen shows the empty state`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering("{}")

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(ResumeUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `given the resume is already shown, when the screen asks for it again, then the source is not asked again`() = runTest(mainDispatcher.dispatcher) {
        // Given
        var requests = 0
        val viewModel = viewModelOf(
            repositoryWith(
                clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher) {
                    // Trip wire: a second request would fail the load and move the screen to an error state.
                    check(++requests == 1) { "the source was asked a second time" }
                },
                RecordingAppLogger(),
            ),
        )
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // When
        viewModel.loadResume()
        mainDispatcher.dispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(1, requests)
        assertEquals("Ada Lovelace", (viewModel.uiState.value as ResumeUiState.Ready).resume.profile?.name)
    }

    @Test
    fun `given the last load failed, when the user retries, then the error stays on screen and says it is retrying`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering("down", HttpStatusCode.ServiceUnavailable)
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // When
        viewModel.loadResume()

        // Then
        assertEquals(ResumeUiState.Error(ResumeFailure.Server(503), isRetrying = true), viewModel.uiState.value)

        awaitOutcome(viewModel)
        assertEquals(ResumeUiState.Error(ResumeFailure.Server(503), isRetrying = false), viewModel.uiState.value)
    }

    @Test
    fun `given a retry is running, when the user taps retry again, then the source is not asked a third time`() = runTest(mainDispatcher.dispatcher) {
        // Given
        var requests = 0
        val viewModel = viewModelOf(
            repositoryWith(
                clientWith(mainDispatcher.dispatcher) {
                    // Trip wire: a third request answers a resume, which would replace the error.
                    if (++requests > 2) {
                        respond(RESUME_JSON, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain"))
                    } else {
                        throw UnknownHostException("jsonresume.org")
                    }
                },
                RecordingAppLogger(),
            ),
        )
        viewModel.loadResume()
        awaitOutcome(viewModel)
        viewModel.loadResume()

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)
        mainDispatcher.dispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(ResumeUiState.Error(ResumeFailure.Network), viewModel.uiState.value)
    }

    @Test
    fun `given the resume failed to load offline, when the connection comes back, then the resume is shown without a tap`() = runTest(mainDispatcher.dispatcher) {
        // Given
        isOnline.value = false
        val viewModel = viewModelFollowingTheConnection()
        backgroundScope.launch { viewModel.retryWhenBackOnline() }
        viewModel.loadResume()
        assertEquals(ResumeUiState.Error(ResumeFailure.Network), awaitOutcome(viewModel))

        // When
        isOnline.value = true

        // Then
        val ready = viewModel.uiState.first { it is ResumeUiState.Ready } as ResumeUiState.Ready
        assertEquals("Ada Lovelace", ready.resume.profile?.name)
    }

    @Test
    fun `given the app was left on the network error, when it is opened again with a connection, then the resume is shown`() = runTest(mainDispatcher.dispatcher) {
        // Given
        isOnline.value = false
        val viewModel = viewModelFollowingTheConnection()
        viewModel.loadResume()
        awaitOutcome(viewModel)
        isOnline.value = true

        // When
        backgroundScope.launch { viewModel.retryWhenBackOnline() }

        // Then
        val ready = viewModel.uiState.first { it is ResumeUiState.Ready } as ResumeUiState.Ready
        assertEquals("Ada Lovelace", ready.resume.profile?.name)
    }

    @Test
    fun `given a load is still failing, when the connection comes back meanwhile, then the resume is loaded after it fails`() = runTest(mainDispatcher.dispatcher) {
        // Given
        isOnline.value = false
        val firstAnswer = CompletableDeferred<Unit>()
        var requests = 0
        val viewModel = viewModelOf(
            repositoryWith(
                clientWith(mainDispatcher.dispatcher) {
                    if (++requests == 1) {
                        firstAnswer.await()
                        throw UnknownHostException("jsonresume.org")
                    }
                    respond(RESUME_JSON, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain"))
                },
                RecordingAppLogger(),
            ),
        )
        backgroundScope.launch { viewModel.retryWhenBackOnline() }
        viewModel.loadResume()
        mainDispatcher.dispatcher.scheduler.runCurrent()

        // When
        isOnline.value = true
        mainDispatcher.dispatcher.scheduler.runCurrent()
        firstAnswer.complete(Unit)

        // Then
        val ready = viewModel.uiState.first { it is ResumeUiState.Ready } as ResumeUiState.Ready
        assertEquals("Ada Lovelace", ready.resume.profile?.name)
    }

    @Test
    fun `given the source is down, when the connection drops and comes back, then the server error stays`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering("down", HttpStatusCode.ServiceUnavailable)
        backgroundScope.launch { viewModel.retryWhenBackOnline() }
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // When
        isOnline.value = false
        mainDispatcher.dispatcher.scheduler.runCurrent()
        isOnline.value = true
        mainDispatcher.dispatcher.scheduler.runCurrent()

        // Then: a new load would show as retrying at once
        assertEquals(ResumeUiState.Error(ResumeFailure.Server(503), isRetrying = false), viewModel.uiState.value)
    }

    @Test
    fun `given the connection never dropped, when the source cannot be reached, then it is not asked in a loop`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) { throw UnknownHostException("jsonresume.org") }, RecordingAppLogger()),
        )
        backgroundScope.launch { viewModel.retryWhenBackOnline() }

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)
        mainDispatcher.dispatcher.scheduler.runCurrent()

        // Then: a new load would show as retrying at once
        assertEquals(ResumeUiState.Error(ResumeFailure.Network, isRetrying = false), viewModel.uiState.value)
    }

    @Test
    fun `given a resume was saved by an earlier start, when the screen asks for it, then the saved resume is shown before the refresh answers`() = runTest(mainDispatcher.dispatcher) {
        // Given
        repositoryWith(clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher)).refresh()
        val answer = CompletableDeferred<Unit>()
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) {
                answer.await()
                respond(RESUME_JSON.replace("Ada Lovelace", "Ada Byron"), HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain"))
            }),
        )

        // When
        viewModel.loadResume()

        // Then
        val shown = viewModel.uiState.first { it is ResumeUiState.Ready } as ResumeUiState.Ready
        assertEquals("Ada Lovelace", shown.resume.profile?.name)
        assertEquals(false, shown.isStale)

        answer.complete(Unit)
        val refreshed = viewModel.uiState.first { it is ResumeUiState.Ready && it.resume.profile?.name == "Ada Byron" }
        assertEquals(false, (refreshed as ResumeUiState.Ready).isStale)
    }

    @Test
    fun `given a saved resume is shown, when the refresh fails, then the resume stays on screen and is marked as not up to date`() = runTest(mainDispatcher.dispatcher) {
        // Given
        repositoryWith(clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher)).refresh()
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) { throw UnknownHostException("jsonresume.org") }),
        )

        // When
        viewModel.loadResume()

        // Then
        val stale = viewModel.uiState.first { it is ResumeUiState.Ready && it.isStale } as ResumeUiState.Ready
        assertEquals("Ada Lovelace", stale.resume.profile?.name)
    }

    @Test
    fun `given a saved resume is shown, when the source answers with an error, then the resume is marked as not up to date because of that error`() = runTest(mainDispatcher.dispatcher) {
        // Given
        repositoryWith(clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher)).refresh()
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) { respond("", HttpStatusCode.ServiceUnavailable) }),
        )

        // When
        viewModel.loadResume()

        // Then
        val stale = viewModel.uiState.first { it is ResumeUiState.Ready && it.isStale } as ResumeUiState.Ready
        assertEquals(ResumeFailure.Server(503), stale.staleFailure)
    }

    @Test
    fun `given a saved resume is marked as not up to date, when the connection comes back, then it is refreshed and no longer stale`() = runTest(mainDispatcher.dispatcher) {
        // Given
        repositoryWith(clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher)).refresh()
        isOnline.value = false
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) {
                if (!isOnline.value) throw UnknownHostException("jsonresume.org")
                respond(RESUME_JSON.replace("Ada Lovelace", "Ada Byron"), HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain"))
            }),
        )
        backgroundScope.launch { viewModel.retryWhenBackOnline() }
        viewModel.loadResume()
        viewModel.uiState.first { it is ResumeUiState.Ready && it.isStale }

        // When
        isOnline.value = true

        // Then
        val fresh = viewModel.uiState.first { it is ResumeUiState.Ready && !it.isStale } as ResumeUiState.Ready
        assertEquals("Ada Byron", fresh.resume.profile?.name)
    }

    @Test
    fun `given the resume is still loading, when the screen asks again, then the source is not asked again`() = runTest(mainDispatcher.dispatcher) {
        // Given
        var requests = 0
        val viewModel = viewModelOf(
            repositoryWith(
                clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher) {
                    // Trip wire: a second request would start a second load.
                    check(++requests == 1) { "the source was asked a second time" }
                },
            ),
        )
        viewModel.loadResume()

        // When
        viewModel.loadResume()

        // Then
        assertEquals(ResumeUiState.Loading, viewModel.uiState.value)
        mainDispatcher.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, requests)
        assertEquals("Ada Lovelace", (viewModel.uiState.value as ResumeUiState.Ready).resume.profile?.name)
    }

    @Test
    fun `given the source answered an empty document, when the screen asks again, then the source is not asked again`() = runTest(mainDispatcher.dispatcher) {
        // Given
        var requests = 0
        val viewModel = viewModelOf(
            repositoryWith(
                clientAnswering("{}", dispatcher = mainDispatcher.dispatcher) {
                    // Trip wire: a second request would replace the empty state.
                    check(++requests == 1) { "the source was asked a second time" }
                },
            ),
        )
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // When
        viewModel.loadResume()
        mainDispatcher.dispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(1, requests)
        assertEquals(ResumeUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `given the saved resume is up to date, when the connection drops and comes back, then the source is not asked again`() = runTest(mainDispatcher.dispatcher) {
        // Given
        repositoryWith(clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher)).refresh()
        var requests = 0
        val revalidationAsked = CompletableDeferred<Unit>()
        val viewModel = viewModelOf(
            repositoryWith(
                clientAnswering(RESUME_JSON, dispatcher = mainDispatcher.dispatcher) {
                    requests++
                    revalidationAsked.complete(Unit)
                    // Trip wire: a refresh of an up-to-date resume is not wanted.
                    check(requests == 1) { "the source was asked a second time" }
                },
            ),
        )
        backgroundScope.launch { viewModel.retryWhenBackOnline() }
        viewModel.loadResume()
        viewModel.uiState.first { it is ResumeUiState.Ready }
        // The saved copy is revalidated once, in the background: wait for that request before the connection drops.
        revalidationAsked.await()

        // When
        isOnline.value = false
        mainDispatcher.dispatcher.scheduler.runCurrent()
        isOnline.value = true
        mainDispatcher.dispatcher.scheduler.runCurrent()

        // Then: a refresh would have run by now
        assertEquals(1, requests)
        assertEquals(false, (viewModel.uiState.value as ResumeUiState.Ready).isStale)
    }

    @Test
    fun `given the app is in english and the notice was never shown, when the screen opens, then the notice appears after one and a half seconds and nothing is saved yet`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering(RESUME_JSON)

        // When
        viewModel.loadEnglishNotice(isEnglish = true)
        advanceTimeBy(1_499)

        // Then
        assertFalse(viewModel.isEnglishNoticeShown.value)
        advanceTimeBy(1)
        advanceUntilIdle()
        assertTrue(viewModel.isEnglishNoticeShown.value)
        assertEquals(null, notices.shownAt())
    }

    @Test
    fun `given a second wait for the notice begins before the first one is answered, when the notice is answered, then it does not come back`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering(RESUME_JSON)
        viewModel.loadEnglishNotice(isEnglish = true)
        advanceTimeBy(1_000)
        viewModel.loadEnglishNotice(isEnglish = true)
        advanceTimeBy(500)
        runCurrent()
        assertTrue(viewModel.isEnglishNoticeShown.value)

        // When
        viewModel.dismissEnglishNotice()
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.isEnglishNoticeShown.value)
    }

    @Test
    fun `given the notice was shown before, when the screen opens again, then it is not shown again`() = runTest(mainDispatcher.dispatcher) {
        // Given
        notices.markShown()
        val viewModel = viewModelAnswering(RESUME_JSON)

        // When
        viewModel.loadEnglishNotice(isEnglish = true)
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.isEnglishNoticeShown.value)
        assertEquals(SHOWN_AT, notices.shownAt())
    }

    @Test
    fun `given the app is not in english, when the screen opens, then no notice is shown and none is saved`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering(RESUME_JSON)

        // When
        viewModel.loadEnglishNotice(isEnglish = false)
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.isEnglishNoticeShown.value)
        assertEquals(null, notices.shownAt())
    }

    @Test
    fun `given the notice is on screen, when the reader answers it, then it goes away and its time is saved`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering(RESUME_JSON)
        viewModel.loadEnglishNotice(isEnglish = true)
        advanceUntilIdle()

        // When
        viewModel.dismissEnglishNotice()
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.isEnglishNoticeShown.value)
        assertEquals(SHOWN_AT, notices.shownAt())
    }

    @Test
    fun `given the source answers with the resume, when it loads, then the load is measured as updated`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering(RESUME_JSON)

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Updated)), analytics.loads())
    }

    @Test
    fun `given the source is unreachable, when it loads, then the load is measured as an error for the network`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) { throw UnknownHostException("jsonresume.org") }),
        )

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Error, ResumeLoad.Reason.Network)), analytics.loads())
    }

    @Test
    fun `given the source answers with something else, when it loads, then the load is measured as an error for an unreadable resume`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering("this is not a resume")

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Error, ResumeLoad.Reason.Unreadable)), analytics.loads())
    }

    @Test
    fun `given a saved resume and no connection, when the refresh fails, then the load is measured as stale for the network`() = runTest(mainDispatcher.dispatcher) {
        // Given
        viewModelAnswering(RESUME_JSON).apply {
            loadResume()
            awaitOutcome(this)
        }
        analytics.events.clear()
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) { throw UnknownHostException("jsonresume.org") }),
        )

        // When
        viewModel.loadResume()
        viewModel.uiState.first { it is ResumeUiState.Ready && it.isStale }

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Stale, ResumeLoad.Reason.Network)), analytics.loads())
    }

    @Test
    fun `given the source answers with no resume, when it loads, then the load is measured as empty`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering("{}")

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Empty)), analytics.loads())
    }

    @Test
    fun `given the source answers with a server error, when it loads, then the load is measured as an error for the server`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelAnswering("", HttpStatusCode.InternalServerError)

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Error, ResumeLoad.Reason.Server)), analytics.loads())
    }

    @Test
    fun `given the source fails in an unforeseen way, when it loads, then the load is measured as an unexpected error`() = runTest(mainDispatcher.dispatcher) {
        // Given
        val viewModel = viewModelOf(
            repositoryWith(clientWith(mainDispatcher.dispatcher) { throw IllegalStateException("boom") }),
        )

        // When
        viewModel.loadResume()
        awaitOutcome(viewModel)

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Error, ResumeLoad.Reason.Unexpected)), analytics.loads())
    }

    @Test
    fun `given a saved resume, when the refresh answers with no resume, then the load is measured as stale for an unreadable one`() = runTest(mainDispatcher.dispatcher) {
        // Given
        viewModelAnswering(RESUME_JSON).apply {
            loadResume()
            awaitOutcome(this)
        }
        analytics.events.clear()
        val viewModel = viewModelAnswering("{}")

        // When
        viewModel.loadResume()
        viewModel.uiState.first { it is ResumeUiState.Ready && it.isStale }

        // Then
        assertEquals(listOf(loaded(ResumeLoad.Result.Stale, ResumeLoad.Reason.Unreadable)), analytics.loads())
    }

    private fun viewModelOf(repository: ResumeRepository) =
        ResumeViewModel(repository, connection, notices, analytics).also { viewModels += it }

    private fun viewModelFollowingTheConnection() = viewModelOf(
        repositoryWith(
            clientWith(mainDispatcher.dispatcher) {
                if (!isOnline.value) throw UnknownHostException("jsonresume.org")
                respond(RESUME_JSON, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain"))
            },
            RecordingAppLogger(),
        ),
    )

    /** Waits for the load to end, and leaves what comes after it to the test. */
    private suspend fun awaitOutcome(viewModel: ResumeViewModel): ResumeUiState = viewModel.uiState.first {
        it !is ResumeUiState.Loading && !(it is ResumeUiState.Error && it.isRetrying)
    }

    private fun loaded(result: ResumeLoad.Result, reason: ResumeLoad.Reason? = null): AnalyticsEvent =
        AnalyticsEvent.ResumeLoad(result, reason)

    private fun RecordingAnalytics.loads(): List<AnalyticsEvent> = events

    private fun repositoryWith(client: JsonResumeClient, logger: AppLogger = RecordingAppLogger()) =
        ResumeRepository(client, ResumeSourceUrl(SOURCE_URL), OwnProjectUrl("https://source.test/own-project"), ResumeCache(File(folder.root, "resume.json"), mainDispatcher.dispatcher), logger)

    private fun viewModelAnswering(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = viewModelOf(repositoryWith(clientAnswering(body, status, mainDispatcher.dispatcher)))
}
