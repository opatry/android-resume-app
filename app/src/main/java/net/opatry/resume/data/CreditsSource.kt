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

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.opatry.resume.R
import net.opatry.resume.model.OpenSourceLibrary

/** Where the credits come from: the libraries the build generated. A seam for the view model. */
fun interface CreditsSource {
    suspend fun load(): List<OpenSourceLibrary>
}

class ResourceCreditsSource(
    private val context: Context,
    private val parser: CreditsParser,
) : CreditsSource {
    override suspend fun load(): List<OpenSourceLibrary> = withContext(Dispatchers.IO) {
        val json = context.resources.openRawResource(R.raw.aboutlibraries)
            .reader(Charsets.UTF_8)
            .use { it.readText() }
        parser.parse(json)
    }
}
