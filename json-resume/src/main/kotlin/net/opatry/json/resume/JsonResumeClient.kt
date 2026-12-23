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
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

/** Shared mapper: the wire format may grow fields this app does not know yet. */
val JsonResumeJson = Json { ignoreUnknownKeys = true }

/** A JSON Resume source answered with a non-success status. */
class JsonResumeHttpException(val statusCode: Int) : Exception("JSON Resume source answered HTTP $statusCode")

/** What the source answered to a request. The body is not decoded here, so the caller decides what to keep. */
sealed interface FetchResult {
    /** HTTP 304: the copy the validators were taken from is still the current one. */
    data object NotModified : FetchResult

    /** HTTP 200 with the raw body, and the validators to ask with next time. */
    data class Fetched(val body: String, val etag: String?, val lastModified: String?) : FetchResult
}

class JsonResumeClient(private val httpClient: HttpClient) {

    /**
     * Fetches the resume at [url]. When [etag] or [lastModified] is given, the request is conditional:
     * the source answers [FetchResult.NotModified] instead of the body if nothing changed since.
     *
     * Transport failures surface as Ktor's [java.io.IOException] subclasses, and a non-success answer as
     * [JsonResumeHttpException]. Ktor's HTTP cache is not installed: it would answer from memory within
     * the source's max-age without asking, and it forgets everything when the app restarts.
     */
    suspend fun fetch(url: String, etag: String? = null, lastModified: String? = null): FetchResult {
        val response = httpClient.get(url) {
            accept(ContentType.Application.Json)
            etag?.let { header(HttpHeaders.IfNoneMatch, it) }
            lastModified?.let { header(HttpHeaders.IfModifiedSince, it) }
        }
        if (response.status == HttpStatusCode.NotModified) {
            return FetchResult.NotModified
        }
        if (!response.status.isSuccess()) {
            throw JsonResumeHttpException(response.status.value)
        }
        // The body is read whatever its declared content type: the source's header is not part of the contract.
        return FetchResult.Fetched(
            body = response.bodyAsText(),
            etag = response.headers[HttpHeaders.ETag],
            lastModified = response.headers[HttpHeaders.LastModified],
        )
    }
}
