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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityOptionsCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import net.opatry.resume.data.AppUpdates
import net.opatry.resume.model.AppUpdateKind
import net.opatry.resume.model.AppUpdateReport
import net.opatry.resume.model.AppUpdateStatus
import net.opatry.resume.testing.RecordingAppLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AppUpdateControllerTest {

    @Test
    fun `given a hotfix is available, when the update is checked, then the app offers it immediately`() = runTest {
        // Given
        val controller = AppUpdateController(
            updates = FakeAppUpdates { report(priority = 5, versionCode = 42) },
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
            updates = FakeAppUpdates { report(priority = 3, versionCode = 42) },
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
            updates = FakeAppUpdates { report(priority = 0, versionCode = 42) },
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
            updates = FakeAppUpdates { report(status = AppUpdateStatus.None, priority = 5, versionCode = 42) },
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
            updates = FakeAppUpdates { report(status = AppUpdateStatus.Downloaded, priority = 3, versionCode = 42) },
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
            updates = FakeAppUpdates { report(priority = 1, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()

        // When
        controller.startOffer(NoLauncher)

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given a download is waiting for a restart, when the UI takes an offer, then the download stays waiting`() = runTest {
        // Given
        val controller = AppUpdateController(
            updates = FakeAppUpdates { report(status = AppUpdateStatus.Downloaded, priority = 3, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()

        // When
        controller.startOffer(NoLauncher)

        // Then
        assertEquals(AppUpdateUiState.Downloaded, controller.state.value)
    }

    @Test
    fun `given the app follows a download, when it finishes, then the app waits for a restart until it stops following`() {
        // Given
        val updates = FakeAppUpdates { report(status = AppUpdateStatus.None, priority = 0) }
        val controller = AppUpdateController(updates, RecordingAppLogger())
        val stopListening = controller.listenForDownloads()

        // When
        updates.finishDownload()

        // Then
        assertEquals(AppUpdateUiState.Downloaded, controller.state.value)
        stopListening()
        assertFalse(updates.isListenedTo)
    }

    @Test
    fun `given a download is waiting, when the user restarts, then the update is completed`() = runTest {
        // Given
        val updates = FakeAppUpdates { report(status = AppUpdateStatus.Downloaded, priority = 3) }
        val controller = AppUpdateController(updates, RecordingAppLogger())
        controller.checkForUpdate()

        // When
        controller.restartToUpdate()

        // Then
        assertTrue(updates.isCompleted)
    }

    @Test
    fun `given a hotfix was accepted then left, when the app is back, then its flow goes on`() = runTest {
        // Given
        var report = report(priority = 5)
        val updates = FakeAppUpdates { report }
        val controller = AppUpdateController(updates, RecordingAppLogger())
        controller.checkForUpdate()
        controller.startOffer(NoLauncher)
        // Play defines neither the priority nor the allowed kinds of an update in progress
        report = report(status = AppUpdateStatus.InProgress, priority = 0, allowedKinds = emptySet())

        // When
        controller.checkForUpdate()
        controller.startOffer(NoLauncher)

        // Then
        assertEquals(listOf(AppUpdateKind.Immediate, AppUpdateKind.Immediate), updates.started)
    }

    @Test
    fun `given a flexible update is downloading, when the app is back, then it is not interrupted`() = runTest {
        // Given
        var report = report(priority = 3)
        val controller = AppUpdateController(FakeAppUpdates { report }, RecordingAppLogger())
        controller.checkForUpdate()
        controller.startOffer(NoLauncher)
        report = report(status = AppUpdateStatus.InProgress, priority = 0, allowedKinds = emptySet())

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given an update in progress since a previous launch, when the update is checked, then it is not interrupted`() = runTest {
        // Given
        val controller = AppUpdateController(
            updates = FakeAppUpdates { report(status = AppUpdateStatus.InProgress, priority = 0) },
            logger = RecordingAppLogger(),
        )

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given the store keeps failing, when the update is checked again, then only the first failure is an error report`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val controller = AppUpdateController(FakeAppUpdates { throw IOException("not owned") }, logger)
        controller.checkForUpdate()

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(listOf("app_update.check"), logger.nonFatals.map { it.second })
        assertEquals(listOf("app_update_check_failed"), logger.events)
    }

    @Test
    fun `given the store cannot be reached, when the update is checked, then the failure is logged and nothing is offered`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val controller = AppUpdateController(
            updates = FakeAppUpdates { throw IOException("offline") },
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
            updates = FakeAppUpdates { throw CancellationException("left the screen") },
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
            updates = FakeAppUpdates { report(priority = 3, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()
        controller.startOffer(NoLauncher)

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Idle, controller.state.value)
    }

    @Test
    fun `given the user dismissed an immediate offer, when the update is checked again, then it is not offered again`() = runTest {
        // Given
        val controller = AppUpdateController(
            updates = FakeAppUpdates { report(priority = 5, versionCode = 42) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()
        controller.startOffer(NoLauncher)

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
            updates = FakeAppUpdates { report(priority = 3, versionCode = versionCode) },
            logger = RecordingAppLogger(),
        )
        controller.checkForUpdate()
        controller.startOffer(NoLauncher)
        versionCode = 43

        // When
        controller.checkForUpdate()

        // Then
        assertEquals(AppUpdateUiState.Offer(AppUpdateKind.Flexible, 43), controller.state.value)
    }
}

private fun report(
    status: AppUpdateStatus = AppUpdateStatus.Available,
    priority: Int,
    versionCode: Int = 42,
    allowedKinds: Set<AppUpdateKind> = setOf(AppUpdateKind.Flexible, AppUpdateKind.Immediate),
) = AppUpdateReport(status, priority, versionCode, allowedKinds)

private class FakeAppUpdates(private val onCheck: () -> AppUpdateReport) : AppUpdates {
    val started = mutableListOf<AppUpdateKind>()
    var isCompleted = false
        private set
    private var onDownloaded: (() -> Unit)? = null
    val isListenedTo: Boolean get() = onDownloaded != null

    fun finishDownload() {
        onDownloaded?.invoke()
    }

    override suspend fun check(): AppUpdateReport = onCheck()

    override fun start(kind: AppUpdateKind, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        started += kind
    }

    override fun complete() {
        isCompleted = true
    }

    override fun listenForDownloads(onDownloaded: () -> Unit): () -> Unit {
        this.onDownloaded = onDownloaded
        return { this.onDownloaded = null }
    }
}

private object NoLauncher : ActivityResultLauncher<IntentSenderRequest>() {
    override val contract = ActivityResultContracts.StartIntentSenderForResult()
    override fun launch(input: IntentSenderRequest, options: ActivityOptionsCompat?) = Unit
    override fun unregister() = Unit
}
