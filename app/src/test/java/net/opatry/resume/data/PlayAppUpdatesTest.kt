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

import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import net.opatry.resume.model.AppUpdateKind
import net.opatry.resume.model.AppUpdateReport
import net.opatry.resume.testing.RecordingAppLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PlayAppUpdatesTest {

    @Test
    fun `given an update waiting on the store, when it is reported, then it is available`() {
        // Given
        val availability = UpdateAvailability.UPDATE_AVAILABLE

        // When
        val report = appUpdateReport(availability, InstallStatus.PENDING, priority = 3, versionCode = 42)

        // Then
        assertEquals(AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 3, versionCode = 42), report)
    }

    @Test
    fun `given an immediate update that was started and not finished, when it is reported, then it is still available`() {
        // Given
        val availability = UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

        // When
        val report = appUpdateReport(availability, InstallStatus.UNKNOWN, priority = 5, versionCode = 42)

        // Then
        assertTrue(report.isAvailable)
    }

    @Test
    fun `given no update on the store, when it is reported, then it is not available`() {
        // Given
        val availability = UpdateAvailability.UPDATE_NOT_AVAILABLE

        // When
        val report = appUpdateReport(availability, InstallStatus.UNKNOWN, priority = 5, versionCode = 42)

        // Then
        assertFalse(report.isAvailable)
    }

    @Test
    fun `given a flexible update that finished downloading, when it is reported, then it is downloaded`() {
        // Given
        val installStatus = InstallStatus.DOWNLOADED

        // When
        val report = appUpdateReport(UpdateAvailability.UPDATE_AVAILABLE, installStatus, priority = 1, versionCode = 42)

        // Then
        assertTrue(report.isDownloaded)
    }

    @Test
    fun `given the store answers, when the update is checked, then the report carries what the store says`() = runTest {
        // Given
        val info = mockk<AppUpdateInfo> {
            every { updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
            every { installStatus() } returns InstallStatus.PENDING
            every { updatePriority() } returns 5
            every { availableVersionCode() } returns 42
        }
        val manager = mockk<AppUpdateManager> {
            every { appUpdateInfo } returns completedTask(info)
        }
        val edge = PlayAppUpdates(manager, RecordingAppLogger())

        // When
        val report = edge.check()

        // Then
        assertEquals(AppUpdateReport(isAvailable = true, isDownloaded = false, priority = 5, versionCode = 42), report)
    }

    @Test
    fun `given the store cannot be reached, when the update is checked, then the failure reaches the caller`() = runTest {
        // Given
        val manager = mockk<AppUpdateManager> {
            every { appUpdateInfo } returns failedTask(IOException("offline"))
        }
        val edge = PlayAppUpdates(manager, RecordingAppLogger())

        // When
        val failure = runCatching { edge.check() }.exceptionOrNull()

        // Then
        assertTrue(failure is IOException)
    }

    @Test
    fun `given Play refuses to start the offer, when it is started, then the refusal is logged`() = runTest {
        // Given
        val info = mockk<AppUpdateInfo> {
            every { updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
            every { installStatus() } returns InstallStatus.PENDING
            every { updatePriority() } returns 3
            every { availableVersionCode() } returns 42
        }
        val manager = mockk<AppUpdateManager> {
            every { appUpdateInfo } returns completedTask(info)
            every { startUpdateFlowForResult(any<AppUpdateInfo>(), any<androidx.activity.result.ActivityResultLauncher<androidx.activity.result.IntentSenderRequest>>(), any()) } returns false
        }
        val logger = RecordingAppLogger()
        val edge = PlayAppUpdates(manager, logger)
        edge.check()

        // When
        edge.start(AppUpdateKind.Flexible, mockk(relaxed = true))

        // Then
        assertEquals(listOf("app_update_refused"), logger.events)
    }

    @Test
    fun `given no update is offered, when it is started, then the start is refused as a programming error`() = runTest {
        // Given
        val info = mockk<AppUpdateInfo> {
            every { updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
            every { installStatus() } returns InstallStatus.PENDING
            every { updatePriority() } returns 0
            every { availableVersionCode() } returns 42
        }
        val manager = mockk<AppUpdateManager> {
            every { appUpdateInfo } returns completedTask(info)
        }
        val edge = PlayAppUpdates(manager, RecordingAppLogger())
        edge.check()

        // When
        val failure = runCatching { edge.start(AppUpdateKind.None, mockk(relaxed = true)) }.exceptionOrNull()

        // Then
        assertTrue(failure is IllegalStateException)
    }

    @Test
    fun `given a flexible update finishes downloading, when the listener hears it, then the download is reported`() {
        // Given
        val listener = slot<InstallStateUpdatedListener>()
        val manager = mockk<AppUpdateManager> {
            every { registerListener(capture(listener)) } just Runs
        }
        var downloads = 0
        PlayAppUpdates(manager, RecordingAppLogger()).listenForDownloads { downloads++ }
        val state = mockk<InstallState> {
            every { installStatus() } returns InstallStatus.DOWNLOADED
        }

        // When
        listener.captured.onStateUpdate(state)

        // Then
        assertEquals(1, downloads)
    }

    @Test
    fun `given a flexible update is still downloading, when the listener hears it, then nothing is reported`() {
        // Given
        val listener = slot<InstallStateUpdatedListener>()
        val manager = mockk<AppUpdateManager> {
            every { registerListener(capture(listener)) } just Runs
        }
        var downloads = 0
        PlayAppUpdates(manager, RecordingAppLogger()).listenForDownloads { downloads++ }
        val state = mockk<InstallState> {
            every { installStatus() } returns InstallStatus.DOWNLOADING
        }

        // When
        listener.captured.onStateUpdate(state)

        // Then
        assertEquals(0, downloads)
    }

    @Test
    fun `given the listener is stopped, when it is stopped, then Play stops sending it downloads`() {
        // Given
        val listener = slot<InstallStateUpdatedListener>()
        val manager = mockk<AppUpdateManager> {
            every { registerListener(capture(listener)) } just Runs
            every { unregisterListener(any()) } just Runs
        }
        val stop = PlayAppUpdates(manager, RecordingAppLogger()).listenForDownloads {}

        // When
        stop()

        // Then
        verify { manager.unregisterListener(listener.captured) }
    }

    @Test
    fun `given a downloaded update, when the user restarts, then Play completes the update`() {
        // Given
        val manager = mockk<AppUpdateManager> {
            every { completeUpdate() } returns completedTask<Void?>(null)
        }

        // When
        PlayAppUpdates(manager, RecordingAppLogger()).complete()

        // Then
        verify { manager.completeUpdate() }
    }

    @Test
    fun `given Play refuses the restart, when the restart is asked, then the refusal is logged`() {
        // Given
        val manager = mockk<AppUpdateManager> {
            every { completeUpdate() } returns failedTask(IOException("not downloaded"))
        }
        val logger = RecordingAppLogger()

        // When
        PlayAppUpdates(manager, logger).complete()

        // Then
        assertEquals(listOf("app_update.complete"), logger.nonFatals.map { it.second })
    }
}

/** Play's task runs its callbacks on the main thread, which plain JVM tests do not have: these answer at once. */
private fun <T> completedTask(result: T): Task<T> {
    val task: Task<T> = mockk()
    every { task.addOnSuccessListener(any<OnSuccessListener<in T>>()) } answers {
        firstArg<OnSuccessListener<in T>>().onSuccess(result)
        task
    }
    every { task.addOnFailureListener(any<OnFailureListener>()) } returns task
    return task
}

private fun <T> failedTask(error: Exception): Task<T> {
    val task: Task<T> = mockk()
    every { task.addOnSuccessListener(any<OnSuccessListener<in T>>()) } returns task
    every { task.addOnFailureListener(any<OnFailureListener>()) } answers {
        firstArg<OnFailureListener>().onFailure(error)
        task
    }
    return task

}
