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

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** What the developer tools make the resume source answer. */
enum class MockAnswer {
    Real,
    Slow,
    NoNetwork,
    ServerError,
    Empty,
}

/**
 * The [MockAnswer] chosen for the next start of the app, kept in a file until then. It is used for one run only:
 * an error screen has no way to the developer tools, so restarting the app again must bring the real answer back.
 */
class MockAnswerStore(private val file: File) {

    private val mutex = Mutex()
    private var ofThisRun: MockAnswer? = null

    /** The answer of this run of the app: the one chosen before it started. The choice is then forgotten. */
    suspend fun takeForThisRun(): MockAnswer = mutex.withLock {
        ofThisRun ?: read().also { answer ->
            ofThisRun = answer
            withContext(Dispatchers.IO) { file.delete() }
        }
    }

    suspend fun read(): MockAnswer = withContext(Dispatchers.IO) {
        val name = if (file.exists()) file.readText() else null
        // A name an older build wrote and this one does not know means no mock.
        MockAnswer.entries.firstOrNull { it.name == name } ?: MockAnswer.Real
    }

    suspend fun write(answer: MockAnswer) = withContext(Dispatchers.IO) {
        file.writeText(answer.name)
    }
}
