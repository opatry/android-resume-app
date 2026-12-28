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


package net.opatry.resume.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/** The saved resume, with the validators the source gave it: they make the next request conditional. */
@Serializable
data class SavedResume(
    @SerialName("etag") val etag: String? = null,
    @SerialName("lastModified") val lastModified: String? = null,
    @SerialName("body") val body: String,
)

/** The last resume the source answered, kept as its raw body in one file of the app's private storage. */
class ResumeCache(
    private val file: File,
    // A seam for tests: they run the file work on their own scheduler, so the test clock waits for it.
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    /** The saved copy, or null when none was ever written. A file that cannot be read throws. */
    suspend fun read(): SavedResume? = withContext(ioDispatcher) {
        if (file.exists()) Json.decodeFromString<SavedResume>(file.readText()) else null
    }

    suspend fun isSaved(): Boolean = withContext(ioDispatcher) { file.exists() }

    /** Forgets the saved copy, so that the next start is a first load. */
    suspend fun clear() {
        withContext(ioDispatcher) { file.delete() }
    }

    suspend fun write(saved: SavedResume) = withContext(ioDispatcher) {
        file.writeText(Json.encodeToString(SavedResume.serializer(), saved))
    }
}
