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
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AppUpdateTraceTest {
    private val trace = AppUpdateTrace(now = { "10:00:00" })

    @Test
    fun `given Play offers a hotfix, when the update is checked, then its whole answer is traced`() {
        // Given
        val answer = succeedingTask(updateInfo(UpdateAvailability.UPDATE_AVAILABLE, isAllowed = true))
        val manager = TracedAppUpdateManager(mockk { every { appUpdateInfo } returns answer }, trace)

        // When
        val task = manager.appUpdateInfo

        // Then
        assertSame(answer, task)
        val expected = "10:00:00 check: available, code 42, priority 5, install status 0, " +
            "immediate allowed, flexible allowed"
        assertEquals(listOf(expected), trace.lines.value)
    }

    @Test
    fun `given Play allows no kind of update, when the update is checked, then the reasons are traced`() {
        // Given
        val answer = succeedingTask(updateInfo(UpdateAvailability.UPDATE_AVAILABLE, isAllowed = false))
        val manager = TracedAppUpdateManager(mockk { every { appUpdateInfo } returns answer }, trace)

        // When
        manager.appUpdateInfo

        // Then
        val expected = "10:00:00 check: available, code 42, priority 5, install status 0, " +
            "immediate not allowed [7], flexible not allowed [7]"
        assertEquals(listOf(expected), trace.lines.value)
    }

    @Test
    fun `given Play has nothing to offer yet, when the update is checked, then each reason reads differently`() {
        // Given
        val answers = listOf(
            UpdateAvailability.UPDATE_NOT_AVAILABLE,
            UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
            UpdateAvailability.UNKNOWN,
        ).map { succeedingTask(updateInfo(it, isAllowed = true)) }
        val manager = TracedAppUpdateManager(mockk { every { appUpdateInfo } returnsMany answers }, trace)

        // When
        repeat(3) { manager.appUpdateInfo }

        // Then
        val latestFirst = trace.lines.value.map { it.substringBefore(", code") }
        assertEquals(
            listOf(
                "10:00:00 check: unknown (0)",
                "10:00:00 check: in progress",
                "10:00:00 check: not available",
            ),
            latestFirst,
        )
    }

    @Test
    fun `given Play cannot be reached, when the update is checked, then the error is traced`() {
        // Given
        val answer = failingTask(IOException("offline"))
        val manager = TracedAppUpdateManager(mockk { every { appUpdateInfo } returns answer }, trace)

        // When
        manager.appUpdateInfo

        // Then
        assertEquals(listOf("10:00:00 check failed: java.io.IOException: offline"), trace.lines.value)
    }

    @Test
    fun `given an offer, when it is started, then what Play did with it is traced and returned`() {
        // Given
        val play = mockk<AppUpdateManager> {
            every {
                startUpdateFlowForResult(any(), any<ActivityResultLauncher<IntentSenderRequest>>(), any())
            } returnsMany listOf(true, false)
        }
        val manager = TracedAppUpdateManager(play, trace)
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>()

        // When
        val first = manager.startUpdateFlowForResult(mockk(), launcher, options(AppUpdateType.IMMEDIATE))
        val second = manager.startUpdateFlowForResult(mockk(), launcher, options(AppUpdateType.FLEXIBLE))

        // Then
        assertTrue(first)
        assertFalse(second)
        assertEquals(
            listOf("10:00:00 start flexible: refused", "10:00:00 start immediate: accepted"),
            trace.lines.value,
        )
    }

    @Test
    fun `given a long session, when lines keep coming, then only the latest ones are kept`() {
        // When
        repeat(20) { trace.add("line $it") }

        // Then
        assertEquals(12, trace.lines.value.size)
        assertEquals("10:00:00 line 19", trace.lines.value.first())
    }
}

private fun options(type: Int): AppUpdateOptions = AppUpdateOptions.defaultOptions(type)

private fun updateInfo(availability: Int, isAllowed: Boolean): AppUpdateInfo = mockk {
    every { updateAvailability() } returns availability
    every { availableVersionCode() } returns 42
    every { updatePriority() } returns 5
    every { installStatus() } returns InstallStatus.UNKNOWN
    every { isUpdateTypeAllowed(any<AppUpdateOptions>()) } returns isAllowed
    every { getFailedUpdatePreconditions(any()) } returns setOf(7)
}

private fun succeedingTask(info: AppUpdateInfo): Task<AppUpdateInfo> {
    val task: Task<AppUpdateInfo> = mockk()
    every { task.addOnSuccessListener(any<OnSuccessListener<in AppUpdateInfo>>()) } answers {
        firstArg<OnSuccessListener<in AppUpdateInfo>>().onSuccess(info)
        task
    }
    every { task.addOnFailureListener(any<OnFailureListener>()) } returns task
    return task
}

private fun failingTask(error: Exception): Task<AppUpdateInfo> {
    val task: Task<AppUpdateInfo> = mockk()
    every { task.addOnSuccessListener(any<OnSuccessListener<in AppUpdateInfo>>()) } returns task
    every { task.addOnFailureListener(any<OnFailureListener>()) } answers {
        firstArg<OnFailureListener>().onFailure(error)
        task
    }
    return task
}
