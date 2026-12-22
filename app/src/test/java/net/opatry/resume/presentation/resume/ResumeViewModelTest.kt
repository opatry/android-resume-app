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

import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.opatry.resume.data.ResumeRepository
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.testing.MainDispatcherRule
import net.opatry.resume.testing.RESUME_JSON
import net.opatry.resume.testing.RecordingAppLogger
import net.opatry.resume.testing.clientAnswering
import net.opatry.resume.testing.clientWith
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.net.UnknownHostException

class ResumeViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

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
        val viewModel = ResumeViewModel(
            ResumeRepository(clientWith { throw UnknownHostException("gist.githubusercontent.com") }, RecordingAppLogger()),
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
        val viewModel = ResumeViewModel(
            ResumeRepository(
                clientWith {
                    if (!online) throw UnknownHostException("gist.githubusercontent.com")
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
        val viewModel = ResumeViewModel(
            ResumeRepository(
                clientAnswering(RESUME_JSON) {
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

        // Then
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
        val viewModel = ResumeViewModel(
            ResumeRepository(
                clientWith {
                    // Trip wire: a third request answers a resume, which would replace the error.
                    if (++requests > 2) {
                        respond(RESUME_JSON, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain"))
                    } else {
                        throw UnknownHostException("gist.githubusercontent.com")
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

    /** Ktor answers on its own dispatcher, so the test waits for the load to end instead of advancing a clock. */
    private suspend fun awaitOutcome(viewModel: ResumeViewModel): ResumeUiState = viewModel.uiState.first {
        it !is ResumeUiState.Loading && !(it is ResumeUiState.Error && it.isRetrying)
    }

    private fun viewModelAnswering(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = ResumeViewModel(ResumeRepository(clientAnswering(body, status), RecordingAppLogger()))
}
