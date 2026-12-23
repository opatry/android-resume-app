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
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import java.io.IOException
import kotlinx.coroutines.delay

private const val SLOW_ANSWER_MS = 5_000L

/**
 * Answers the requests for JSON the way [answers] says. It sits on the client, so the app handles a mocked answer
 * with the code it uses for a real one. Other requests, such as images, are left alone.
 */
fun HttpClient.withMockAnswers(answers: MockAnswerStore): HttpClient = apply {
    plugin(HttpSend).intercept { request ->
        if (request.headers[HttpHeaders.Accept] != ContentType.Application.Json.toString()) {
            return@intercept execute(request)
        }
        val url = request.url.buildString()
        when (answers.takeForThisRun()) {
            MockAnswer.Real -> execute(request)
            MockAnswer.Slow -> {
                delay(SLOW_ANSWER_MS)
                execute(request)
            }

            MockAnswer.NoNetwork -> throw IOException("Mocked: no network")
            MockAnswer.ServerError -> cannedCall(url, HttpStatusCode.ServiceUnavailable, "")
            MockAnswer.Empty -> cannedCall(url, HttpStatusCode.OK, "{}")
        }
    }
}

private suspend fun cannedCall(url: String, status: HttpStatusCode, body: String) =
    HttpClient(MockEngine { respond(body, status) }).use { it.get(url).call }
