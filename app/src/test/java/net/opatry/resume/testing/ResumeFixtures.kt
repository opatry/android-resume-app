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

package net.opatry.resume.testing

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import net.opatry.json.resume.JsonResumeClient

/** A small but realistic resume: a profile, a running job, a finished job, a project and a skill group. */
val RESUME_JSON = """
{
  "basics": {
    "name": "Ada Lovelace",
    "label": "Analyst",
    "summary": "Writes the notes.",
    "picture": "https://example.test/ada.png",
    "website": "https://ada.example.test",
    "profiles": [
      { "network": "GitHub", "username": "ada", "url": "https://github.example.test/ada" },
      { "network": "LinkedIn", "username": "ada" }
    ]
  },
  "work": [
    { "company": "Analytical Engine Co", "position": "Engineer", "startDate": "2019-03-01" },
    { "company": "Difference Ltd", "position": "Mathematician", "startDate": "2010-01-15", "endDate": "2012-11-30" }
  ],
  "projects": [
    { "name": "Note G", "description": "Notes on the engine", "startDate": "2015-06-01", "endDate": "2016-02-01" }
  ],
  "skills": [
    { "name": "Mathematics", "keywords": ["Algebra", "Analysis"] }
  ]
}
""".trimIndent()

/**
 * A client whose source answers every request with [body]. [dispatcher] runs the answer: a test passes its own, so
 * its clock waits for the answer.
 */
fun clientAnswering(
    body: String,
    status: HttpStatusCode = HttpStatusCode.OK,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    onRequest: (HttpRequestData) -> Unit = {},
): JsonResumeClient = JsonResumeClient(HttpClient(mockEngine(dispatcher) { request ->
    onRequest(request)
    respond(
        content = body,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, "text/plain"),
    )
}))

/** A client whose source answers each request with whatever [answer] responds, on [dispatcher]. */
fun clientWith(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    answer: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): JsonResumeClient = JsonResumeClient(HttpClient(mockEngine(dispatcher) { request -> answer(request) }))

private fun mockEngine(dispatcher: CoroutineDispatcher, handler: MockRequestHandler): MockEngine =
    MockEngine(MockEngineConfig().apply {
        this.dispatcher = dispatcher
        addHandler(handler)
    })

/** A client whose source fails the request with [error], as a dead network would. */
fun clientFailingWith(error: Throwable): JsonResumeClient =
    JsonResumeClient(HttpClient(MockEngine { throw error }))
