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
import kotlinx.coroutines.test.runTest
import net.opatry.resume.model.AppUpdateKind
import net.opatry.resume.model.AppUpdateReport
import net.opatry.resume.testing.RecordingAppLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AppUpdateControllerTest {

    @Test
    fun `given a hotfix is available, when the update is checked, then the app offers it immediately`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 5, versionCode = 42) },
            logger = RecordingAppLogger(),
        )

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Offer(AppUpdateKind.Immediate, 42), controller.state.value)
    }

    @Test
    fun `given a bugfix is available, when the update is checked, then the app offers it flexibly`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 3, versionCode = 42) },
            logger = RecordingAppLogger(),
        )

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Offer(AppUpdateKind.Flexible, 42), controller.state.value)
    }

    @Test
    fun `given an update with no priority, when the update is checked, then nothing is offered`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 0, versionCode = 42) },
            logger = RecordingAppLogger(),
        )

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given the store has no update, when the update is checked, then nothing is offered`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = false, isDownloaded = false, priority = 5, versionCode = 42) },
            logger = RecordingAppLogger(),
        )

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given a flexible update has downloaded, when the update is checked, then the app waits for a restart`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = true, priority = 3, versionCode = 42) },
            logger = RecordingAppLogger(),
        )

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Downloaded, controller.state.value)
    }

    @Test
    fun `given an offer is pending, when the UI takes it, then it is no longer pending`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 1, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()

        // When
        controller.offerTaken()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given a download is waiting for a restart, when the UI takes an offer, then the download stays waiting`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = true, priority = 3, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()

        // When
        controller.offerTaken()

        // Then
        assertEquals(AppUpdateUiState.Downloaded, controller.state.value)
    }

    @Test
    fun `given a flexible update finishes downloading in the foreground, when it is reported, then the app waits for a restart`() {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = false, isDownloaded = false, priority = 0, versionCode = 42) },
            logger = RecordingAppLogger(),
        )

        // When
        controller.onDownloaded()

        // Then
        assertEquals(AppUpdateUiState.Downloaded, controller.state.value)
    }

    @Test
    fun `given the store cannot be reached, when the update is checked, then the failure is logged and nothing is offered`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val controller = AppUpdateController(
            check = { throw IOException("offline") },
            logger = logger,
        )

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
        assertEquals(listOf("app_update.check"), logger.nonFatals.map { it.second })
    }

    @Test
    fun `given the check is cancelled, when the update is checked, then the cancellation goes on to the caller`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val controller = AppUpdateController(
            check = { throw CancellationException("left the screen") },
            logger = logger,
        )

        // When
        val failure = runCatching { controller.checkForUpdate() }.exceptionOrNull()

        // Then
        assertTrue(failure is CancellationException)
        assertTrue(logger.nonFatals.isEmpty())
    }

    @Test
    fun `given an offer was started, when the update is checked again for the same version, then it is not offered again`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 3, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()
        controller.offerTaken()

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given the user dismissed an immediate offer, when the update is checked again, then it is not offered again`() = runTest {
        // Given
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 5, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()
        controller.offerTaken()

        // When
        controller.checkForUpdate()
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given an offer was made for one version, when a newer version is available, then it is offered`() = runTest {
        // Given
        var versionCode = 42
        val controller = AppUpdateController(
            check = { AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 3, versionCode = versionCode) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()
        controller.offerTaken()
        versionCode = 43

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Offer(AppUpdateKind.Flexible, 43), controller.state.value)
    }
}
