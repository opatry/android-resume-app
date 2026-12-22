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

package net.opatry.json.resume

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonResumeClientTest {

    private val url = "https://example.test/resume.json"

    @Test
    fun `given the source answers a resume with fields unknown to the app, when fetching it, then the known fields are decoded`() = runTest {
        // Given
        val client = clientAnswering(
            body = """{"basics":{"name":"Ada Lovelace","surprise":true},"futureSection":[]}""",
        )

        // When
        val resume = client.fetch(url)

        // Then
        assertEquals("Ada Lovelace", resume.basics?.name)
    }

    @Test
    fun `given the source answers HTTP 503, when fetching it, then the status code is reported`() = runTest {
        // Given
        val client = clientAnswering(status = HttpStatusCode.ServiceUnavailable, body = "down")

        // When
        val error = runCatching { client.fetch(url) }.exceptionOrNull()

        // Then
        assertEquals(503, (error as JsonResumeHttpException).statusCode)
    }

    @Test
    fun `given the source answers a body that is not JSON, when fetching it, then decoding fails`() = runTest {
        // Given
        val client = clientAnswering(body = "<html>not a resume</html>")

        // When
        val error = runCatching { client.fetch(url) }.exceptionOrNull()

        // Then
        assertTrue(error is SerializationException)
    }

    private fun clientAnswering(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): JsonResumeClient {
        val engine = MockEngine {
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "text/plain"),
            )
        }
        return JsonResumeClient(HttpClient(engine))
    }
}
