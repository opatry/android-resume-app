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
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import net.opatry.json.resume.model.JsonResume

/** Shared mapper: the wire format may grow fields this app does not know yet. */
val JsonResumeJson = Json { ignoreUnknownKeys = true }

/** A JSON Resume source answered with a non-success status. */
class JsonResumeHttpException(val statusCode: Int) : Exception("JSON Resume source answered HTTP ")

class JsonResumeClient(private val httpClient: HttpClient) {

    /**
     * Fetches and decodes the resume at [url].
     *
     * Transport failures surface as Ktor's [java.io.IOException] subclasses, a non-success answer as
     * [JsonResumeHttpException], and an unreadable body as a serialization or parse exception.
     */
    suspend fun fetch(url: String): JsonResume {
        val response = httpClient.get(url) {
            accept(ContentType.Application.Json)
        }
        if (!response.status.isSuccess()) {
            throw JsonResumeHttpException(response.status.value)
        }
        // The gist answers text/plain, so the body is decoded whatever its declared content type.
        return JsonResumeJson.decodeFromString<JsonResume>(response.bodyAsText())
    }
}
