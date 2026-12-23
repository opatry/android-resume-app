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

package net.opatry.resume.di

import io.ktor.client.HttpClient
import java.io.File
import net.opatry.resume.data.MockAnswerStore
import net.opatry.resume.data.withMockAnswers
import net.opatry.resume.presentation.developer.DeveloperViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.plugin.module.dsl.create

val developerModule = module {
    single { MockAnswerStore(File(androidContext().filesDir, MOCK_ANSWER_FILE)) }
    viewModel { create(::DeveloperViewModel) }
}

/** The client of the app, which in debug builds can answer with a mock. */
fun buildAppHttpClient(answers: MockAnswerStore): HttpClient = buildHttpClient().withMockAnswers(answers)

private const val MOCK_ANSWER_FILE = "mock-answer"
