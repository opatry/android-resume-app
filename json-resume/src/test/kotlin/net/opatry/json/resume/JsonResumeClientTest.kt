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
import io.ktor.client.request.HttpRequestData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonResumeClientTest {

    private val url = "https://example.test/resume.json"

    @Test
    fun `given the source answers a resume with its validators, when fetching it, then the body and the validators are returned`() = runTest {
        // Given
        val client = clientAnswering(
            body = """{"basics":{"name":"Ada Lovelace"}}""",
            headers = headersOf(
                HttpHeaders.ContentType to listOf("text/plain"),
                HttpHeaders.ETag to listOf("\"v1\""),
                HttpHeaders.LastModified to listOf("Wed, 01 Jul 2026 10:00:00 GMT"),
            ),
        )

        // When
        val answer = client.fetch(url)

        // Then
        val fetched = answer as FetchResult.Fetched
        assertEquals("""{"basics":{"name":"Ada Lovelace"}}""", fetched.body)
        assertEquals("\"v1\"", fetched.etag)
        assertEquals("Wed, 01 Jul 2026 10:00:00 GMT", fetched.lastModified)
    }

    @Test
    fun `given the source answers without validators, when fetching it, then the validators are null`() = runTest {
        // Given
        val client = clientAnswering(body = "{}")

        // When
        val fetched = client.fetch(url) as FetchResult.Fetched

        // Then
        assertNull(fetched.etag)
        assertNull(fetched.lastModified)
    }

    @Test
    fun `given the copy is saved with its validators, when fetching it again, then the request asks only for a change`() = runTest {
        // Given
        val sent = mutableListOf<HttpRequestData>()
        val client = clientAnswering(body = "", status = HttpStatusCode.NotModified) { sent += it }

        // When
        val answer = client.fetch(url, etag = "\"v1\"", lastModified = "Wed, 01 Jul 2026 10:00:00 GMT")

        // Then
        assertEquals(FetchResult.NotModified, answer)
        assertEquals("\"v1\"", sent.single().headers[HttpHeaders.IfNoneMatch])
        assertEquals("Wed, 01 Jul 2026 10:00:00 GMT", sent.single().headers[HttpHeaders.IfModifiedSince])
    }

    @Test
    fun `given no copy is saved, when fetching the resume, then the request carries no conditional headers`() = runTest {
        // Given
        val sent = mutableListOf<HttpRequestData>()
        val client = clientAnswering(body = "{}") { sent += it }

        // When
        client.fetch(url)

        // Then
        assertNull(sent.single().headers[HttpHeaders.IfNoneMatch])
        assertNull(sent.single().headers[HttpHeaders.IfModifiedSince])
    }

    @Test
    fun `given the source answers HTTP 503, when fetching it, then the status code is reported`() = runTest {
        // Given
        val client = clientAnswering(body = "down", status = HttpStatusCode.ServiceUnavailable)

        // When
        val error = runCatching { client.fetch(url) }.exceptionOrNull()

        // Then
        assertTrue(error is JsonResumeHttpException)
        assertEquals(503, (error as JsonResumeHttpException).statusCode)
    }

    @Test
    fun `given the source answers 304 to a request that was not conditional, when fetching it, then it is still NotModified`() = runTest {
        // Given
        val client = clientAnswering(body = "", status = HttpStatusCode.NotModified)

        // When
        val answer = client.fetch(url)

        // Then
        assertEquals(FetchResult.NotModified, answer)
    }

    private fun clientAnswering(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        headers: Headers = headersOf(HttpHeaders.ContentType, "text/plain"),
        onRequest: (HttpRequestData) -> Unit = {},
    ): JsonResumeClient {
        val engine = MockEngine { request ->
            onRequest(request)
            respond(content = body, status = status, headers = headers)
        }
        return JsonResumeClient(HttpClient(engine))
    }
}
