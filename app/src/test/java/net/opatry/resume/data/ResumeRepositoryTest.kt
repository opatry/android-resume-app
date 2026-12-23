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

import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import net.opatry.json.resume.JsonResumeClient
import net.opatry.resume.diagnostics.AppLogger
import net.opatry.resume.model.ResumeFailure
import net.opatry.resume.model.ResumeRefresh
import net.opatry.resume.testing.RESUME_JSON
import net.opatry.resume.testing.RecordingAppLogger
import net.opatry.resume.testing.clientAnswering
import net.opatry.resume.testing.clientFailingWith
import net.opatry.resume.testing.clientWith
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.nio.channels.UnresolvedAddressException
import java.time.format.DateTimeParseException

class ResumeRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `given the source answers the resume, when refreshing it, then the screens get its profile and sections`() = runTest {
        // Given
        val repository = repository(clientAnswering(RESUME_JSON))

        // When
        val refresh = repository.refresh()

        // Then
        val resume = (refresh as ResumeRefresh.Updated).resume
        assertEquals("Ada Lovelace", resume.profile?.name)
        assertEquals(listOf("Analytical Engine Co", "Difference Ltd"), resume.jobs.map { it.company })
        assertEquals(listOf("Note G"), resume.projects.map { it.name })
        assertEquals(listOf("Mathematics"), resume.skills.map { it.name })
    }

    @Test
    fun `given a configured source URL, when refreshing the resume, then the request goes to that URL`() = runTest {
        // Given
        var requestedUrl: String? = null
        val repository = repository(
            clientAnswering(RESUME_JSON) { requestedUrl = it.url.toString() },
            sourceUrl = ResumeSourceUrl("https://source.test/resume.json"),
        )

        // When
        repository.refresh()

        // Then
        assertEquals("https://source.test/resume.json", requestedUrl)
    }

    @Test
    fun `given no connection, when refreshing the resume, then the refresh fails as a network failure and the cause is logged`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val repository = repository(clientFailingWith(IOException("no route to host")), logger)

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Network), refresh)
        assertEquals("resume.fetch", logger.nonFatals.single().second)
    }

    @Test
    fun `given the device is offline, when the address cannot be resolved, then the refresh fails as a network failure`() = runTest {
        // Given
        val repository = repository(clientFailingWith(UnresolvedAddressException()))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Network), refresh)
    }

    @Test
    fun `given the source answers HTTP 500, when refreshing the resume, then the status code is kept in the failure`() = runTest {
        // Given
        val repository = repository(clientAnswering("oops", HttpStatusCode.InternalServerError))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Server(500)), refresh)
    }

    @Test
    fun `given the source answers a page that is not a resume, when refreshing the resume, then the refresh fails as unreadable`() = runTest {
        // Given
        val repository = repository(clientAnswering("<html>Sign in</html>"))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Unreadable), refresh)
    }

    @Test
    fun `given the source answers a date that is not a date, when refreshing the resume, then the refresh fails as unreadable`() = runTest {
        // Given
        val repository = repository(
            clientAnswering("""{"work":[{"company":"Nowhere","startDate":"March 2019"}]}"""),
        )

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Unreadable), refresh)
    }

    @Test
    fun `given the source answers an empty document, when refreshing the resume, then the answer is reported as empty`() = runTest {
        // Given
        val repository = repository(clientAnswering("{}"))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Empty, refresh)
    }

    @Test
    fun `given the client fails with an unexpected error, when refreshing the resume, then the refresh fails as unexpected and the cause is logged`() = runTest {
        // Given
        val logger = RecordingAppLogger()
        val bug = IllegalStateException("a bug in the loader")
        val repository = repository(clientFailingWith(bug), logger)

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Unexpected), refresh)
        assertEquals("a bug in the loader", logger.nonFatals.single().first.message)
    }

    @Test
    fun `given the client fails to parse a date, when refreshing the resume, then the refresh fails as unreadable`() = runTest {
        // Given
        val repository = repository(clientFailingWith(DateTimeParseException("unreadable", "March 2019", 0)))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Unreadable), refresh)
    }

    @Test
    fun `given the client rejects an argument, when refreshing the resume, then the refresh fails as unreadable`() = runTest {
        // Given
        val repository = repository(clientFailingWith(IllegalArgumentException("not a month")))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Unreadable), refresh)
    }

    @Test
    fun `given a refresh succeeded before, when the app starts again, then the saved resume is read back`() = runTest {
        // Given
        repository(clientAnswering(RESUME_JSON)).refresh()

        // When
        val saved = repository(clientFailingWith(IOException("offline"))).savedResume()

        // Then
        assertEquals("Ada Lovelace", saved?.profile?.name)
    }

    @Test
    fun `given nothing was saved yet, when reading the saved resume, then there is none`() = runTest {
        // Given
        val repository = repository(clientAnswering(RESUME_JSON))

        // When
        val saved = repository.savedResume()

        // Then
        assertEquals(null, saved)
    }

    @Test
    fun `given a saved copy written without validators, when the app starts, then the resume is read back`() = runTest {
        // Given
        val body = Json.encodeToString(String.serializer(), RESUME_JSON)
        File(folder.root, RESUME_FILE).writeText("""{"body":$body}""")

        // When
        val saved = repository(clientAnswering(RESUME_JSON)).savedResume()

        // Then
        assertEquals("Ada Lovelace", saved?.profile?.name)
    }

    @Test
    fun `given the saved file cannot be read, when reading the saved resume, then it is treated as missing and the cause is logged`() = runTest {
        // Given
        File(folder.root, RESUME_FILE).writeText("not a saved resume")
        val logger = RecordingAppLogger()

        // When
        val saved = repository(clientAnswering(RESUME_JSON), logger).savedResume()

        // Then
        assertEquals(null, saved)
        assertEquals("resume.cache.read", logger.nonFatals.single().second)
    }

    @Test
    fun `given a saved copy with its validators, when refreshing, then the request asks for the resume only if it changed`() = runTest {
        // Given
        repository(clientWith { respond(RESUME_JSON, HttpStatusCode.OK, validators) }).refresh()
        val sent = mutableListOf<HttpRequestData>()
        val repository = repository(clientWith { sent += it; respond(RESUME_JSON, HttpStatusCode.OK, validators) })

        // When
        repository.refresh()

        // Then
        assertEquals("\"v1\"", sent.single().headers[HttpHeaders.IfNoneMatch])
        assertEquals(LAST_MODIFIED, sent.single().headers[HttpHeaders.IfModifiedSince])
    }

    @Test
    fun `given the source answers 304 to the saved copy, when refreshing, then the saved resume is kept and shown`() = runTest {
        // Given
        repository(clientWith { respond(RESUME_JSON, HttpStatusCode.OK, validators) }).refresh()
        val repository = repository(clientWith { respond("", HttpStatusCode.NotModified) })

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals("Ada Lovelace", (refresh as ResumeRefresh.Updated).resume.profile?.name)
        assertEquals("Ada Lovelace", repository.savedResume()?.profile?.name)
    }

    @Test
    fun `given the source answers 304 although no copy is saved, when refreshing, then the refresh fails as a server error`() = runTest {
        // Given
        val repository = repository(clientWith { respond("", HttpStatusCode.NotModified) })

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Server(304)), refresh)
    }

    @Test
    fun `given a new resume arrives, when refreshing, then it replaces the saved copy and its validators`() = runTest {
        // Given
        repository(clientAnswering(RESUME_JSON)).refresh()
        val renamed = RESUME_JSON.replace("Ada Lovelace", "Ada Byron")
        val repository = repository(clientWith { respond(renamed, HttpStatusCode.OK, validators) })

        // When
        repository.refresh()

        // Then
        assertEquals("Ada Byron", repository.savedResume()?.profile?.name)
    }

    @Test
    fun `given the source answers an empty document, when refreshing, then the saved copy is kept`() = runTest {
        // Given
        repository(clientAnswering(RESUME_JSON)).refresh()
        val repository = repository(clientAnswering("{}"))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Empty, refresh)
        assertEquals("Ada Lovelace", repository.savedResume()?.profile?.name)
    }

    @Test
    fun `given the source answers a page that is not a resume, when refreshing, then the saved copy is kept`() = runTest {
        // Given
        repository(clientAnswering(RESUME_JSON)).refresh()
        val repository = repository(clientAnswering("<html>Sign in</html>"))

        // When
        val refresh = repository.refresh()

        // Then
        assertEquals(ResumeRefresh.Failed(ResumeFailure.Unreadable), refresh)
        assertEquals("Ada Lovelace", repository.savedResume()?.profile?.name)
    }

    @Test
    fun `given the saved copy cannot be read, when refreshing, then the source is asked without validators and the answer is saved`() = runTest {
        // Given
        File(folder.root, RESUME_FILE).writeText("not a saved resume")
        val sent = mutableListOf<HttpRequestData>()
        val repository = repository(clientWith { sent += it; respond(RESUME_JSON, HttpStatusCode.OK, validators) })

        // When
        val refresh = repository.refresh()

        // Then
        assertTrue(refresh is ResumeRefresh.Updated)
        assertEquals(null, sent.single().headers[HttpHeaders.IfNoneMatch])
        assertEquals("Ada Lovelace", repository.savedResume()?.profile?.name)
    }

    @Test
    fun `given the answer cannot be saved, when refreshing, then the fresh resume is still shown and the cause is logged`() = runTest {
        // Given
        File(folder.root, RESUME_FILE).mkdir()
        val logger = RecordingAppLogger()

        // When
        val refresh = repository(clientAnswering(RESUME_JSON), logger).refresh()

        // Then
        assertEquals("Ada Lovelace", (refresh as ResumeRefresh.Updated).resume.profile?.name)
        assertTrue(logger.nonFatals.any { it.second == "resume.cache.write" })
    }

    private fun repository(
        client: JsonResumeClient,
        logger: AppLogger = RecordingAppLogger(),
        sourceUrl: ResumeSourceUrl = ResumeSourceUrl(SOURCE_URL),
    ) = ResumeRepository(client, sourceUrl, OwnProjectUrl(OWN_PROJECT_URL), ResumeCache(File(folder.root, RESUME_FILE)), logger)

    private val validators = headersOf(
        HttpHeaders.ContentType to listOf("text/plain"),
        HttpHeaders.ETag to listOf("\"v1\""),
        HttpHeaders.LastModified to listOf(LAST_MODIFIED),
    )

    private companion object {
        const val RESUME_FILE = "resume.json"
        const val SOURCE_URL = "https://jsonresume.org/@opatry.json"
        const val OWN_PROJECT_URL = "https://source.test/own-project"
        const val LAST_MODIFIED = "Wed, 01 Jul 2026 10:00:00 GMT"
    }
}
