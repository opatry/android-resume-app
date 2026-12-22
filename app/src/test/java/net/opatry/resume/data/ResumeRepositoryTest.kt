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

package net.opatry.resume.data

import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.model.ResumeLoad
import net.opatry.resume.testing.RESUME_JSON
import net.opatry.resume.testing.RecordingAppLogger
import net.opatry.resume.testing.clientAnswering
import net.opatry.resume.testing.clientFailingWith
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.nio.channels.UnresolvedAddressException
import java.text.ParseException

class ResumeRepositoryTest {

    @Test
    fun `given the source answers the resume, when loading it, then the screens get its profile and sections`() = runTest {
        // Given
        val repository = ResumeRepository(clientAnswering(RESUME_JSON), RecordingAppLogger())

        // When
        val load = repository.loadResume()

        // Then
        val resume = (load as ResumeLoad.Loaded).resume
        assertEquals("Ada Lovelace", resume.profile?.name)
        assertEquals(listOf("Analytical Engine Co", "Difference Ltd"), resume.jobs.map { it.company })
        assertEquals(listOf("Note G"), resume.projects.map { it.name })
        assertEquals(listOf("Mathematics"), resume.skills.map { it.name })
    }

    @Test
    fun `given the source asks for the gist, when loading the resume, then the request goes to the configured source`() = runTest {
        // Given
        var requestedUrl: String? = null
        val repository = ResumeRepository(
            clientAnswering(RESUME_JSON) { requestedUrl = it.url.toString() },
            RecordingAppLogger(),
        )

        // When
        repository.loadResume()

        // Then
        assertEquals(
            "https://gist.githubusercontent.com/opatry/0ae5c49d91a60f9351044fb8ae852095/raw/resume.json",
            requestedUrl,
        )
    }

    @Test
    fun `given no connection, when loading the resume, then the load fails as a network failure and the cause is logged`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val repository = ResumeRepository(clientFailingWith(IOException("no route to host")), logger)

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Network), load)
        assertEquals("resume.fetch", logger.nonFatals.single().second)
    }

    @Test
    fun `given the device is offline, when the address cannot be resolved, then the load fails as a network failure`() = runTest {
        // Given
        val repository = ResumeRepository(clientFailingWith(UnresolvedAddressException()), RecordingAppLogger())

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Network), load)
    }

    @Test
    fun `given the source answers HTTP 500, when loading the resume, then the status code is kept in the failure`() = runTest {
        // Given
        val repository = ResumeRepository(
            clientAnswering("oops", HttpStatusCode.InternalServerError),
            RecordingAppLogger(),
        )

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Server(500)), load)
    }

    @Test
    fun `given the source answers a page that is not a resume, when loading the resume, then the load fails as unreadable`() = runTest {
        // Given
        val repository = ResumeRepository(
            clientAnswering("<html>Sign in</html>"),
            RecordingAppLogger(),
        )

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Unreadable), load)
    }

    @Test
    fun `given the source answers a date that is not a date, when loading the resume, then the load fails as unreadable`() = runTest {
        // Given
        val repository = ResumeRepository(
            clientAnswering("""{"work":[{"company":"Nowhere","startDate":"March 2019"}]}"""),
            RecordingAppLogger(),
        )

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Unreadable), load)
    }

    @Test
    fun `given the source answers an empty document, when loading the resume, then the resume is reported as empty`() = runTest {
        // Given
        val repository = ResumeRepository(clientAnswering("{}"), RecordingAppLogger())

        // When
        val load = repository.loadResume()

        // Then
        assertTrue((load as ResumeLoad.Loaded).resume.isEmpty)
    }

    @Test
    fun `given the client fails with an unexpected error, when loading the resume, then the load fails as unexpected and the cause is logged`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val bug = IllegalStateException("a bug in the loader")
        val repository = ResumeRepository(clientFailingWith(bug), logger)

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Unexpected), load)
        assertEquals("a bug in the loader", logger.nonFatals.single().first.message)
    }

    @Test
    fun `given the client fails to parse a date, when loading the resume, then the load fails as unreadable`() = runTest {
        // Given
        val repository = ResumeRepository(clientFailingWith(ParseException("March 2019", 0)), RecordingAppLogger())

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Unreadable), load)
    }

    @Test
    fun `given the client rejects an argument, when loading the resume, then the load fails as unreadable`() = runTest {
        // Given
        val repository = ResumeRepository(clientFailingWith(IllegalArgumentException("not a month")), RecordingAppLogger())

        // When
        val load = repository.loadResume()

        // Then
        assertEquals(ResumeLoad.Failed(ResumeFailure.Unreadable), load)
    }
}
