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
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.CurlUserAgent
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import net.opatry.json.resume.model.JsonResume


@OptIn(ExperimentalSerializationApi::class)
fun main() {
    val httpClient = HttpClient(CIO) {
        CurlUserAgent()
    }

    val githubUser = "opatry"
    val resumeGistId = "0ae5c49d91a60f9351044fb8ae852095"
    val resumeFile = "resume.json"
    val gistUrl = "https://gist.githubusercontent.com/${githubUser}/${resumeGistId}/raw/${resumeFile}"

    val resume = runBlocking {
        val response = httpClient.get(gistUrl) {
            // Gist return text/plain content type, can't guess mime type from requested file
            contentType(ContentType.Text.Plain)
            accept(ContentType.Application.Json)
        }

        if (response.status.isSuccess()) {
            val json = Json { ignoreUnknownKeys = true }
            return@runBlocking json.decodeFromStream<JsonResume>(response.bodyAsChannel().toInputStream())
        } else {
            throw ClientRequestException(response, response.bodyAsText())
        }
    }
    println(resume)
}