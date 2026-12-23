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

package net.opatry.resume.presentation.credits

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import net.opatry.resume.data.CreditsSource
import net.opatry.resume.model.CreditGroup
import net.opatry.resume.model.OpenSourceLibrary
import net.opatry.resume.testing.MainDispatcherRule
import net.opatry.resume.testing.RecordingAppLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreditsViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val coil = OpenSourceLibrary(
        name = "Coil Compose",
        version = "3.3.0",
        provider = "Coil Contributors",
        website = "https://github.com/coil-kt/coil",
        licenses = listOf("Apache License 2.0"),
    )

    /** Answers once with [libraries], then fails the test if it is asked again. */
    private class OneTimeSource(private val libraries: List<OpenSourceLibrary>) : CreditsSource {
        var calls = 0
            private set

        override suspend fun load(): List<OpenSourceLibrary> {
            check(++calls == 1) { "the credits were read again" }
            return libraries
        }
    }

    private class FailingSource(private val failure: Exception) : CreditsSource {
        override suspend fun load(): List<OpenSourceLibrary> = throw failure
    }

    /** Fails the first read, then answers with [libraries]. */
    private class FlakySource(private val libraries: List<OpenSourceLibrary>) : CreditsSource {
        private var isFirstRead = true

        override suspend fun load(): List<OpenSourceLibrary> {
            if (isFirstRead) {
                isFirstRead = false
                throw IllegalStateException("corrupt blob")
            }
            return libraries
        }
    }

    @Test
    fun `given the credits are opened, when they load, then the libraries are ready`() = runTest {
        // Given
        val viewModel = CreditsViewModel(OneTimeSource(listOf(coil)), RecordingAppLogger())

        // When
        viewModel.loadCredits()
        advanceUntilIdle()

        // Then
        assertEquals(CreditsUiState.Ready(listOf(CreditGroup("Coil Contributors", listOf(coil)))), viewModel.uiState.value)
    }

    @Test
    fun `given the credits are ready, when they are opened again, then they are not read again`() = runTest {
        // Given
        val source = OneTimeSource(listOf(coil))
        val viewModel = CreditsViewModel(source, RecordingAppLogger())
        viewModel.loadCredits()
        advanceUntilIdle()

        // When
        viewModel.loadCredits()
        advanceUntilIdle()

        // Then
        assertEquals(1, source.calls)
    }

    @Test
    fun `given the credits cannot be read, when they load, then the error is logged and shown`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val viewModel = CreditsViewModel(FailingSource(IllegalStateException("corrupt blob")), logger)

        // When
        viewModel.loadCredits()
        advanceUntilIdle()

        // Then
        assertEquals(CreditsUiState.Error, viewModel.uiState.value)
        assertEquals("credits.load", logger.nonFatals.single().second)
    }

    @Test
    fun `given the credits could not be read, when they are opened again and read, then the libraries are ready`() = runTest {
        // Given
        val viewModel = CreditsViewModel(FlakySource(listOf(coil)), RecordingAppLogger())
        viewModel.loadCredits()
        advanceUntilIdle()

        // When
        viewModel.loadCredits()
        advanceUntilIdle()

        // Then
        assertEquals(CreditsUiState.Ready(listOf(CreditGroup("Coil Contributors", listOf(coil)))), viewModel.uiState.value)
    }

    @Test
    fun `given the credits are loading, when they are opened again, then they are not read again`() = runTest {
        // Given
        val source = OneTimeSource(listOf(coil))
        val viewModel = CreditsViewModel(source, RecordingAppLogger())
        viewModel.loadCredits()

        // When
        viewModel.loadCredits()
        advanceUntilIdle()

        // Then
        assertEquals(1, source.calls)
    }

    @Test
    fun `given the read is cancelled, when the credits load, then the cancellation is not logged as a failure`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val viewModel = CreditsViewModel(FailingSource(CancellationException("left the screen")), logger)

        // When
        viewModel.loadCredits()
        advanceUntilIdle()

        // Then
        assertEquals(CreditsUiState.Loading, viewModel.uiState.value)
        assertTrue(logger.nonFatals.isEmpty())
    }
}
