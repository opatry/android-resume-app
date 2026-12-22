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

package net.opatry.resume

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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
import net.opatry.resume.diagnostics.buildAppLogger
import net.opatry.resume.ui.ResumeScreen
import net.opatry.resume.designsystem.theme.MyResumeTheme

class MainActivity : ComponentActivity() {
    @ExperimentalSerializationApi
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().exitOnceTieLanded()
        super.onCreate(savedInstanceState)

        // Hand-wired until a DI container lands: debug logs to Logcat, release reports to Crashlytics.
        val appLogger = buildAppLogger()
        appLogger.event("app_started")

        // The theme is light only, so the bar icons stay dark even when the system is in dark mode.
        val barStyle = SystemBarStyle.light(scrim = Color.TRANSPARENT, darkScrim = Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)

        setContent {
            var resume by remember { mutableStateOf<JsonResume?>(null) }
            val httpClient = HttpClient(CIO) {
                CurlUserAgent()
            }

            LaunchedEffect(Unit) {
                val githubUser = getString(R.string.json_resume_github_user)
                val resumeGistId = getString(R.string.json_resume_github_gist_id)
                val resumeFile = getString(R.string.json_resume_github_resume_file)
                val gistUrl = "https://gist.githubusercontent.com/${githubUser}/${resumeGistId}/raw/${resumeFile}"

                resume = runBlocking {
                    val response = httpClient.get(gistUrl) {
                        // Gist return text/plain content type, can't guess mime type from requested file
                        contentType(ContentType.Text.Plain)
                        accept(ContentType.Application.Json)
                    }

                    if (response.status.isSuccess()) {
//                        val json = Json { ignoreUnknownKeys = true }
                        return@runBlocking Json.decodeFromStream<JsonResume>(response.bodyAsChannel().toInputStream())
                    } else {
                        throw ClientRequestException(response, response.bodyAsText())
                    }
                }
            }

            MyResumeTheme {
                Surface {
                    Crossfade(resume, label = "resume_loading") { state ->
                        when (state) {
                            null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }

                            else -> ResumeScreen(state)
                        }
                    }
                }
            }
        }
    }
}