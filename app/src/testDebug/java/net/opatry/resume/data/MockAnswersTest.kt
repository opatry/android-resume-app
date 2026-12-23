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

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import java.io.File
import java.io.IOException
import kotlinx.coroutines.test.runTest
import net.opatry.json.resume.FetchResult
import net.opatry.json.resume.JsonResumeClient
import net.opatry.json.resume.JsonResumeHttpException
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private const val URL = "https://source.test/resume.json"
private const val SOURCE_BODY = """{"basics":{"name":"Ada"}}"""

class MockAnswersTest {

    @get:Rule
    val folder = TemporaryFolder()

    private var sourceCalls = 0

    private suspend fun client(answer: MockAnswer): HttpClient {
        val store = MockAnswerStore(File(folder.root, "mock"))
        store.write(answer)
        return HttpClient(
            MockEngine {
                sourceCalls++
                respond(SOURCE_BODY)
            },
        ).withMockAnswers(store)
    }

    private suspend fun fetchBody(answer: MockAnswer): String =
        (JsonResumeClient(client(answer)).fetch(URL) as FetchResult.Fetched).body

    @Test
    fun `given no mock, when fetching the resume, then the source answers`() = runTest {
        // Given / When
        val body = fetchBody(MockAnswer.Real)

        // Then
        assertEquals(SOURCE_BODY, body)
    }

    @Test
    fun `given a slow answer, when fetching the resume, then the source answers after five seconds`() = runTest {
        // Given
        val client = client(MockAnswer.Slow)
        val start = testScheduler.currentTime

        // When
        val result = JsonResumeClient(client).fetch(URL)

        // Then
        assertEquals(SOURCE_BODY, (result as FetchResult.Fetched).body)
        assertEquals(5_000L, testScheduler.currentTime - start)
    }

    @Test
    fun `given a mocked network error, when fetching the resume, then it fails without reaching the source`() = runTest {
        // Given
        val client = client(MockAnswer.NoNetwork)

        // When
        try {
            JsonResumeClient(client).fetch(URL)
            fail("Expected a network error")
        } catch (error: IOException) {
            // Then
            assertEquals("Mocked: no network", error.message)
        }
        assertEquals(0, sourceCalls)
    }

    @Test
    fun `given a mocked server error, when fetching the resume, then it fails with status 503`() = runTest {
        // Given
        val client = client(MockAnswer.ServerError)

        // When
        try {
            JsonResumeClient(client).fetch(URL)
            fail("Expected a server error")
        } catch (error: JsonResumeHttpException) {
            // Then
            assertEquals(503, error.statusCode)
        }
        assertEquals(0, sourceCalls)
    }

    @Test
    fun `given a mocked empty resume, when fetching it, then the answer holds nothing`() = runTest {
        // Given / When
        val body = fetchBody(MockAnswer.Empty)

        // Then
        assertEquals("{}", body)
        assertEquals(0, sourceCalls)
    }

    @Test
    fun `given a mock was used by a run of the app, when the app starts again, then the source answers`() = runTest {
        // Given
        val client = client(MockAnswer.Empty)
        val firstRun = List(2) { (JsonResumeClient(client).fetch(URL) as FetchResult.Fetched).body }

        // When
        val nextRun = HttpClient(MockEngine { respond(SOURCE_BODY) })
            .withMockAnswers(MockAnswerStore(File(folder.root, "mock")))
        val body = (JsonResumeClient(nextRun).fetch(URL) as FetchResult.Fetched).body

        // Then
        assertEquals(listOf("{}", "{}"), firstRun)
        assertEquals(SOURCE_BODY, body)
    }

    @Test
    fun `given a mock, when something else than JSON is requested, then the source answers`() = runTest {
        // Given
        val client = client(MockAnswer.NoNetwork)

        // When
        val body = client.get("https://source.test/picture.png").bodyAsText()

        // Then
        assertEquals(SOURCE_BODY, body)
    }
}
